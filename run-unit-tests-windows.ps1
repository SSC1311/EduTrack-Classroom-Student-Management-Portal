$ErrorActionPreference = "Stop"
$Backend = Join-Path $PSScriptRoot "MarvellousFullStackPortal"
Push-Location $Backend
try {
    .\mvnw.cmd test
    if ($LASTEXITCODE -ne 0) { throw "Maven unit tests failed with exit code $LASTEXITCODE" }
}
finally {
    Pop-Location
}
