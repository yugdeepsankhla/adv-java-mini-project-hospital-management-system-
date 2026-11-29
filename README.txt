HOSPITAL MANAGEMENT SYSTEM - Advanced Java Mini Project
=======================================================

Files
-----
hospital_db.sql        : creates the database and tables
HospitalManagement.java: the whole application (Swing GUI + JDBC)

Requirements
------------
1. JDK 8 or newer (javac and java commands)
2. MySQL Server (and MySQL Workbench, optional)
3. MySQL Connector/J jar (download "mysql-connector-j-x.x.x.jar" from
   https://dev.mysql.com/downloads/connector/j/ and place it in the same folder)

Steps
-----
1. Create the database:
   Open MySQL Workbench, open hospital_db.sql, and click Run.
   (Or in a terminal:  mysql -u root -p < hospital_db.sql )

2. Set your MySQL password:
   Open HospitalManagement.java and change DB_PASSWORD = "root"
   to your own MySQL root password. Change DB_USER too if you don't use root.

3. Compile (Windows, in the project folder):
   javac -cp ".;mysql-connector-j-9.1.0.jar" HospitalManagement.java
   (Replace the jar name with the one you downloaded.)

4. Run:
   java -cp ".;mysql-connector-j-9.1.0.jar" HospitalManagement

Features
--------
Patients tab     : add patient, view all, delete patient (also deletes their appointments)
Appointments tab : book appointment (needs a valid Patient ID), view all, cancel

Troubleshooting
---------------
- "MySQL driver not found"  -> the jar is missing from -cp.
- "Access denied"           -> wrong DB_USER / DB_PASSWORD in the code.
- "Unknown database"        -> run hospital_db.sql first.
- "Could not book"          -> the Patient ID does not exist; check the Patients tab.
