@echo off

java -jar ../../QTServer/lib/junit-platform-console-standalone-1.9.3.jar --class-path ../../QTServer/bin --scan-class-path --details tree --disable-ansi-colors

pause