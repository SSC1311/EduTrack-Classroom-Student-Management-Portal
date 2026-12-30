$ErrorActionPreference = "Stop"
$Backend = Join-Path $PSScriptRoot "MarvellousFullStackPortal"
Push-Location $Backend
try {
    docker compose -f ..\docker-compose.yml up -d --wait mongodb
    if ($LASTEXITCODE -ne 0) { throw "Docker Compose failed with exit code $LASTEXITCODE" }
    $env:MONGODB_URI = "mongodb://localhost:27018/edutrack_test"
    $env:EDUTRACK_INTEGRATION_TESTS = "true"
    .\mvnw.cmd -DskipTests=false test
    if ($LASTEXITCODE -ne 0) { throw "Maven tests failed with exit code $LASTEXITCODE" }
}
finally {
    Remove-Item Env:MONGODB_URI -ErrorAction SilentlyContinue
    Remove-Item Env:EDUTRACK_INTEGRATION_TESTS -ErrorAction SilentlyContinue
    Pop-Location
}
