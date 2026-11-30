$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
try {
    $base = 'https://raw.githubusercontent.com/gradle/gradle/v8.9.0'
    $files = @('gradlew', 'gradlew.bat', 'gradle/wrapper/gradle-wrapper.jar')
    foreach ($file in $files) {
        Invoke-WebRequest -UseBasicParsing -Uri "$base/$file" -OutFile (Join-Path $root $file)
    }
    Write-Host 'Wrapper oficial 8.9 obtido. Abra a pasta NovaMeridiana no Android Studio.'
} finally { Pop-Location }
