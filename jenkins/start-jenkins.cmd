@echo off
rem Starts Jenkins on http://localhost:9090 for your branch and main. Press Ctrl+C to stop it.
rem The first start downloads Jenkins, its plugins and Allure to .jenkins-group42 in your user folder.
setlocal
cd /d "%~dp0.."

if not exist config.local.properties (
  echo config.local.properties is missing. Do setup step 5 in the README first.
  exit /b 1
)
for /f %%b in ('git branch --show-current') do set "MEMBER_BRANCH=%%b"

set "JENKINS_HOME=%USERPROFILE%\.jenkins-group42"
set "TOOLS=%JENKINS_HOME%\downloads"
set "ALLURE_TOOL_HOME=%TOOLS%\allure-2.46.2"
set "CASC_JENKINS_CONFIG=%CD%\jenkins\jenkins.yaml"
set "SECRETS_FILE=%CD%\config.local.properties"
if not exist "%TOOLS%" mkdir "%TOOLS%"

call :download jenkins-2.580.3.war 39f69dbd41d78b050183684f81e2eb581bf032ed1c529e5d8fa8884b5fd062e2 https://get.jenkins.io/war-stable/2.580.3/jenkins.war || exit /b 1
call :download plugin-manager-2.17.0.jar 791f4b82363b6ee5686c180cb203237b4452d25154102caa3c960d662714f497 https://github.com/jenkinsci/plugin-installation-manager-tool/releases/download/2.17.0/jenkins-plugin-manager-2.17.0.jar || exit /b 1
call :download allure-2.46.2.zip 43da085ce226c239c886d2818e4eec7be2a9a09ac0f3f42a6b092cdb27be696e https://repo.maven.apache.org/maven2/io/qameta/allure/allure-commandline/2.46.2/allure-commandline-2.46.2.zip || exit /b 1

if not exist "%ALLURE_TOOL_HOME%" (
  %SystemRoot%\System32\tar.exe -xf "%TOOLS%\allure-2.46.2.zip" -C "%TOOLS%" || exit /b 1
)

rem the plugins are installed again only when plugins.txt has changed
fc /b jenkins\plugins.txt "%TOOLS%\plugins.txt" >nul 2>&1
if errorlevel 1 (
  echo Installing the plugins. This takes a few minutes.
  java -jar "%TOOLS%\plugin-manager-2.17.0.jar" --war "%TOOLS%\jenkins-2.580.3.war" --plugin-download-directory "%JENKINS_HOME%\plugins" --plugin-file jenkins\plugins.txt || exit /b 1
  copy /y jenkins\plugins.txt "%TOOLS%\plugins.txt" >nul
)

echo.
echo Jenkins: http://localhost:9090
echo Log in as admin with the admin password from config.local.properties.
echo.
java -Djenkins.install.runSetupWizard=false -jar "%TOOLS%\jenkins-2.580.3.war" --enable-future-java --httpPort=9090 --httpListenAddress=127.0.0.1
exit /b

rem :download <file name> <SHA-256> <address>
:download
if exist "%TOOLS%\%1" exit /b 0
echo Downloading %1
curl --fail --location --progress-bar --output "%TOOLS%\%1.part" %3 || exit /b 1
certutil -hashfile "%TOOLS%\%1.part" SHA256 | findstr /i %2 >nul || (
  echo The download of %1 is damaged. Start again.
  exit /b 1
)
move /y "%TOOLS%\%1.part" "%TOOLS%\%1" >nul
exit /b
