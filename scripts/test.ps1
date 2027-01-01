$ErrorActionPreference='Stop'
& "$PSScriptRoot/build.ps1"
Set-Location (Split-Path -Parent $PSScriptRoot)
chcp 65001 | Out-Null
& java -cp build/classes todo.AcceptanceTest
if ($LASTEXITCODE -ne 0) { throw 'Acceptance test failed.' }
& java -cp build/classes todo.RepositoryContractTest
if ($LASTEXITCODE -ne 0) { throw 'Repository contract test failed.' }
