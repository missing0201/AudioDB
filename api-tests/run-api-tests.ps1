# Runs every .http file in this folder with JetBrains' HTTP Client CLI inside Docker,
# so no local Java 25 or paid IntelliJ is needed.
#
# Usage (from anywhere):   powershell -ExecutionPolicy Bypass -File H:\Java\AudioDB\api-tests\run-api-tests.ps1
# Run only some files:     ... run-api-tests.ps1 00-auth.http 02-users.http
#
# Needs: Docker Desktop running, all services up, http-client.private.env.json filled in,
#        and a small sample.jpg in this folder (for the media tests).

param([string[]]$Files)

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

if (-not (Test-Path "http-client.private.env.json")) {
    Write-Error "Missing http-client.private.env.json - copy the .example file and fill it in."
}
if (-not (Test-Path "sample.jpg")) {
    Write-Warning "No sample.jpg here - the media upload tests (03-media.http) will fail."
}

if (-not $Files -or $Files.Count -eq 0) {
    $Files = @(
        "00-auth.http", "01-catalog.http", "02-users.http", "03-media.http",
        "04-market.http", "05-messaging.http", "99-cleanup.http"
    )
}

# --docker-mode rewrites "localhost" to host.docker.internal so the container can reach your services.
# All files run in ONE call, so tokens and ids saved by earlier files are visible to later ones.
docker run --rm -t -v "${PSScriptRoot}:/workdir" jetbrains/intellij-http-client `
    --docker-mode `
    --env gateway `
    --env-file http-client.env.json `
    --private-env-file http-client.private.env.json `
    --report=reports `
    @Files

Write-Host ""
Write-Host "Done. A JUnit-style report is in $PSScriptRoot\reports"
