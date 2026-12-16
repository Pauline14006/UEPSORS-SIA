@echo off
echo Resetting the UEP SORS demo database...
echo This deletes the local database file. The app reloads the clean sample data on its next start.
call stop.bat
timeout /t 2 /nobreak >nul
if exist backend\data\sorsdb.mv.db del /q backend\data\sorsdb.mv.db
if exist backend\data\sorsdb.trace.db del /q backend\data\sorsdb.trace.db
echo Database deleted. Starting the app again...
call run.bat
