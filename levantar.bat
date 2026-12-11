@echo off
REM Levanta D Mascota: clientes-mascotas-service, citas-service y el frontend.
REM Requiere: JDK 21, Maven (mvn) en el PATH y MySQL en localhost:3306 con root/root.
REM Colocar este archivo en la raiz del repo (junto a las carpetas de los servicios).

cd /d "%~dp0"

where mvn >nul 2>nul
if errorlevel 1 (
  echo No se encontro Maven. Instala Maven y agregalo al PATH.
  pause
  exit /b 1
)

echo Iniciando clientes-mascotas-service (puerto 8081)...
start "clientes-mascotas-service" cmd /k "cd /d %~dp0clientes-mascotas-service && mvn spring-boot:run"

echo Esperando a que arranque clientes-mascotas-service...
:esperar
timeout /t 5 /nobreak >nul
powershell -NoProfile -Command "try { (Invoke-WebRequest -UseBasicParsing http://localhost:8081/actuator/health -TimeoutSec 3) | Out-Null; exit 0 } catch { exit 1 }"
if errorlevel 1 goto esperar

echo Iniciando citas-service (puerto 8082)...
start "citas-service" cmd /k "cd /d %~dp0citas-service && mvn spring-boot:run"

echo Abriendo el frontend...
start "" "%~dp0frontend\index.html"

echo Listo. Usuario: admin / Clave: 1234
echo Para detener los servicios, cierra sus ventanas.
pause
