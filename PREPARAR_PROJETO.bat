@echo off
cd /d "%~dp0"
if exist "gradlew.bat" if exist "gradlew" if exist "gradle\wrapper\gradle-wrapper.jar" (
  echo Wrapper ja disponivel.
  pause
  exit /b 0
)
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\setup-gradle.ps1"
if errorlevel 1 (
  echo Nao foi possivel obter o wrapper oficial. Confira sua conexao ou copie os arquivos da v1.0.
  pause
  exit /b 1
)
echo Agora abra a pasta NovaMeridiana no Android Studio.
pause
