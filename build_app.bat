@echo off
dir /s /b src\*.java > sources.txt
"C:\Program Files\Java\jdk-25.0.3\bin\javac.exe" -encoding UTF-8 -cp "lib/mssql-jdbc.jar;dist/lib/mssql-jdbc.jar" -d build/classes @sources.txt
if %ERRORLEVEL% NEQ 0 (
    echo JAVAC_FAILED
    exit /b %ERRORLEVEL%
)
"C:\Program Files\Java\jdk-25.0.3\bin\jar.exe" -cfm dist/BugReportingSystem.jar manifest.mf -C build/classes .
if %ERRORLEVEL% NEQ 0 (
    echo JAR_FAILED
    exit /b %ERRORLEVEL%
)
echo BUILD_AND_JAR_SUCCESS
