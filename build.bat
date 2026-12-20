@echo off
setlocal
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] JDK not found. Install JDK 11 or later and add javac to PATH.
    exit /b 1
)

set "TASK=%~1"
if "%TASK%"=="" set "TASK=run"

if exist out rmdir /s /q out
mkdir out

echo Compiling...
javac --release 11 -encoding UTF-8 -cp "lib/*" -d out src\main\java\enums\*.java src\main\java\entities\*.java src\main\java\world\*.java src\main\java\game\*.java src\main\java\util\*.java src\main\java\gui\*.java src\main\java\main\*.java
if errorlevel 1 exit /b 1
xcopy /E /I /Y /Q "src\main\java\images" "out\images" >nul

if /i "%TASK%"=="test" (
    javac --release 11 -encoding UTF-8 -cp "out;lib/*" -d out src\test\java\tests\*.java
    if errorlevel 1 exit /b 1
    java -cp "out;lib/*" tests.GameTests
    exit /b
)
java -cp "out;lib/*" main.Main
