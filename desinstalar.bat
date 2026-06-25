@echo off
echo ==========================================================
echo  DESINSTALACAO - MONITORAMENTO DE PASTA PROMOB
echo ==========================================================
echo.

:: Remove o atalho da pasta de Inicializacao
set "ATALHO=%APPDATA%\Microsoft\Windows\Start Menu\Programs\Startup\MonitorPromob.lnk"

if exist "%ATALHO%" (
    del "%ATALHO%"
    echo [OK] Atalho removido da pasta de Inicializacao.
) else (
    echo [INFO] Atalho nao encontrado na pasta de Inicializacao.
)

:: Encerra o processo javaw que estiver rodando o monitoramento
echo.
echo Encerrando processos de monitoramento ativos...
taskkill /F /IM javaw.exe >nul 2>&1

echo [OK] Processos encerrados (se estavam ativos).

echo.
echo ==========================================================
echo  DESINSTALACAO CONCLUIDA!
echo ==========================================================
echo  O monitoramento nao iniciara mais com o Windows.
echo  Os arquivos do projeto NAO foram deletados.
echo ==========================================================
echo.
pause
