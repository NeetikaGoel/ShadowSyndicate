@echo off
rem Shadow Syndicate: Ledger of Gold. Type "build.bat help" to list the tasks.
setlocal
cd /d "%~dp0"

set "TASK=%~1"
if "%TASK%"=="" set "TASK=run"
for %%T in (run demo compile test uitest jar exe) do if /i "%TASK%"=="%%T" goto build
goto usage

:build
where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] JDK not found. Install JDK 11 or later and make sure javac is on PATH.
    exit /b 1
)
set "MAIN=src\main\java"
if exist out rmdir /s /q out
mkdir out
echo Compiling...
javac --release 11 -encoding UTF-8 -cp "lib/*" -d out %MAIN%\enums\*.java %MAIN%\entities\*.java %MAIN%\world\*.java %MAIN%\game\*.java %MAIN%\util\*.java %MAIN%\audio\*.java %MAIN%\gui\*.java %MAIN%\main\*.java
if errorlevel 1 exit /b 1
goto %TASK%

:run
java -cp "out;lib/*" main.Main
exit /b

:demo
echo Demo mode: every heist is open. Progress is kept apart from your own save.
java -Dshadow.unlock=true -Dshadow.home="%USERPROFILE%\.shadow-syndicate-demo" -cp "out;lib/*" main.Main
exit /b

:compile
echo Done. Classes are in "out".
exit /b 0

:test
call :compiletests || exit /b 1
java -cp "out;lib/*" tests.GameTests || exit /b 1
java -cp "out;lib/*" audio.AudioTest
exit /b

:uitest
call :compiletests || exit /b 1
echo A game window will open and play itself for about 30 seconds. Please leave the mouse alone.
java -Dshadow.home="%TEMP%\shadow-syndicate-uitest-%RANDOM%" -cp "out;lib/*" gui.WindowTest
exit /b

:compiletests
javac --release 11 -encoding UTF-8 -cp "out;lib/*" -d out src\test\java\tests\*.java src\test\java\audio\*.java src\test\java\gui\*.java
exit /b

:jar
call :makejar || exit /b 1
echo Done. Start it with: java -jar dist\ShadowSyndicate.jar
exit /b 0

:makejar
where jar >nul 2>nul
if errorlevel 1 (
    echo [ERROR] jar not found. Add the JDK "bin" folder to PATH.
    exit /b 1
)
if not exist dist\lib mkdir dist\lib
copy /y lib\gson-2.10.1.jar dist\lib >nul || exit /b 1
> out\manifest.txt echo Class-Path: lib/gson-2.10.1.jar
jar --create --file dist\ShadowSyndicate.jar --manifest out\manifest.txt --main-class main.Main -C out enums -C out entities -C out world -C out game -C out util -C out audio -C out gui -C out main
exit /b

:exe
where jpackage >nul 2>nul
if errorlevel 1 (
    echo [ERROR] jpackage not found. It comes with JDK 14 and later.
    exit /b 1
)
if exist "dist\Shadow Syndicate" (
    echo [ERROR] "dist\Shadow Syndicate" already exists. Move or delete it, then run this again.
    exit /b 1
)
call :makejar || exit /b 1
mkdir out\package\lib
copy /y dist\ShadowSyndicate.jar out\package >nul || exit /b 1
copy /y dist\lib\*.jar out\package\lib >nul || exit /b 1
echo Packaging. This takes a minute...
jpackage --type app-image --name "Shadow Syndicate" --app-version 1.0.0 --input out\package --main-jar ShadowSyndicate.jar --add-modules java.desktop,java.sql,jdk.unsupported --dest dist
if errorlevel 1 exit /b 1
echo Done. Start "dist\Shadow Syndicate\Shadow Syndicate.exe". Share the whole folder; players do not need Java.
echo Note: the app is not code signed, so Windows Smart App Control or SmartScreen may block it.
exit /b 0

:usage
echo Usage: build.bat [task]
echo.
echo   run      Compile and play (default)
echo   demo     Compile and play with every heist open, using a separate save
echo   compile  Compile only
echo   test     Compile and run the rules and audio tests
echo   uitest   Compile and play through the real window automatically
echo   jar      Create dist\ShadowSyndicate.jar
echo   exe      Create a Windows app folder that runs without Java installed
echo.
echo Type it as .\build.bat in PowerShell, Command Prompt and the VS Code terminal.
if /i "%TASK%"=="help" exit /b 0
exit /b 1
