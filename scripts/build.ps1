$ErrorActionPreference='Stop'
Set-Location (Split-Path -Parent $PSScriptRoot)
if (-not (Get-Command javac -ErrorAction SilentlyContinue)) { throw 'Install JDK 21 and add its bin directory to PATH.' }
New-Item -ItemType Directory -Force 'build/classes' | Out-Null
$Sources = @(Get-ChildItem src -Recurse -Filter '*.java' | ForEach-Object { $_.FullName })
& javac -encoding UTF-8 -d build/classes $Sources
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed.' }
