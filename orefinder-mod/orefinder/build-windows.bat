@echo off
cd /d "%~dp0"
call gradlew.bat build
if errorlevel 1 (
  echo.
  echo BUILD FAILED. Copy the red error text above and send it back to Claude.
) else (
  echo.
  echo DONE. Your mod is build\libs\orefinder-1.0.0.jar
)
pause
