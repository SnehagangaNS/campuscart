<# : batch portion
@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------
@echo off
@setlocal

set MAVEN_PROJECTBASEDIR=%MAVEN_BASEDIR%
IF NOT "%MAVEN_PROJECTBASEDIR%"=="" goto basedir_done
set MAVEN_PROJECTBASEDIR=%CD%
:basedir_done

IF NOT "%MAVEN_USER_HOME%"=="" goto user_home_done
set MAVEN_USER_HOME=%USERPROFILE%\.m2
:user_home_done

set MAVEN_WRAPPER_PROPERTIES=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.properties
set WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar
set WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

IF "%JAVACMD%"=="" set JAVACMD=java
IF NOT "%JAVA_HOME%"=="" set JAVACMD=%JAVA_HOME%\bin\java.exe

IF EXIST "%WRAPPER_JAR%" goto run_wrapper

echo Downloading Maven Wrapper...
powershell -NoProfile -Command "& { $props = Get-Content '%MAVEN_WRAPPER_PROPERTIES%' | Where-Object { $_ -match '^wrapperUrl=' }; $url = ($props -split '=',2)[1].Trim(); New-Item -ItemType Directory -Force -Path '%MAVEN_PROJECTBASEDIR%\.mvn\wrapper' | Out-Null; [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri $url -OutFile '%WRAPPER_JAR%' }"
IF ERRORLEVEL 1 (
    echo Failed to download maven-wrapper.jar
    exit /b 1
)

:run_wrapper
"%JAVACMD%" %MAVEN_OPTS% -Dmaven.multiModuleProjectDirectory="%MAVEN_PROJECTBASEDIR%" -classpath "%WRAPPER_JAR%" %WRAPPER_LAUNCHER% %*
exit /b %ERRORLEVEL%
