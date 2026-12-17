@echo off
rem Builds the release files:
rem   dist\AlgoViz.jar        - runs anywhere Java 21+ is installed (double-click, or: java -jar AlgoViz.jar)
rem   dist\AlgoViz\AlgoViz.exe - a self-contained app folder with its own Java runtime (no Java needed)
setlocal EnableDelayedExpansion
cd /d "%~dp0"
set VERSION=1.0

if exist out rmdir /s /q out
if exist dist rmdir /s /q dist
if exist sources.txt del sources.txt
for /r src %%f in (*.java) do (
  set "p=%%f"
  set "p=!p:\=/!"
  echo "!p!">>sources.txt
)

echo [1/3] Compiling...
javac -encoding UTF-8 --release 21 -d out @sources.txt || exit /b 1

echo [2/3] Packaging AlgoViz.jar...
mkdir dist
jar --create --file dist\AlgoViz.jar --main-class com.algoviz.App -C out . || exit /b 1

echo [3/3] Building the self-contained app with jpackage...
mkdir dist\input
copy /y dist\AlgoViz.jar dist\input\ >nul
jpackage --type app-image --name AlgoViz --app-version %VERSION% ^
  --input dist\input --main-jar AlgoViz.jar --main-class com.algoviz.App ^
  --icon packaging\algoviz.ico --vendor "AlgoViz" ^
  --add-modules java.base,java.desktop ^
  --jlink-options "--strip-debug --no-man-pages --no-header-files --compress=zip-6" ^
  --description "Algorithm visualizer in pure Java Swing" ^
  --dest dist || exit /b 1
rmdir /s /q dist\input

echo.
echo Done:
echo   dist\AlgoViz.jar
echo   dist\AlgoViz\AlgoViz.exe   (zip the dist\AlgoViz folder to share it)
