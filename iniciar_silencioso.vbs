' ============================================================
' SCRIPT: iniciar_silencioso.vbs
' Executa o monitoramento Java em segundo plano (sem janela).
' ============================================================

Dim WshShell
Set WshShell = CreateObject("WScript.Shell")

' Pega o diretório onde este script está localizado
Dim scriptDir
scriptDir = CreateObject("Scripting.FileSystemObject").GetParentFolderName(WScript.ScriptFullName)

' Monta o comando para executar o Java com o arquivo compilado
' O "0" no Run significa: janela oculta (hidden window)
' O "False" significa: não esperar o comando terminar (rodar em segundo plano)
WshShell.Run "javaw -cp """ & scriptDir & """ main", 0, False

Set WshShell = Nothing
