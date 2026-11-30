# 13 Form in this repo is the first version you can skip this, check Full Document v11 that is the lastest version you can check all CRS of this project in Full Document v11 #
-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

# A centralized **Java Desktop Enterprise Application** developed for **Nochim Companies (Can Tho Branch)** to automate electronic device distribution workflows, warranty verification, spare-part inventory, and after-sales customer support operations.

# Install Tutorial
- Step 1: Set up database. First of all open SSMS (if you don't have SSMS you can Download SSMS 21or higher), Next create the database BugReportingDB, later Create all 11 relational tables (Users, Cities, ServiceCenters, Customers, Products, ProductCategories, Orders, Dispatches, Complaints, Components, EquipmentRequests). Final populate default master data, sample orders, dispatches, complaints, and 17 preset user accounts.
- Step 2: Connect DB. First Open src/bugreportingsystem/db/DBConnection.java, Second update the connection string credentials to match your local SQL Server configuration (default port 1433, database BugReportingDB, SQL Server Authentication sa / password). Final ensure TCP/IP is enabled in SQL Server Configuration Manager and the SQL Server service is restarted if modified.
- Step 3: Build & Run the Application.
    + You can run with NetBeans IDE: The first Open NetBeans IDE ➔ File ➔ Open Project ➔ Select the BugReportingSystem folder, the second Verify that lib/mssql-jdbc.jar is linked under Project Properties ➔ Libraries. Final press run project to launch
    + Run Standalone JAR: The first Double-click build_app.bat to recompile any source changes, or navigate directly to the dist/ folder next open terminal. Final run on terminal this command "java -jar dist/BugReportingSystem.jar"
