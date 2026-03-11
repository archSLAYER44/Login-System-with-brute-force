Login System and 2FA Code Generator

This project contains two Java Swing applications:
1. App1: Main Login System (Requires Database Setup)
2. App2: 2FA Code Generator

## App 1 Setup Instructions
The Main Login System requires SQLite to operate smoothly.

### How to add `sqlite-jdbc` to the classpath
Ensure the `sqlite-jdbc-x.x.x.jar` (any modern version > 3.42) file is properly situated alongside your source files or referenced explicitly in your IDE.

#### Using Command Line (Windows)
1. Download a reliable `sqlite-jdbc.jar` and drop it into the `App1` source folder.
2. Compile and run:
   cd "App1"
   javac -cp ".;sqlite-jdbc.jar" *.java
   java -cp ".;sqlite-jdbc.jar" Main

#### Using IntelliJ IDEA
1. Open the broader project folder environment.
2. Go to File -> Project Structure -> Modules -> Dependencies tab.
3. Click the '+' sign -> JARs or Directories.
4. Select the downloaded `sqlite-jdbc.jar` file.
5. Apply settings and confirm.

#### Using Eclipse
1. Right-click your active project workspace -> Build Path -> Configure Build Path.
2. Navigate swiftly to the Libraries tab.
3. Use "Add External JARs...".
4. Source and select `sqlite-jdbc.jar`.
5. Apply -> Close.

## Design Details
- 2FA mechanisms align directly via standard byte hashing using `"JAVAPROJECT2026SECRET"`. Both applications sync their times via system clock logic implicitly.
- Code conforms directly to Object Oriented Programming structural standards and encapsulations.
