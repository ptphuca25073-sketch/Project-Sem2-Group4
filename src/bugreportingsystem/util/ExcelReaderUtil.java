package bugreportingsystem.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Utility to parse Excel (.xlsx, .csv) files without external heavy dependencies.
 */
public class ExcelReaderUtil {

    /**
     * Reads rows from either .xlsx or .csv/.txt file.
     * Each row is represented as a List of String cell values.
     */
    public static List<List<String>> readSheet(File file) throws Exception {
        String name = file.getName().toLowerCase();
        if (name.endsWith(".xlsx")) {
            return readXlsx(file);
        } else if (name.endsWith(".csv") || name.endsWith(".txt")) {
            return readCsv(file);
        } else {
            throw new IllegalArgumentException("Unsupported file format: " + file.getName() + ". Please provide .xlsx or .csv");
        }
    }

    /**
     * Parse .xlsx using Java standard ZipFile and DOM parser.
     */
    public static List<List<String>> readXlsx(File file) throws Exception {
        List<List<String>> rows = new ArrayList<>();
        List<String> sharedStrings = new ArrayList<>();

        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(false);
        DocumentBuilder db = dbf.newDocumentBuilder();

        try (ZipFile zip = new ZipFile(file)) {
            // 1. Read sharedStrings.xml if present
            ZipEntry sstEntry = zip.getEntry("xl/sharedStrings.xml");
            if (sstEntry != null) {
                try (InputStream is = zip.getInputStream(sstEntry)) {
                    Document doc = db.parse(is);
                    NodeList siList = doc.getElementsByTagName("si");
                    for (int i = 0; i < siList.getLength(); i++) {
                        Element si = (Element) siList.item(i);
                        StringBuilder sb = new StringBuilder();
                        NodeList tList = si.getElementsByTagName("t");
                        for (int j = 0; j < tList.getLength(); j++) {
                            sb.append(tList.item(j).getTextContent());
                        }
                        sharedStrings.add(sb.toString());
                    }
                }
            }

            // 2. Read sheet1.xml
            ZipEntry sheetEntry = zip.getEntry("xl/worksheets/sheet1.xml");
            if (sheetEntry == null) {
                // Try to find any sheet in xl/worksheets/
                var entries = zip.entries();
                while (entries.hasMoreElements()) {
                    ZipEntry ze = entries.nextElement();
                    if (ze.getName().startsWith("xl/worksheets/sheet") && ze.getName().endsWith(".xml")) {
                        sheetEntry = ze;
                        break;
                    }
                }
            }

            if (sheetEntry == null) {
                throw new IllegalStateException("Cannot find worksheet in Excel file.");
            }

            try (InputStream is = zip.getInputStream(sheetEntry)) {
                Document doc = db.parse(is);
                NodeList rowNodes = doc.getElementsByTagName("row");
                for (int r = 0; r < rowNodes.getLength(); r++) {
                    Element rowEl = (Element) rowNodes.item(r);
                    List<String> rowCells = new ArrayList<>();

                    NodeList cNodes = rowEl.getElementsByTagName("c");
                    int lastColIdx = -1;

                    for (int c = 0; c < cNodes.getLength(); c++) {
                        Element cEl = (Element) cNodes.item(c);
                        String cellRef = cEl.getAttribute("r"); // e.g. "A1", "B2"
                        int colIdx = getColumnIndex(cellRef);

                        // Fill empty cells if column was skipped
                        if (colIdx >= 0) {
                            while (lastColIdx + 1 < colIdx) {
                                rowCells.add("");
                                lastColIdx++;
                            }
                            lastColIdx = colIdx;
                        }

                        String cellType = cEl.getAttribute("t");
                        String val = "";
                        NodeList vNodes = cEl.getElementsByTagName("v");
                        if (vNodes.getLength() > 0) {
                            String rawVal = vNodes.item(0).getTextContent().trim();
                            if ("s".equals(cellType)) {
                                try {
                                    int idx = Integer.parseInt(rawVal);
                                    if (idx >= 0 && idx < sharedStrings.size()) {
                                        val = sharedStrings.get(idx);
                                    } else {
                                        val = rawVal;
                                    }
                                } catch (Exception e) {
                                    val = rawVal;
                                }
                            } else {
                                val = rawVal;
                            }
                        } else {
                            // Check inlineStr
                            NodeList isNodes = cEl.getElementsByTagName("is");
                            if (isNodes.getLength() > 0) {
                                Element isEl = (Element) isNodes.item(0);
                                NodeList tNodes = isEl.getElementsByTagName("t");
                                if (tNodes.getLength() > 0) {
                                    val = tNodes.item(0).getTextContent();
                                }
                            }
                        }
                        rowCells.add(val.trim());
                    }

                    // Only add if row is not completely empty
                    boolean notEmpty = false;
                    for (String val : rowCells) {
                        if (!val.trim().isEmpty()) {
                            notEmpty = true;
                            break;
                        }
                    }
                    if (notEmpty) {
                        rows.add(rowCells);
                    }
                }
            }
        }
        return rows;
    }

    private static int getColumnIndex(String cellRef) {
        if (cellRef == null || cellRef.isEmpty()) return -1;
        int col = 0;
        boolean hasLetter = false;
        for (int i = 0; i < cellRef.length(); i++) {
            char ch = cellRef.charAt(i);
            if (Character.isLetter(ch)) {
                hasLetter = true;
                col = col * 26 + (Character.toUpperCase(ch) - 'A' + 1);
            } else {
                break;
            }
        }
        return hasLetter ? col - 1 : -1;
    }

    /**
     * Read CSV or TXT file with comma, semicolon or tab delimiter.
     */
    public static List<List<String>> readCsv(File file) throws Exception {
        List<List<String>> rows = new ArrayList<>();
        Charset charset = StandardCharsets.UTF_8;

        // Try reading lines
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), charset))) {
            String line;
            String delimiter = null;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                if (delimiter == null) {
                    if (line.contains("\t")) delimiter = "\t";
                    else if (line.contains(";")) delimiter = ";";
                    else delimiter = ",";
                }

                List<String> tokens = parseCsvLine(line, delimiter);
                boolean notEmpty = false;
                for (String t : tokens) {
                    if (!t.trim().isEmpty()) {
                        notEmpty = true;
                        break;
                    }
                }
                if (notEmpty) {
                    rows.add(tokens);
                }
            }
        }
        return rows;
    }

    private static List<String> parseCsvLine(String line, String delimiter) {
        List<String> tokens = new ArrayList<>();
        char delim = delimiter.charAt(0);
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '\"') {
                    sb.append('\"');
                    i++; // skip next quote
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == delim && !inQuotes) {
                tokens.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        tokens.add(sb.toString().trim());
        return tokens;
    }
}
