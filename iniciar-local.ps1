param(
    [string]$Java = "java",
    [string]$Maven = "mvn"
)

$ErrorActionPreference = "Stop"
$directorio = $PSScriptRoot
$entorno = Join-Path $directorio ".env"

if (-not (Test-Path -LiteralPath $entorno)) {
    throw "Creá el archivo .env a partir de .env.example antes de iniciar."
}

Get-Content -LiteralPath $entorno | ForEach-Object {
    if ($_ -match '^(RUTAS_[A-Z_]+|PORT)=(.*)$') {
        [Environment]::SetEnvironmentVariable($Matches[1], $Matches[2], "Process")
    }
}

$jar = Join-Path $directorio "target/rutas-web-1.0.0.jar"
if (-not (Test-Path -LiteralPath $jar)) {
    & $Maven -B -ntp -f (Join-Path $directorio "pom.xml") package
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

& $Java -jar $jar
exit $LASTEXITCODE
