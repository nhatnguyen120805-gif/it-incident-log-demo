@echo off
cd /d "%~dp0"
echo Starting IT Incident Log Demo on http://localhost:8080 ...
echo Press Ctrl+C to stop.
java -jar "target\it-incident-log-demo-1.0.0.jar"
pause
