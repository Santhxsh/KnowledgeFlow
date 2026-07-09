@echo off
echo =======================================================================
echo            KNOWLEDGEFLOW - KNOWLEDGE MANAGEMENT SYSTEM BUILDER
echo =======================================================================
echo.

:: Check Java Compiler
where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Java Compiler javac was not found in your system PATH.
    echo Please make sure JDK is installed and added to your system environment variables.
    pause
    exit /b 1
)

:: Create output directory if not exists
if not exist bin (
    mkdir bin
)

echo [1/2] Compiling Java classes to bin/...
javac -d bin -sourcepath src src\com\knowledgeflow\Main.java
if errorlevel 1 (
    echo [ERROR] Compilation failed. See compiler output above.
    pause
    exit /b 1
)
echo [1/2] Compilation successful!
echo.

echo [2/2] Launching KnowledgeFlow Swing Application...
java -cp bin com.knowledgeflow.Main
if errorlevel 1 (
    echo [WARNING] Application exited with non-zero code.
)

echo.
echo Application finished.
pause
