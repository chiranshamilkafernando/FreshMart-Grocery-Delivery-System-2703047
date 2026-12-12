@echo off
cd /d "%~dp0"
echo ===================================================
echo  FreshMart Grocery Delivery System - CI6115
echo  Student ID: 2703047 - Compiling Java Source Files
echo ===================================================
if not exist "bin" mkdir bin
javac -encoding UTF-8 -d bin src\freshmart\model\*.java src\freshmart\datastructure\*.java src\freshmart\algorithm\*.java src\freshmart\repository\*.java src\freshmart\service\*.java src\freshmart\ui\*.java src\freshmart\test\*.java
if %errorlevel% equ 0 (
    echo [SUCCESS] Compilation completed without errors.
) else (
    echo [ERROR] Compilation failed.
)
pause
