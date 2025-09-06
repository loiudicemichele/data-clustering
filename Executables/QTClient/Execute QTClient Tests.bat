@echo off

java -jar ../../QTClient/lib/junit-platform-console-standalone-1.9.3.jar --class-path ../../QTClient/bin --scan-class-path --details tree --disable-ansi-colors

pause