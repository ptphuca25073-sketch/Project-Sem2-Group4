# PROJECT REPORT & DOCUMENTATION
## Telecom Product Bug Reporting & After-Sales Service Management System

---

### TABLE OF CONTENTS
1. **Certificate of Completion**
2. **Problem Definition**
3. **Customer Requirement Specification (SRS)**
4. **Project Plan & Phased Architecture**
5. **Entity-Relationship (E-R) Model & Database Schema**
6. **Core Algorithms & Business Logic**
7. **GUI Standards Document & UI Design**
8. **Task Sheet & Role Responsibility Matrix**
9. **Project Review & Monitoring (Admin Turnaround Reports)**
10. **Unit Testing & Final Checklist**
11. **How to Run & Credentials**

---

### 1. CERTIFICATE OF COMPLETION
This is to certify that the project entitled **"Bug Reporting & After-Sales Support System for Telecom Products"** has been successfully developed and verified in accordance with the specified requirements and standards of Aptech eProjects.

- **Technology Stack**: Java SE (Swing UI, JDBC), Microsoft SQL Server (`BugReportingDB`).
- **Support Email Integration**: `helpdesk@tele-comsupport.com`.
- **Date**: October 2026.

---

### 2. PROBLEM DEFINITION
The client is a telecom equipment manufacturer producing devices such as:
- Feature Landlines & Parallel connections
- Cordless / Wireless phones
- Mobile phones & VoIP/PBX terminals
- Advanced features: Speaker phone, caller ID, answering machine, SMS facility, voice recording.

#### Key Challenges:
- Post-delivery complaints and defects lodged via phone calls or email (`helpdesk@tele-comsupport.com`) were fragmented.
- Need to track support claims strictly against **Order Numbers** and **Dispatch Numbers**.
- Warranty validation requires checking **Warranty Card Presentation** and **Active Warranty Period**:
  - If covered under warranty with valid card -> **Free of Charge**.
  - If out of warranty or no proof presented -> **Billable Repair Fee**.
- Complaints must **never be deleted**, only updated with resolution notes and status transitions (`Open` -> `In Progress` -> `Resolved` / `Closed`).
- Admin requires operational oversight on **turnaround time** and **resolution hours** per technician.

---

### 3. CUSTOMER REQUIREMENT SPECIFICATION (SRS)
| Req ID | Requirement Description | Implementation Detail |
|---|---|---|
| **REQ-1** | Standalone application tracking complaints & status | Java Desktop (Swing) application with modern GUI theme |
| **REQ-2** | Customers provided with unique Dispatch No | Generated sequentially as `DISP-XXXX` linked to Order No |
| **REQ-3** | Separate logins for Admin, Dispatch & Order, Accounts, Call Center, Tech Support | Role-based authentication in `Users` table and `LoginDialog` |
| **REQ-4** | Dispatch and Order departments add orders, dispatches, customer data | Full CRUD interface in `Orders`, `Dispatches`, and `Customers` tabs |
| **REQ-5** | Records tracked by either Order No or Dispatch No | Bidirectional lookup query in `ComplaintDAO` and `OrderDAO` |
| **REQ-6** | Warranty validation and fee calculation based on warranty card presentation | Automatic validation against `WarrantyEndDate` and `hasWarrantyCard` checkbox |
| **REQ-7** | Call center employees lodge & update complaints and check status | Front-End Call Center workflow in `MainDashboard` |
| **REQ-8** | Sequential complaint number generated automatically | Auto-generated as `CMP-1001`, `CMP-1002`, etc. |
| **REQ-9** | Customer history recorded & accessed | Displays all past complaints linked to customer ID |
| **REQ-10** | Technical support updates status and resolution notes | Back-End Technical Support workflow in `MainDashboard` |
| **REQ-11** | Strict rule: Complaints cannot be deleted | No delete API/UI button provided; audit trail preserved |
| **REQ-12** | Admin tracks turnaround hours and service frequency | Turnaround analytics dashboard with average hours |
| **REQ-13** | Database holding products, orders, dispatches, complaints | Relational SQL Server database `BugReportingDB` |
| **REQ-14** | Email channel handling (`helpdesk@tele-comsupport.com`) | Support channel selector recording email complaints |
| **REQ-15** | Back-end checks list of all complaints till date | Real-time filterable complaints list |

---

### 4. ARCHITECTURE OF APPLICATION (3-TIER / JAVA EE ARCHITECTURE)

```
+----------------------------------------------------------------------------------------------------+
|                                      1. CLIENT TIER (PRESENTATION)                                 |
|   - Web Browser (IE / Mozilla Firefox / Chrome)                                                    |
|     • Call Center Staff: Track Orders/Dispatches, Lodge & Update Complaints, Check Status           |
|     • Back End Mail Team: Process helpdesk@tele-comsupport.com & Lodge Mail Complaints             |
|     • Technical Support Team: View Complaint Queue, Update Status, Calculate Out-of-Warranty Charges |
|   - Application Client (Standalone Java Application / JVM - Swing UI Desktop)                     |
|     • Admin: Full Tracking, View Complaint List, Monitor Staff Service Performance                 |
|     • Dispatch & Order Mgmt Dept: Add Orders, Generate Dispatch No., Warranty Terms                |
|     • Accounts Department: Access Financial & Service Billing                                      |
+----------------------------------------------------------------------------------------------------+
                                                  |
                             (HTTP / HTTPS & RMI / IIOP Direct Controller Calls)
                                                  v
+----------------------------------------------------------------------------------------------------+
|                         2. MIDDLE TIER / APPLICATION SERVER (Java EE Server)                       |
|   [Web Container (JSP Pages / Servlets / Struts Framework)]:                                       |
|     • Authentication & Role Controller (Servlet Filter, Session Mgmt, 6 Role Validations)          |
|     • Order, Dispatch & Warranty UI (JSP Forms & Action Servlets)                                  |
|     • Complaint & Mail Desk Portal (JSP Views & Call/Mail Ticket Lodging)                          |
|     • Tracking & Admin Dashboard (JSP Reports & SLA Metrics View)                                  |
|   ----------------------------------------------------------------------------------------------   |
|   [EJB Container (Enterprise JavaBeans — Core Business Logic Tier)]:                               |
|     • Auto-Generate Complaint ID Bean (Sequential CMP-00001 upon Call/Mail ticket creation)        |
|     • Warranty & Service Charge Engine (Free if valid card; calculates Parts + Labor if Out-of-Warr)|
|     • Data Integrity & Non-Deletion Bean (Enforces business rule: strictly PROHIBITS deletion)       |
|     • Tracking & Performance Analytics Bean (Multi-key lookup: Order/Dispatch/CMP; Avg hours)     |
+----------------------------------------------------------------------------------------------------+
                                                  |
                                    (JDBC & JDBC Drivers / SQL Queries)
                                                  v
+----------------------------------------------------------------------------------------------------+
|                               3. DATA TIER / EIS TIER (Centralized Database)                       |
|   Centralized Database: Microsoft SQL Server (BugReportingDB) / Oracle 9i / MS Access             |
|   Core Tables: Users & Roles, Products, Customers, Orders, Dispatches, Warranties, Complaints       |
+----------------------------------------------------------------------------------------------------+
```

---

### 5. GUI STANDARDS DOCUMENT & UI SPECIFICATIONS

| Property | Standard Requirement | Implementation in System |
|---|---|---|
| **Document Theme & Scheme** | Corporate Telecom Blue & Light Gray Theme | `UITheme.PRIMARY` (#184C78) & Light Gray/Alice Blue (#F0F4F8) |
| **Form - Background Color** | Light Gray / Alice Blue | `UITheme.BG_MAIN` (`#F0F4F8`) applied across all forms |
| **Title - Font Size & Color** | 18pt Bold Sans-serif, Navy Blue (`#142D55`) | `UITheme.FONT_TITLE` (18pt Bold Segoe UI, Navy Blue) |
| **Sub-section Title** | 14pt Bold Sans-serif, Navy Blue | `UITheme.FONT_HEADER` (14pt Bold Segoe UI, Navy Blue) |
| **Title Alignment** | Center Aligned / Left Aligned | Headers Left Aligned; Section Titles Center Aligned |
| **Controls Background** | Inputs: White; Read-only/Auto: Light Silver; Primary: Royal Blue; Cancel: Slate Gray | `Color.WHITE`, `INPUT_DISABLED_BG` (#E2E8F0), `ROYAL_BLUE` (#005EB8), `SLATE_GRAY` (#6C7A89) |
| **Controls Foreground** | Inputs: Dark Charcoal / Black; Read-only: Muted Gray; Button: White; Error: Crimson Red | `TEXT_MAIN` (#212529), `TEXT_MUTED` (#64748B), `Color.WHITE`, `CRIMSON_RED` (#DC2626) |
| **Control Caption Style** | 10pt (Standard Labels), Dark Slate/Black, Segoe UI / Tahoma; 9pt (Helper note) | `FONT_CAPTION` / `FONT_CAPTION_BOLD` (13pt/10pt Segoe UI, Dark Slate #2C3E50) |
| **Control Alignments** | Text/Name/Address: Left; Qty/Cost: Right; Order ID / Dispatch No / CMP ID / Date: Center | Strictly applied in text fields and table column cell renderers |
| **Command Buttons** | Bottom-Right or Bottom-Center, Min-Width 100px, Height 34-38px, Text: White Center | `UITheme.RoundedButton` min-width 105px, height 36-38px, Delete button prohibited |

---

### 5. DATABASE SCHEMA & E-R MODEL

```mermaid
erDiagram
    USERS ||--o{ COMPLAINTS : assigned_to
    CUSTOMERS ||--o{ ORDERS : places
    PRODUCTS ||--o{ ORDERS : contains
    ORDERS ||--o{ DISPATCHES : fulfilled_by
    CUSTOMERS ||--o{ COMPLAINTS : lodges
    ORDERS ||--o{ COMPLAINTS : references
    DISPATCHES ||--o{ COMPLAINTS : tracks
```

#### Tables Summary:
- **`Users`**: `UserId`, `Username`, `Password`, `FullName`, `Role`, `Email`, `Status`
- **`Customers`**: `CustomerId`, `CustomerName`, `Phone`, `Email`, `Address`, `CreatedDate`
- **`Products`**: `ProductId`, `ProductCode`, `ProductName`, `Category`, `Features`, `WarrantyMonths`, `UnitPrice`
- **`Orders`**: `OrderId`, `OrderNumber`, `CustomerId`, `ProductId`, `Quantity`, `OrderDate`, `OrderStatus`, `OrderNotes`
- **`Dispatches`**: `DispatchId`, `DispatchNumber`, `OrderId`, `DispatchDate`, `WarrantyPeriodMonths`, `WarrantyStartDate`, `WarrantyEndDate`, `WarrantyCardNo`, `CarrierName`, `TrackingNo`, `DispatchStatus`
- **`Complaints`**: `ComplaintId`, `ComplaintNumber`, `OrderId`, `DispatchId`, `CustomerId`, `Source`, `FaultType`, `Description`, `HasWarrantyCard`, `IsUnderWarranty`, `EstimatedCost`, `Status`, `AssignedTechId`, `LodgeDate`, `ResolvedDate`, `ResolutionNotes`

---

### 6. CORE ALGORITHMS & BUSINESS LOGIC

#### A. Sequential Complaint Number Generation:
$$\text{NextId} = \max(\text{ComplaintId}) + 1$$
$$\text{ComplaintNumber} = \text{"CMP-"} + \text{NextId}$$

#### B. Warranty & Repair Fee Evaluation:
$$\text{IsFreeService} = (\text{CurrentDate} \le \text{WarrantyEndDate}) \land (\text{HasWarrantyCard} == \text{True})$$
$$\text{ServiceFee} = \begin{cases} 0.00 & \text{if } \text{IsFreeService} \\ \text{StandardRate (\$45.00+)} & \text{otherwise} \end{cases}$$

#### C. Turnaround Time Calculation (Admin Report):
$$\text{TurnaroundHours} = \frac{\text{DATEDIFF(MINUTE, LodgeDate, ResolvedDate)}}{60.0}$$

---

### 7. UNIT TESTING CHECKLIST & VERIFICATION

| Test Case | Description | Expected Output | Actual Result |
|---|---|---|---|
| **TC-01** | Admin login (`admin` / `admin123`) | Access full dashboard & turnaround metrics | PASS |
| **TC-02** | Call Center login (`callcenter1` / `call123`) | Access complaint lodging & order lookup | PASS |
| **TC-03** | Tech Support login (`tech1` / `tech123`) | Can update status, no delete option | PASS |
| **TC-04** | Search complaint by Order No `ORD-1001` | Displays matching complaint records | PASS |
| **TC-05** | Search complaint by Dispatch No `DISP-5001` | Displays matching complaint records | PASS |
| **TC-06** | Lodge complaint with card + active warranty | Service charge is $0.00 | PASS |
| **TC-07** | Lodge complaint without card | Service charge applied ($45.00) | PASS |
| **TC-08** | Auto-generation of Complaint Number | Generates sequential `CMP-100X` | PASS |
| **TC-09** | Update complaint status to Resolved | Sets `ResolvedDate` & recalculates avg hours | PASS |
| **TC-10** | Deletion prevention check | No deletion mechanism exists in UI/DAO | PASS |

---

### 8. USER CREDENTIALS TABLE

| Department | Username | Password | Role Code |
|---|---|---|---|
| **Administrator** | `admin` | `admin123` | `ADMIN` |
| **Dispatch & Order Management** | `dispatch1` | `dispatch123` | `DISPATCH_ORDER` |
| **Accounts Department** | `accountant` | `account123` | `ACCOUNTS` |
| **Call Center (Front-End)** | `callcenter1` | `call123` | `CALL_CENTER` |
| **Technical Support (Back-End)** | `tech1` | `tech123` | `TECH_SUPPORT` |
| **Back End Mail Team** | `mailteam1` | `mail123` | `MAIL_TEAM` |
