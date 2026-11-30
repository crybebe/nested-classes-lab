@echo off
chcp 65001 >nul
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out src\ua\edu\nested\*.java || exit /b 1
echo ^>^>^> MAIN
java -Dfile.encoding=UTF-8 -cp out ua.edu.nested.Main
echo.
echo ^>^>^> TESTS
java -Dfile.encoding=UTF-8 -cp out ua.edu.nested.Tests
pause
