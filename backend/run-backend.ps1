
$ErrorActionPreference = "Stop"

# Find the main Campus Cart project folder
$projectRoot = Split-Path -Parent $PSScriptRoot
$envFile = Join-Path $projectRoot ".env"

if (!(Test-Path $envFile)) {
    throw "Root .env file not found!"
}

# Load environment variables from root .env
Get-Content $envFile | ForEach-Object {
    $line = $_.Trim()

    if ($line -and -not $line.StartsWith("#") -and $line.Contains("=")) {
        $parts = $line.Split("=", 2)
        $name = $parts[0].Trim()
        $value = $parts[1].Trim()

        [Environment]::SetEnvironmentVariable(
            $name, $value, "Process"
        )
    }
}

Write-Host "Environment variables loaded successfully!"
Write-Host "Starting Campus Cart Spring Boot backend..."

& (Join-Path $PSScriptRoot "mvnw.cmd") spring-boot:run

exit $LASTEXITCODE
