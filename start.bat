@echo off
set JAVA_HOME=C:\Program Files\Java\jdk1.8.0_231
set PATH=%JAVA_HOME%\bin;%PATH%
cd /d D:\code\AICOD
echo =====================================
echo   亲子活动记录系统 启动中...
echo   访问: http://localhost:8080
echo =====================================
java -jar target\parenting-tracker-1.0.0.jar
pause
