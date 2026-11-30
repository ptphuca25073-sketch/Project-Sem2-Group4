-- Database Schema for Telecom Product Bug Reporting & After-Sales Support System
USE BugReportingDB;
GO

SET ANSI_NULLS ON;
GO
SET QUOTED_IDENTIFIER ON;
GO

-- Drop tables if already exist (order matters for FK constraints)
IF OBJECT_ID('Complaints', 'U') IS NOT NULL DROP TABLE Complaints;
IF OBJECT_ID('Dispatches', 'U') IS NOT NULL DROP TABLE Dispatches;
IF OBJECT_ID('Orders', 'U') IS NOT NULL DROP TABLE Orders;
IF OBJECT_ID('Products', 'U') IS NOT NULL DROP TABLE Products;
IF OBJECT_ID('Customers', 'U') IS NOT NULL DROP TABLE Customers;
IF OBJECT_ID('ServiceCenters', 'U') IS NOT NULL DROP TABLE ServiceCenters;
IF OBJECT_ID('Cities', 'U') IS NOT NULL DROP TABLE Cities;
IF OBJECT_ID('Users', 'U') IS NOT NULL DROP TABLE Users;
GO

-- 1. Users Table (Role-based access: Admin, DispatchOrder, Accounts, CallCenter, TechnicalSupport, MailTeam)
CREATE TABLE Users (
    UserId INT IDENTITY(1,1) PRIMARY KEY,
    Username NVARCHAR(50) UNIQUE NOT NULL,
    Password NVARCHAR(100) NOT NULL,
    FullName NVARCHAR(100) NOT NULL,
    Role NVARCHAR(50) NOT NULL,
    Email NVARCHAR(100) NULL,
    Region NVARCHAR(50) DEFAULT 'ALL',
    Status NVARCHAR(20) DEFAULT 'ACTIVE'
);
GO

-- 2. Cities Table
CREATE TABLE Cities (
    CityId INT IDENTITY(1,1) PRIMARY KEY,
    CityCode NVARCHAR(20) UNIQUE NOT NULL,
    CityName NVARCHAR(100) NOT NULL,
    Region NVARCHAR(50) NULL,
    Status NVARCHAR(20) DEFAULT 'ACTIVE'
);
GO

-- 3. Service Centers Table
CREATE TABLE ServiceCenters (
    CenterId INT IDENTITY(1,1) PRIMARY KEY,
    CenterCode NVARCHAR(20) UNIQUE NOT NULL,
    CenterName NVARCHAR(100) NOT NULL,
    CityId INT NOT NULL FOREIGN KEY REFERENCES Cities(CityId),
    Address NVARCHAR(255) NOT NULL,
    Phone NVARCHAR(30) NOT NULL,
    Email NVARCHAR(100) NULL,
    ManagerName NVARCHAR(100) NULL,
    Status NVARCHAR(20) DEFAULT 'ACTIVE'
);
GO

-- 4. Customers Table
CREATE TABLE Customers (
    CustomerId INT IDENTITY(1,1) PRIMARY KEY,
    CustomerName NVARCHAR(100) NOT NULL,
    Phone NVARCHAR(30) NOT NULL,
    Email NVARCHAR(100) NULL,
    Address NVARCHAR(255) NULL,
    CreatedDate DATETIME DEFAULT GETDATE()
);
GO

-- 5. Products Table
CREATE TABLE Products (
    ProductId INT IDENTITY(1,1) PRIMARY KEY,
    ProductCode NVARCHAR(50) UNIQUE NOT NULL,
    ProductName NVARCHAR(100) NOT NULL,
    Category NVARCHAR(50) NOT NULL,
    Features NVARCHAR(255) NULL,
    WarrantyMonths INT DEFAULT 12,
    UnitPrice DECIMAL(18, 2) DEFAULT 0.00
);
GO

-- 6. Orders Table
CREATE TABLE Orders (
    OrderId INT IDENTITY(1,1) PRIMARY KEY,
    OrderNumber NVARCHAR(50) UNIQUE NOT NULL,
    CustomerId INT NOT NULL FOREIGN KEY REFERENCES Customers(CustomerId),
    ProductId INT NOT NULL FOREIGN KEY REFERENCES Products(ProductId),
    Quantity INT DEFAULT 1,
    OrderDate DATETIME DEFAULT GETDATE(),
    OrderStatus NVARCHAR(50) DEFAULT 'Pending',
    OrderNotes NVARCHAR(255) NULL
);
GO

-- 7. Dispatches Table
CREATE TABLE Dispatches (
    DispatchId INT IDENTITY(1,1) PRIMARY KEY,
    DispatchNumber NVARCHAR(50) UNIQUE NOT NULL,
    OrderId INT NOT NULL FOREIGN KEY REFERENCES Orders(OrderId),
    DispatchDate DATETIME DEFAULT GETDATE(),
    WarrantyPeriodMonths INT NOT NULL,
    WarrantyStartDate DATE NOT NULL,
    WarrantyEndDate DATE NOT NULL,
    WarrantyCardNo NVARCHAR(50) NOT NULL,
    CarrierName NVARCHAR(100) NULL,
    TrackingNo NVARCHAR(100) NULL,
    DispatchStatus NVARCHAR(50) DEFAULT 'Delivered'
);
GO

-- 8. Complaints Table
CREATE TABLE Complaints (
    ComplaintId INT IDENTITY(1001, 1) PRIMARY KEY,
    ComplaintNumber NVARCHAR(50) NOT NULL,
    OrderId INT NOT NULL FOREIGN KEY REFERENCES Orders(OrderId),
    DispatchId INT NULL FOREIGN KEY REFERENCES Dispatches(DispatchId),
    CustomerId INT NOT NULL FOREIGN KEY REFERENCES Customers(CustomerId),
    Source NVARCHAR(50) DEFAULT 'CALL_CENTER',
    FaultType NVARCHAR(100) NOT NULL,
    Description NVARCHAR(MAX) NOT NULL,
    HasWarrantyCard BIT DEFAULT 0,
    IsUnderWarranty BIT DEFAULT 0,
    EstimatedCost DECIMAL(18, 2) DEFAULT 0.00,
    Status NVARCHAR(50) DEFAULT 'Open',
    AssignedTechId INT NULL FOREIGN KEY REFERENCES Users(UserId),
    LodgeDate DATETIME DEFAULT GETDATE(),
    ResolvedDate DATETIME NULL,
    ResolutionNotes NVARCHAR(MAX) NULL
);
GO

-- Seed default user accounts (all 16 regional presets + system admin)
INSERT INTO Users (Username, Password, FullName, Role, Email, Region) VALUES
('admin_an',    'admin123',    'Administrator An',              'ADMIN',          'admin_an@tele-comsupport.com',   'ALL'),
('admin',       'admin123',    'System Administrator',          'ADMIN',          'admin@tele-comsupport.com',      'ALL'),
('callcenter1', 'call123',     'Mary FrontDesk (South)',        'CALL_CENTER',    'frontdesk1@tele-comsupport.com', 'SOUTH'),
('callcenter2', 'call123',     'Ha FrontDesk (North)',          'CALL_CENTER',    'frontdesk2@tele-comsupport.com', 'NORTH'),
('callcenter3', 'call123',     'Thao FrontDesk (Central)',      'CALL_CENTER',    'frontdesk3@tele-comsupport.com', 'CENTRAL'),
('tech1',       'tech123',     'David Support Tech (South)',    'TECH_SUPPORT',   'tech1@tele-comsupport.com',      'SOUTH'),
('tech2',       'tech123',     'Tuan Support Tech (North)',     'TECH_SUPPORT',   'tech2@tele-comsupport.com',      'NORTH'),
('tech3',       'tech123',     'Bao Support Tech (Central)',    'TECH_SUPPORT',   'tech3@tele-comsupport.com',      'CENTRAL'),
('dispatch1',   'dispatch123', 'John Dispatcher (South)',       'DISPATCH_ORDER', 'dispatch1@tele-comsupport.com',  'SOUTH'),
('dispatch2',   'dispatch123', 'Quang Dispatcher (North)',      'DISPATCH_ORDER', 'dispatch2@tele-comsupport.com',  'NORTH'),
('dispatch3',   'dispatch123', 'Phuong Dispatcher (Central)',   'DISPATCH_ORDER', 'dispatch3@tele-comsupport.com',  'CENTRAL'),
('accountant',  'account123',  'Alice Accounts (South)',        'ACCOUNTS',       'accounts1@tele-comsupport.com',  'SOUTH'),
('accountant2', 'account123',  'Linh Accounts (North)',         'ACCOUNTS',       'accounts2@tele-comsupport.com',  'NORTH'),
('accountant3', 'account123',  'Hoang Accounts (Central)',      'ACCOUNTS',       'accounts3@tele-comsupport.com',  'CENTRAL'),
('mailteam1',   'mail123',     'Emma BackEnd Mail (South)',     'MAIL_TEAM',      'mail1@tele-comsupport.com',      'SOUTH'),
('mailteam2',   'mail123',     'Lan BackEnd Mail (North)',      'MAIL_TEAM',      'mail2@tele-comsupport.com',      'NORTH'),
('mailteam3',   'mail123',     'Minh BackEnd Mail (Central)',   'MAIL_TEAM',      'mail3@tele-comsupport.com',      'CENTRAL');
GO

-- Seed Cities
INSERT INTO Cities (CityCode, CityName, Region, Status) VALUES
('HN',  NCHAR(72) + NCHAR(224) + NCHAR(32) + NCHAR(78) + NCHAR(7897) + NCHAR(105), NCHAR(77) + NCHAR(105) + NCHAR(7873) + NCHAR(110) + NCHAR(32) + NCHAR(66) + NCHAR(7855) + NCHAR(99), 'ACTIVE'),
('HCM', NCHAR(72) + NCHAR(7891) + NCHAR(32) + NCHAR(67) + NCHAR(104) + NCHAR(237) + NCHAR(32) + NCHAR(77) + NCHAR(105) + NCHAR(110) + NCHAR(104), NCHAR(77) + NCHAR(105) + NCHAR(7873) + NCHAR(110) + NCHAR(32) + NCHAR(78) + NCHAR(97) + NCHAR(109), 'ACTIVE'),
('DN',  NCHAR(272) + NCHAR(224) + NCHAR(32) + NCHAR(78) + NCHAR(7861) + NCHAR(110) + NCHAR(103), NCHAR(77) + NCHAR(105) + NCHAR(7873) + NCHAR(110) + NCHAR(32) + NCHAR(84) + NCHAR(114) + NCHAR(117) + NCHAR(110) + NCHAR(103), 'ACTIVE'),
('HP',  NCHAR(72) + NCHAR(7843) + NCHAR(105) + NCHAR(32) + NCHAR(80) + NCHAR(104) + NCHAR(242) + NCHAR(110) + NCHAR(103), NCHAR(77) + NCHAR(105) + NCHAR(7873) + NCHAR(110) + NCHAR(32) + NCHAR(66) + NCHAR(7855) + NCHAR(99), 'ACTIVE'),
('CT',  NCHAR(67) + NCHAR(7847) + NCHAR(110) + NCHAR(32) + NCHAR(84) + NCHAR(104) + NCHAR(417), NCHAR(77) + NCHAR(105) + NCHAR(7873) + NCHAR(110) + NCHAR(32) + NCHAR(78) + NCHAR(97) + NCHAR(109), 'ACTIVE');
GO

-- Seed Service Centers
INSERT INTO ServiceCenters (CenterCode, CenterName, CityId, Address, Phone, Email, ManagerName, Status) VALUES
('CTR-HN01', N'Trung T' + NCHAR(226) + N'm B' + NCHAR(7843) + N'o H' + NCHAR(224) + N'nh C' + NCHAR(7847) + N'u Gi' + NCHAR(7845) + N'y', 1, N'123 C' + NCHAR(7847) + N'u Gi' + NCHAR(7845) + N'y, Q. C' + NCHAR(7847) + N'u Gi' + NCHAR(7845) + N'y, H' + NCHAR(224) + N' N' + NCHAR(7897) + N'i', '024-38392001', 'center.hn01@tele-comsupport.com', N'Nguy' + NCHAR(7877) + N'n V' + NCHAR(259) + N'n An', 'ACTIVE'),
('CTR-HN02', N'Trung T' + NCHAR(226) + N'm D' + NCHAR(7883) + N'ch V' + NCHAR(7908) + N' ' + NCHAR(272) + NCHAR(7889) + N'ng Da', 1, N'45 ' + NCHAR(272) + NCHAR(432) + NCHAR(7853) + N'ng L' + NCHAR(225) + N'ng, Q. ' + NCHAR(272) + NCHAR(7889) + N'ng Da, H' + NCHAR(224) + N' N' + NCHAR(7897) + N'i', '024-38392002', 'center.hn02@tele-comsupport.com', N'Tr' + NCHAR(7847) + N'n Th' + NCHAR(7883) + N' Mai', 'ACTIVE'),
('CTR-HCM01', N'Trung T' + NCHAR(226) + N'm B' + NCHAR(7843) + N'o H' + NCHAR(224) + N'nh Qu' + NCHAR(7853) + N'n 1', 2, N'88 L' + NCHAR(234) + N' L' + NCHAR(7875) + N'i, Q. 1, TP. HCM', '028-39391001', 'center.hcm01@tele-comsupport.com', N'L' + NCHAR(234) + N' Ho' + NCHAR(224) + N'ng Long', 'ACTIVE'),
('CTR-HCM02', N'Trung T' + NCHAR(226) + N'm D' + NCHAR(7883) + N'ch V' + NCHAR(7908) + N' T' + NCHAR(226) + N'n B' + NCHAR(236) + N'nh', 2, N'200 C' + NCHAR(7897) + N'ng H' + NCHAR(242) + N'a, Q. T' + NCHAR(226) + N'n B' + NCHAR(236) + N'nh, TP. HCM', '028-39391002', 'center.hcm02@tele-comsupport.com', N'Ph' + NCHAR(7841) + N'm Minh Tu' + NCHAR(7845) + N'n', 'ACTIVE'),
('CTR-DN01', N'Trung T' + NCHAR(226) + N'm K' + NCHAR(7923) + N' Thu' + NCHAR(7853) + N't ' + NCHAR(272) + NCHAR(224) + N' N' + NCHAR(7861) + N'ng', 3, N'50 Nguy' + NCHAR(7877) + N'n V' + NCHAR(259) + N'n Linh, Q. H' + NCHAR(7843) + N'i Ch' + NCHAR(226) + N'u, ' + NCHAR(272) + NCHAR(224) + N' N' + NCHAR(7861) + N'ng', '0236-3652001', 'center.dn01@tele-comsupport.com', NCHAR(272) + NCHAR(7863) + N'ng Qu' + NCHAR(7889) + N'c Vi' + NCHAR(7879) + N't', 'ACTIVE');
GO

-- Seed sample products
INSERT INTO Products (ProductCode, ProductName, Category, Features, WarrantyMonths, UnitPrice) VALUES
('TEL-MOB-01', 'Pro Telecom Mobile 5G', 'Mobile', 'SMS, Voice Recording, Caller ID, 5G', 12, 299.00),
('TEL-LL-02', 'Office Landline Deluxe', 'Landline', 'Speaker phone, Caller ID, Speed Dial, Parallel Line', 24, 79.00),
('TEL-WL-03', 'Cordless Wireless Phone X', 'Wireless Phone', 'Answering Machine, Built-in Phonebook, SMS', 12, 119.00),
('TEL-VOIP-04', 'Enterprise PBX Terminal', 'VoIP Terminal', 'Call Tracking, Multi-line, Voice Recording', 36, 450.00);
GO

-- Seed sample customer
INSERT INTO Customers (CustomerName, Phone, Email, Address) VALUES
('BSNL Corporate Office', '011-23344556', 'procurement@bsnl.co.in', 'Connaught Place, New Delhi'),
('Global Telecom Services', '022-87654321', 'support@globaltelecom.com', 'Nariman Point, Mumbai'),
('TechNova Labs Ltd', '080-99887766', 'contact@technova.com', 'Electronic City, Bangalore');
GO

-- Seed sample orders
INSERT INTO Orders (OrderNumber, CustomerId, ProductId, Quantity, OrderDate, OrderStatus, OrderNotes) VALUES
('ORD-1001', 1, 2, 5, DATEADD(DAY, -60, GETDATE()), 'Dispatched', 'Office expansion setup'),
('ORD-1002', 2, 3, 2, DATEADD(DAY, -20, GETDATE()), 'Dispatched', 'VIP guest line with answering m/c'),
('ORD-1003', 3, 1, 10, DATEADD(DAY, -5, GETDATE()), 'Pending', 'Field staff mobiles'),
('ORD-2026-001', 1, 1, 3, DATEADD(DAY, -2, GETDATE()), 'Dispatched', 'Sample order ORD-2026-001');
GO

-- Seed sample dispatches
INSERT INTO Dispatches (DispatchNumber, OrderId, DispatchDate, WarrantyPeriodMonths, WarrantyStartDate, WarrantyEndDate, WarrantyCardNo, CarrierName, TrackingNo, DispatchStatus) VALUES
('DISP-5001', 1, DATEADD(DAY, -58, GETDATE()), 24, CAST(DATEADD(DAY, -58, GETDATE()) AS DATE), CAST(DATEADD(MONTH, 24, DATEADD(DAY, -58, GETDATE())) AS DATE), 'WARR-9901', 'BlueDart', 'BD789123', 'Delivered'),
('DISP-5002', 2, DATEADD(DAY, -18, GETDATE()), 12, CAST(DATEADD(DAY, -18, GETDATE()) AS DATE), CAST(DATEADD(MONTH, 12, DATEADD(DAY, -18, GETDATE())) AS DATE), 'WARR-9902', 'DHL Express', 'DHL556677', 'Delivered');
GO

-- Seed sample complaints
INSERT INTO Complaints (ComplaintNumber, OrderId, DispatchId, CustomerId, Source, FaultType, Description, HasWarrantyCard, IsUnderWarranty, EstimatedCost, Status, AssignedTechId, LodgeDate, ResolvedDate, ResolutionNotes) VALUES
('CMP-1001', 1, 1, 1, 'CALL_CENTER', 'Speaker Phone Static', 'Customer reports loud buzz sound when activating speaker phone during parallel call.', 1, 1, 0.00, 'Resolved', 6, DATEADD(DAY, -10, GETDATE()), DATEADD(DAY, -8, GETDATE()), 'Replaced faulty audio IC under warranty. Device tested clean.'),
('CMP-1002', 2, 2, 2, 'EMAIL_HELPDESK', 'Answering Machine Memory Full', 'Email received via helpdesk@tele-comsupport.com: Recorded messages fail to play back.', 1, 1, 0.00, 'In Progress', 6, DATEADD(DAY, -2, GETDATE()), NULL, 'Inspecting firmware memory storage module.');
GO


-- ==========================================
-- MERGED: add_components_table.sql
-- ==========================================
-- Add Component / Spare Part Inventory Management Table
USE BugReportingDB;
GO

IF OBJECT_ID('Components', 'U') IS NULL
BEGIN
    CREATE TABLE Components (
        ComponentId INT IDENTITY(1,1) PRIMARY KEY,
        ComponentCode NVARCHAR(50) UNIQUE NOT NULL,      -- e.g. COMP-TOSH-01, COMP-HP-02
        ComponentName NVARCHAR(100) NOT NULL,             -- e.g. Answering Machine TAM Chipset
        Category NVARCHAR(50) NOT NULL,                  -- Chipset, IC, Display, Audio, Power, Cable
        Brand NVARCHAR(50) NOT NULL,                     -- Toshiba, Sony, Panasonic, Samsung, Intel, etc.
        Supplier NVARCHAR(100) NOT NULL,                  -- Hong Phat Store, DigiKey Corp, Minh Duc Electronics, etc.
        QuantityInStock INT DEFAULT 0,
        UnitPrice DECIMAL(18, 2) DEFAULT 0.00,
        WarrantyMonths INT DEFAULT 12,
        Status NVARCHAR(20) DEFAULT 'ACTIVE',
        Description NVARCHAR(255) NULL
    );
END
GO

-- Seed sample components if empty
IF NOT EXISTS (SELECT 1 FROM Components)
BEGIN
    INSERT INTO Components (ComponentCode, ComponentName, Category, Brand, Supplier, QuantityInStock, UnitPrice, WarrantyMonths, Status, Description)
    VALUES
    ('COMP-TOSH-001', N'Answering Machine TAM Chipset TC94A', 'Chipset', 'Toshiba', 'Hong Phat Store', 45, 55.00, 12, 'ACTIVE', N'Voice recording audio DSP memory module'),
    ('COMP-TOSH-002', N'Toshiba Microcontroller MCU 8-bit', 'IC', 'Toshiba', 'Hong Phat Store', 60, 32.00, 24, 'ACTIVE', N'Main control processor for telecom phones'),
    ('COMP-SONY-001', N'Speaker Transducer 8-Ohm Dynamic', 'Audio', 'Sony', 'Minh Duc Electronics', 80, 18.00, 12, 'ACTIVE', N'High clarity handset dynamic speaker'),
    ('COMP-PANA-001', N'LCD Backlight Module 16x2 HD', 'Display', 'Panasonic', 'Hong Phat Store', 35, 28.50, 12, 'ACTIVE', N'Backlit alphanumeric display panel'),
    ('COMP-TI-001',   N'DC Power Step-down Regulator LM2596', 'Power', 'Texas Instruments', 'Global Tech Supplies', 120, 14.00, 12, 'ACTIVE', N'12V to 5V power regulation converter'),
    ('COMP-FOX-001',  N'High-Speed RJ11/RJ45 Patch Cord Gold', 'Cable', 'Foxconn', 'Hong Phat Store', 200, 6.50, 6, 'ACTIVE', N'Telecom signal connection high purity cable');
END
GO


GO
-- ==========================================
-- MERGED: add_equipment_requests.sql
-- ==========================================
-- Add EquipmentRequests table
USE BugReportingDB;
GO

IF OBJECT_ID('EquipmentRequests', 'U') IS NULL
BEGIN
    CREATE TABLE EquipmentRequests (
        RequestId INT IDENTITY(1,1) PRIMARY KEY,
        RequestCode NVARCHAR(50) UNIQUE NOT NULL, -- e.g. REQ-EQ-0001
        ComplaintId INT NOT NULL FOREIGN KEY REFERENCES Complaints(ComplaintId),
        RequestedByTechId INT NOT NULL FOREIGN KEY REFERENCES Users(UserId),
        EquipmentName NVARCHAR(100) NOT NULL,    -- e.g. Audio IC Chip, Motherboard Module, Mic Cable, etc.
        Quantity INT DEFAULT 1,
        UnitCost DECIMAL(18, 2) DEFAULT 0.00,
        TotalCost DECIMAL(18, 2) DEFAULT 0.00,
        Urgency NVARCHAR(20) DEFAULT 'Normal',  -- 'Normal', 'High', 'Urgent'
        Reason NVARCHAR(255) NULL,
        Status NVARCHAR(50) DEFAULT 'Pending',   -- 'Pending', 'Approved', 'Dispatched', 'Rejected'
        ApprovedBy INT NULL FOREIGN KEY REFERENCES Users(UserId),
        RequestDate DATETIME DEFAULT GETDATE(),
        ProcessedDate DATETIME NULL
    );
END
GO

-- Seed sample equipment request if empty
IF NOT EXISTS (SELECT 1 FROM EquipmentRequests)
BEGIN
    INSERT INTO EquipmentRequests (RequestCode, ComplaintId, RequestedByTechId, EquipmentName, Quantity, UnitCost, TotalCost, Urgency, Reason, Status, RequestDate)
    VALUES 
    ('REQ-EQ-1001', 1001, 5, N'Audio IC Chip ALC892', 1, 45.00, 45.00, 'Urgent', N'Thay thế linh kiện âm thanh bị rè loa ngoài', 'Approved', DATEADD(DAY, -7, GETDATE())),
    ('REQ-EQ-1002', 1002, 5, N'Memory Storage Module Flash 64MB', 1, 55.00, 55.00, 'High', N'Bộ nhớ máy trả lời tự động bị hỏng', 'Pending', DATEADD(DAY, -1, GETDATE()));
END
GO


GO
-- ==========================================
-- MERGED: add_product_categories.sql
-- ==========================================
-- Table: ProductCategories
-- Purpose: Organizes devices into clear categories for streamlined order management and repair reporting.
-- Inputs: Category Code, Category Name, Description.
-- Outputs: Category record created or updated in the database.

USE BugReportingDB;
GO

SET ANSI_NULLS ON;
GO
SET QUOTED_IDENTIFIER ON;
GO

IF OBJECT_ID('ProductCategories', 'U') IS NULL
BEGIN
    CREATE TABLE ProductCategories (
        CategoryId INT IDENTITY(1,1) PRIMARY KEY,
        CategoryCode NVARCHAR(50) UNIQUE NOT NULL,
        CategoryName NVARCHAR(100) NOT NULL,
        Description NVARCHAR(255) NULL,
        CreatedDate DATETIME DEFAULT GETDATE(),
        Status NVARCHAR(20) DEFAULT 'ACTIVE'
    );
END
GO

-- Seed default categories matching existing telecom devices
IF NOT EXISTS (SELECT 1 FROM ProductCategories WHERE CategoryCode = 'CAT-MOB')
    INSERT INTO ProductCategories (CategoryCode, CategoryName, Description, Status)
    VALUES ('CAT-MOB', 'Mobile', 'Mobile phones, smartphones and 5G cellular communication terminals', 'ACTIVE');

IF NOT EXISTS (SELECT 1 FROM ProductCategories WHERE CategoryCode = 'CAT-LL')
    INSERT INTO ProductCategories (CategoryCode, CategoryName, Description, Status)
    VALUES ('CAT-LL', 'Landline', 'Fixed-line telephone devices, parallel line and speakerphone terminals', 'ACTIVE');

IF NOT EXISTS (SELECT 1 FROM ProductCategories WHERE CategoryCode = 'CAT-WL')
    INSERT INTO ProductCategories (CategoryCode, CategoryName, Description, Status)
    VALUES ('CAT-WL', 'Wireless Phone', 'Cordless DECT wireless telecom handsets and base stations with answering machine', 'ACTIVE');

IF NOT EXISTS (SELECT 1 FROM ProductCategories WHERE CategoryCode = 'CAT-VOIP')
    INSERT INTO ProductCategories (CategoryCode, CategoryName, Description, Status)
    VALUES ('CAT-VOIP', 'VoIP Terminal', 'Enterprise IP PBX terminals, VoIP gateways, and SIP conferencing systems', 'ACTIVE');
GO

GO
