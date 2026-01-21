@echo off
echo Cleaning old builds...
if exist out rmdir /s /q out
mkdir out

echo Compiling Shadow Syndicate packages...

javac -encoding UTF-8 -cp ".;lib/*" -d out ^
src\main\java\entities\*.java ^
src\main\java\enums\*.java ^
src\main\java\game\*.java ^
src\main\java\util\*.java ^
src\main\java\world\*.java ^
src\main\java\main\*.java ^
src\main\java\gui\*.java

if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed.
    pause
    exit /b %errorlevel%
)

echo [SUCCESS] Compilation complete. 
echo Launching Game...
java -cp "out;lib/*" main.Main
pause