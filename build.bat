@echo off
setlocal
cd /d "%~dp0"

echo Shadow Syndicate - build and launch
echo.

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] JDK not found. Install JDK 11 or later and add javac to PATH.
    pause
    exit /b 1
)

if not exist "lib\gson-2.10.1.jar" (
    echo [ERROR] Missing bundled dependency: lib\gson-2.10.1.jar
    pause
    exit /b 1
)

if not exist out mkdir out

echo Compiling source files...
javac -encoding UTF-8 -cp ".;lib/*" -d out ^
src\main\java\entities\*.java ^
src\main\java\enums\*.java ^
src\main\java\game\*.java ^
src\main\java\util\*.java ^
src\main\java\world\*.java ^
src\main\java\main\*.java ^
src\main\java\gui\*.java

if errorlevel 1 (
    echo.
    echo [ERROR] Compilation failed. Review the compiler output above.
    pause
    exit /b 1
)

if exist "src\main\java\images" (
    if not exist "out\images" mkdir "out\images"
    xcopy /E /I /Y "src\main\java\images\*" "out\images\" >nul
)

echo [READY] Launching Shadow Syndicate...
java -cp "out;lib/*" main.Main
if errorlevel 1 (
    echo.
    echo [ERROR] The game closed with an error.
)
pause
