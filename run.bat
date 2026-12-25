@echo off
if not exist bin mkdir bin
javac -d bin src\pojo\*.java src\helper\*.java src\dao\*.java src\main\*.java
if errorlevel 1 (
    pause
    exit /b 1
)
java -cp "bin;lib/*" main.Main
pause
