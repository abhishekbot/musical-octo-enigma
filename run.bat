@echo off
title Helios Expense Tracker
cd /d "%~dp0"

if exist "target\expense-tracker-1.0.0.jar" (
    echo Starting Helios Expense Tracker...
    start javaw -jar "target\expense-tracker-1.0.0.jar"
) else (
    echo Fat JAR not found. Launching via Maven...
    call mvn exec:java
)
