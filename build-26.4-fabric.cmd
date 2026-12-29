@echo off
setlocal EnableExtensions
cd /d "%~dp0"

rem OBS Overlay - Minecraft 26.4 Fabric build helper
rem Default: build the Fabric jar. Extra command-line arguments are forwarded
rem to Gradle. To run a different task, set OBS_GRADLE_TASK first, e.g.:
rem   set OBS_GRADLE_TASK=:fabric:compileJava
rem The proxy is off by default; mirrors are configured in settings.gradle and
rem build.gradle. To use a proxy, set OBS_PROXY_HOST and OBS_PROXY_PORT.

if not defined JAVA_HOME set "JAVA_HOME=C:\Program Files\Java\jdk-25.0.5.0.2"
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo [ERROR] Java 25 was not found at "%JAVA_HOME%".
    echo         Set JAVA_HOME to a JDK 25 installation and run this script again.
    exit /b 1
)

if not defined OBS_PROXY_HOST set "OBS_PROXY_HOST=off"
if not defined OBS_PROXY_PORT set "OBS_PROXY_PORT=10808"

set "GRADLE_PROXY="
if /I not "%OBS_PROXY_HOST%"=="off" (
    set "HTTP_PROXY=http://%OBS_PROXY_HOST%:%OBS_PROXY_PORT%"
    set "HTTPS_PROXY=http://%OBS_PROXY_HOST%:%OBS_PROXY_PORT%"
    set "GRADLE_PROXY=-Dhttp.proxyHost=%OBS_PROXY_HOST% -Dhttp.proxyPort=%OBS_PROXY_PORT% -Dhttps.proxyHost=%OBS_PROXY_HOST% -Dhttps.proxyPort=%OBS_PROXY_PORT% -Dhttp.nonProxyHosts= -Dhttps.nonProxyHosts="
)

set "PATH=%JAVA_HOME%\bin;%PATH%"
set "GRADLE_USER_HOME=%CD%\.gradle\port-home"
if exist "%USERPROFILE%\.gradle\caches\modules-2" set "GRADLE_RO_DEP_CACHE=%USERPROFILE%\.gradle\caches"
set "GRADLE_OPTS=%GRADLE_PROXY% --enable-native-access=ALL-UNNAMED -Djava.net.preferIPv4Stack=true -Xmx2G"
set "LOG=%CD%\build-26.4-fabric.log"

set "TASK=:fabric:build"
if defined OBS_GRADLE_TASK set "TASK=%OBS_GRADLE_TASK%"

echo [obs-overlay] Java:  %JAVA_HOME%
if defined GRADLE_PROXY echo [obs-overlay] Proxy: %OBS_PROXY_HOST%:%OBS_PROXY_PORT%
echo [obs-overlay] Task:  %TASK%
echo [obs-overlay] Log:   %LOG%
echo [obs-overlay] Building... Gradle output is written to the log; it is printed when finished.
echo.

call "%CD%\gradlew.bat" "%TASK%" --no-daemon --console=plain --stacktrace --no-watch-fs %* > "%LOG%" 2>&1
set "EXIT_CODE=%ERRORLEVEL%"

type "%LOG%"
echo.
echo [obs-overlay] Finished with exit code %EXIT_CODE%.
exit /b %EXIT_CODE%
