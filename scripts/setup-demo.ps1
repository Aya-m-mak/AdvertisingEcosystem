# Configure the local, ignored Spring properties only. Generates new demo passwords.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

$modules = @('ad-platform','shop-service','news-site','video-site')
foreach ($module in $modules) {
    $relative = "$module/src/main/resources/application.properties"
    if (!(Test-Path -LiteralPath $relative -PathType Leaf)) {
        throw "Missing local configuration: $relative. Restore your original configuration first."
    }
    git check-ignore -q -- $relative
    if ($LASTEXITCODE -ne 0) { throw "Not safely ignored by Git: $relative" }
}
$answer = Read-Host 'Generate four NEW local demo passwords and preserve existing database configuration? (y/N)'
if ($answer -ne 'y') { Write-Host 'Cancelled; nothing changed.'; exit }
function New-DemoPassword {
    $bytes = New-Object byte[] 16
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    return ([BitConverter]::ToString($bytes)).Replace('-','').ToLowerInvariant()
}
$settings = [ordered]@{
    ECOSYSTEM_ADMIN_PASSWORD = (New-DemoPassword)
    ECOSYSTEM_SHOP_PASSWORD = (New-DemoPassword)
    ECOSYSTEM_NEWS_PASSWORD = (New-DemoPassword)
    ECOSYSTEM_VIDEO_PASSWORD = (New-DemoPassword)
}
function Set-LocalProperties([string]$module, [System.Collections.IDictionary]$values) {
    $path = Join-Path $root "$module/src/main/resources/application.properties"
    $content = [System.IO.File]::ReadAllText($path)
    foreach ($key in $values.Keys) {
        $pattern = '(?m)^[ \t]*' + [regex]::Escape($key) + '[ \t]*[:=].*\r?\n?'
        $content = [regex]::Replace($content,$pattern,'')
    }
    if (!$content.EndsWith("`n")) { $content += "`r`n" }
    foreach ($key in $values.Keys) { $content += "$key=$($values[$key])`r`n" }
    [System.IO.File]::WriteAllText($path,$content,([System.Text.UTF8Encoding]::new($false)))
}
$ad = [ordered]@{}
foreach($key in $settings.Keys){$ad[$key]=$settings[$key]}
$ad['server.servlet.session.cookie.name']='AD_PLATFORM_SESSION'
$ad['spring.sql.init.mode']='always'
$ad['spring.sql.init.encoding']='UTF-8'
Set-LocalProperties 'ad-platform' $ad
Set-LocalProperties 'shop-service' ([ordered]@{
    ECOSYSTEM_SHOP_PASSWORD=$settings.ECOSYSTEM_SHOP_PASSWORD
    'server.servlet.session.cookie.name'='SHOP_SESSION'
    'ad.platform.base-url'='http://localhost:8082'
})
Set-LocalProperties 'news-site' ([ordered]@{ECOSYSTEM_NEWS_PASSWORD=$settings.ECOSYSTEM_NEWS_PASSWORD})
Set-LocalProperties 'video-site' ([ordered]@{ECOSYSTEM_VIDEO_PASSWORD=$settings.ECOSYSTEM_VIDEO_PASSWORD})
Write-Host 'Configured four ignored application.properties files. No database passwords changed.'
Write-Host 'View your demo passwords only in the LOCAL ad-platform application.properties.'
Write-Host 'Accounts: admin-demo, shop-demo, news-demo, video-demo.'
Write-Host 'Do NOT share or commit the local properties. Restart AdApplication first, then Shop, News and Video.'
