@echo off
REM Скрипт для сборки Jenkins плагина с локальными настройками Maven
cd /d %~dp0
call mvn clean package -s settings.xml
pause


