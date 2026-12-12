@echo off
cd /d "%~dp0"
echo ===================================================
echo  Running FreshMart Automated Test Suite (CI6115)...
echo  Kingston University - Student ID: 2703047
echo ===================================================
if not exist "bin\freshmart\test\K2703047_TestRunner.class" (
    echo [NOTICE] Compiling Java classes before launching...
    if not exist "bin" mkdir bin
    javac -encoding UTF-8 -d bin src\freshmart\model\*.java src\freshmart\datastructure\*.java src\freshmart\algorithm\*.java src\freshmart\repository\*.java src\freshmart\service\*.java src\freshmart\ui\*.java src\freshmart\test\*.java
)
java -cp bin freshmart.ui.K2703047_AppLauncher --test
pause
