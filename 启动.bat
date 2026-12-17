start "" cmd /k "cd /d "%~dp0frontend" && npm.cmd run dev" & start "" cmd /k "cd /d "%~dp0" && mvn.cmd spring-boot:run"
