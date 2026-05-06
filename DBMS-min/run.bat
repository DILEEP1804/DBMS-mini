@echo off
echo ==============================================
echo  Online Quiz Management System - Java Server
echo ==============================================

set "JAR_NAME=mysql-connector-j-8.3.0.jar"

REM Check if MySQL connector exists, if not, download it
if not exist "%JAR_NAME%" (
    echo [1/3] Downloading MySQL JDBC Driver...
    curl -L -o "%JAR_NAME%" "https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.3.0/mysql-connector-j-8.3.0.jar"
    if errorlevel 1 (
        echo Failed to download the MySQL Connector. Please check your internet connection.
        exit /b
    )
) else (
    echo [1/3] MySQL JDBC Driver found.
)

REM Compile the Java files
echo [2/3] Compiling Java classes...
if not exist "bin" mkdir bin
javac -cp "%JAR_NAME%" src/model/*.java src/db/*.java src/dao/*.java src/server/*.java -d bin
if errorlevel 1 (
    echo Compilation failed.
    exit /b
)

REM Run the server
echo [3/3] Starting the Server...
echo ----------------------------------------------
java -cp "bin;%JAR_NAME%" server.QuizServer
