@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"
if exist out rmdir /s /q out
if exist sources.txt del sources.txt

rem Write every .java path in quotes with forward slashes, because javac
rem @argfiles split on spaces and treat backslashes inside quotes as escapes.
for /r src %%f in (*.java) do (
  set "p=%%f"
  set "p=!p:\=/!"
  echo "!p!">>sources.txt
)

javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
  echo Compilation failed.
  pause
  exit /b 1
)
java -cp out com.algoviz.App
