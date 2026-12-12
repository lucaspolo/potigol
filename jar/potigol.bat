@echo off
rem Executa programas Potigol. Uso: potigol arquivo.poti
rem
rem POTIGOL_JAVA_OPCOES acrescenta opcoes do Java. Um programa que calcula por muito
rem tempo pode terminar antes com -XX:TieredStopAtLevel=4, que demora mais para comecar.
setlocal

rem Na primeira execucao o Java guarda as classes ja carregadas, para as proximas
rem comecarem mais rapido. Ele nao refaz esse arquivo quando o potigol.jar muda de
rem versao, por isso o nome depende do tamanho do jar.
for %%A in ("%~dp0potigol.jar") do set classes=%~dp0potigol-%%~zA.jsa
if not exist "%classes%" del /q "%~dp0potigol-*.jsa" 2> nul

rem Sem -Xlog:disable, os avisos do Java sobre o arquivo se misturam a saida do programa
java -XX:+IgnoreUnrecognizedVMOptions ^
  -XX:+AutoCreateSharedArchive "-XX:SharedArchiveFile=%classes%" -Xlog:disable -Xlog:all=off ^
  -XX:TieredStopAtLevel=1 %POTIGOL_JAVA_OPCOES% -jar "%~dp0potigol.jar" %*
