@echo off
chcp 65001 >nul
title TechMarket - Backend (Spring Boot)
cd /d "%~dp0"

echo.
echo  ===========================================================
echo   TechMarket - Backend
echo   DSY1104 Desarrollo Fullstack II - Duoc UC
echo  ===========================================================
echo.
echo  Esta ventana debe quedar ABIERTA mientras se usa el sistema.
echo  Para detener el servidor: Ctrl + C, o cierre la ventana.
echo.

echo  [1/3] Comprobando Java...
where java >nul 2>nul
if errorlevel 1 (
    echo.
    echo  ^>^> NO se encontro Java.
    echo.
    echo     Instale Java 21 desde https://adoptium.net
    echo     y marque "Add to PATH" durante la instalacion.
    echo     Despues cierre esta ventana y vuelva a ejecutar el archivo.
    echo.
    pause
    exit /b 1
)
java -version 2>&1 | findstr /i "version"

echo.
echo  [2/3] Comprobando Maven...
set "MVN="
if exist "mvnw.cmd" set "MVN=mvnw.cmd"
if not defined MVN where mvn >nul 2>nul && set "MVN=mvn"
if not defined MVN (
    echo.
    echo  ^>^> NO se encontro Maven.
    echo.
    echo     Este proyecto incluye mvnw.cmd, que descarga Maven solo.
    echo     Si no esta en esta carpeta, instale Maven:
    echo         winget install Apache.Maven
    echo.
    echo     Luego CIERRE todas las terminales y vuelva a ejecutar
    echo     este archivo, porque las ya abiertas conservan el PATH
    echo     antiguo y seguirian sin reconocer el comando.
    echo.
    pause
    exit /b 1
)
if "%MVN%"=="mvnw.cmd" (
    echo       Usando el Maven incluido en el proyecto.
) else (
    echo       Maven encontrado en el sistema.
)

echo.
echo  [3/3] Comprobando que MySQL responda en el puerto 3306...
powershell -NoProfile -Command "exit (Test-NetConnection -ComputerName localhost -Port 3306 -InformationLevel Quiet) -eq $false" >nul 2>nul
if errorlevel 1 (
    echo.
    echo  ^>^> MySQL no responde en localhost:3306
    echo.
    echo     Abra Laragon y pulse "Start All". Espere a que MySQL
    echo     quede en verde y vuelva a ejecutar este archivo.
    echo.
    echo     NO hace falta crear la base de datos a mano: la crea
    echo     esta aplicacion al arrancar.
    echo.
    pause
    exit /b 1
)
echo       MySQL responde.

echo.
echo  -----------------------------------------------------------
echo   Arrancando. La primera vez demora varios minutos porque
echo   Maven descarga las librerias del proyecto.
echo.
echo   Cuando aparezca "Tomcat started on port 8082" estara listo:
echo       API .......... http://localhost:8082
echo       Swagger ...... http://localhost:8082/swagger-ui.html
echo  -----------------------------------------------------------
echo.

call %MVN% spring-boot:run

echo.
echo  El servidor se detuvo.
echo.
echo  Si fue por un error, las lineas de arriba lo explican. Los
echo  casos mas comunes estan al final del archivo README.md.
echo.
pause