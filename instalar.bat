@echo off
chcp 65001 >nul 2>&1
echo ==========================================================
echo  INSTALACAO - MONITORAMENTO DE PASTA PROMOB
echo ==========================================================
echo.

:: Verifica se o Java esta instalado
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERRO] Java nao encontrado no sistema!
    echo        Instale o Java JDK e tente novamente.
    pause
    exit /b 1
)
echo [OK] Java detectado.

:: Define o diretorio do projeto (onde este .bat esta)
set "PROJETO_DIR=%~dp0"

:: Compila o arquivo Java
echo.
echo Compilando o arquivo main.java...
javac "%PROJETO_DIR%main.java"
if %errorlevel% neq 0 (
    echo [ERRO] Falha ao compilar o main.java!
    pause
    exit /b 1
)
echo [OK] Compilacao concluida (main.class gerado).

:: Cria a pasta de destino se nao existir
if not exist "C:\Users\Ralf\Desktop\destino" (
    mkdir "C:\Users\Ralf\Desktop\destino"
    echo [OK] Pasta de destino criada: C:\Users\Ralf\Desktop\destino
)

:: Cria um atalho na pasta de Inicializacao do Windows
echo.
echo Configurando inicializacao automatica com o Windows...

set "STARTUP_FOLDER=%APPDATA%\Microsoft\Windows\Start Menu\Programs\Startup"
set "VBS_PATH=%PROJETO_DIR%iniciar_silencioso.vbs"
set "ATALHO=%STARTUP_FOLDER%\MonitorPromob.lnk"

:: Usa PowerShell para criar o atalho (.lnk)
powershell -Command "$ws = New-Object -ComObject WScript.Shell; $s = $ws.CreateShortcut('%ATALHO%'); $s.TargetPath = 'wscript.exe'; $s.Arguments = '\"%VBS_PATH%\"'; $s.WorkingDirectory = '%PROJETO_DIR%'; $s.Description = 'Monitoramento de Pasta Promob'; $s.Save()"

if exist "%ATALHO%" (
    echo [OK] Atalho criado na pasta de Inicializacao do Windows.
) else (
    echo [ERRO] Falha ao criar o atalho na pasta de Inicializacao.
    pause
    exit /b 1
)

echo.
echo ==========================================================
echo  INSTALACAO CONCLUIDA COM SUCESSO!
echo ==========================================================
echo.
echo  O que foi feito:
echo   1. main.java compilado para main.class
echo   2. Atalho criado em: %STARTUP_FOLDER%
echo   3. O programa ira iniciar automaticamente com o Windows
echo      e rodar em segundo plano (sem janela visivel).
echo.
echo  Para DESINSTALAR, execute o arquivo "desinstalar.bat".
echo ==========================================================
echo.

:: Pergunta se quer iniciar agora
set /p iniciar="Deseja iniciar o monitoramento agora? (S/N): "
if /i "%iniciar%"=="S" (
    echo.
    echo Iniciando monitoramento em segundo plano...
    wscript.exe "%VBS_PATH%"
    echo [OK] Monitoramento iniciado!
)

echo.
pause
