
$projectRoot = Split-Path -Parent $PSScriptRoot
$envFile = Join-Path $projectRoot ".env"

if (-not (Test-Path $envFile)) {
    throw "The .env file was not found: $envFile"
}

Get-Content $envFile | ForEach-Object {
    $line = $_.Trim()

    if ($line -and -not $line.StartsWith("#")) {
        $separator = $line.IndexOf("=")

        if ($separator -gt 0) {
            $key = $line.Substring(0, $separator).Trim()
            $value = $line.Substring($separator + 1).Trim()

            [Environment]::SetEnvironmentVariable($key, $value, "Process")
        }
    }
}

$required = @(
    "DATABASE_URL",
    "DATABASE_USERNAME",
    "DATABASE_PASSWORD",
    "JWT_SECRET"
)

foreach ($key in $required) {
    if (-not [Environment]::GetEnvironmentVariable($key, "Process")) {
        throw "Missing required environment variable: $key"
    }
}

if (-not $env:DATABASE_URL.StartsWith("jdbc:postgresql://")) {
    throw "DATABASE_URL must start with jdbc:postgresql://"
}

$env:SPRING_PROFILES_ACTIVE = "render"

Write-Host "Render environment loaded successfully."
Write-Host "Active profile: render"
Write-Host "Database configuration: available"
