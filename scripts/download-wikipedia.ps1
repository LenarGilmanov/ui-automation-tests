$ErrorActionPreference = 'Stop'
$url = 'https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50563-r-2025-12-11.apk'
$expectedSha256 = 'd24ffda45c00c26907e78be5dbab7d7511b3159a58c0038311b2e6545faa866e'
$destination = Join-Path $PSScriptRoot '../src/test/resources/apps/wikipedia.apk'
$destination = [System.IO.Path]::GetFullPath($destination)
$directory = Split-Path -Parent $destination
New-Item -ItemType Directory -Force -Path $directory | Out-Null

if (Test-Path $destination) {
    if ((Get-FileHash -Algorithm SHA256 $destination).Hash.ToLowerInvariant() -eq $expectedSha256) {
        Write-Host "APK already verified: $destination"
        exit 0
    }
    throw "A different APK already exists at $destination. Move it before downloading the pinned version."
}

$temporary = "$destination.part"
try {
    Invoke-WebRequest -Uri $url -OutFile $temporary -UseBasicParsing
    $actualSha256 = (Get-FileHash -Algorithm SHA256 $temporary).Hash.ToLowerInvariant()
    if ($actualSha256 -ne $expectedSha256) {
        throw 'Downloaded APK SHA-256 does not match the pinned release.'
    }
    Move-Item -LiteralPath $temporary -Destination $destination
    Write-Host "Verified Wikipedia APK: $destination"
} finally {
    if (Test-Path $temporary) { Remove-Item -LiteralPath $temporary -Force }
}
