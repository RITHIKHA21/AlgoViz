@echo off
rem Compiles the app and the JUnit 5 tests, then runs every test.
rem The JUnit runner jar is downloaded once into lib\ (gitignored); it is only needed for testing.
setlocal EnableDelayedExpansion
cd /d "%~dp0"
set JUNIT_VER=1.11.4
set JUNIT=lib\junit-platform-console-standalone-%JUNIT_VER%.jar

if not exist "%JUNIT%" (
  echo Downloading JUnit %JUNIT_VER% runner...
  if not exist lib mkdir lib
  curl -fsSL -o "%JUNIT%" https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/%JUNIT_VER%/junit-platform-console-standalone-%JUNIT_VER%.jar
  if errorlevel 1 (
    echo Download failed. Check your internet connection.
    exit /b 1
  )
)

if exist out rmdir /s /q out
if exist out-test rmdir /s /q out-test
if exist sources.txt del sources.txt
if exist tests.txt del tests.txt
for /r src %%f in (*.java) do (
  set "p=%%f"
  set "p=!p:\=/!"
  echo "!p!">>sources.txt
)
for /r test %%f in (*.java) do (
  set "p=%%f"
  set "p=!p:\=/!"
  echo "!p!">>tests.txt
)

javac -encoding UTF-8 -d out @sources.txt || exit /b 1
javac -encoding UTF-8 -d out-test -cp "out;%JUNIT%" @tests.txt || exit /b 1
java -Djava.awt.headless=true -jar "%JUNIT%" execute -cp "out;out-test" --scan-classpath --disable-banner --details=tree
