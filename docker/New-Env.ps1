param([string]$PublicHost = "localhost")
$ErrorActionPreference = "Stop"
if ($PublicHost -notmatch '^[A-Za-z0-9.-]+$') { throw "Use a hostname or IPv4 address, without scheme or port." }
$path = Join-Path (Split-Path -Parent $PSScriptRoot) ".env"
if (Test-Path $path) { throw ".env already exists; keeping it unchanged." }
$lines = @("PUBLIC_HOST=$PublicHost", "BIND_ADDRESS=127.0.0.1", "TEST_STUDENT_ID=demo-student")
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try {
    foreach ($key in @("POSTGRES_PASSWORD","SHOP_DB_PASSWORD","AD_DB_PASSWORD","NEWS_DB_PASSWORD","VIDEO_DB_PASSWORD","STUDENT_DB_PASSWORD","DEMO_ADMIN_PASSWORD","DEMO_SHOP_PASSWORD","DEMO_NEWS_PASSWORD","DEMO_VIDEO_PASSWORD","TEST_STUDENT_PASSWORD")) {
        $bytes = New-Object byte[] 18
        $rng.GetBytes($bytes)
        $value = -join ($bytes | ForEach-Object { $_.ToString("x2") })
        $lines += "$key=$value"
    }
    [System.IO.File]::WriteAllLines($path, [string[]]$lines, (New-Object System.Text.UTF8Encoding($false)))
} finally { $rng.Dispose() }
Write-Host "Created .env (private; never commit or share)."
