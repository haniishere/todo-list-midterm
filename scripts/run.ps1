$ErrorActionPreference='Stop'
& "$PSScriptRoot/build.ps1"
Set-Location (Split-Path -Parent $PSScriptRoot)
chcp 65001 | Out-Null
& java -cp build/classes todo.Main
