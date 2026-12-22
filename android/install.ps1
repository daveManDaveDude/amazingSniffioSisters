# Install only the signed Amazing Sniffio Sisters release on an explicitly named Android TV.
[CmdletBinding()]
param(
    [Parameter(Mandatory)][ipaddress]$Address,
    [Parameter(Mandatory)][ValidateSet('BRAVIA 4K AE2','BRAVIA 4K VH2')][string]$ExpectedModel,
    [switch]$CheckOnly
)
. "$PSScriptRoot\env.ps1"
if ($Address.AddressFamily -ne 'InterNetwork') { throw 'Use a TV IPv4 address.' }
$device = "$($Address.IPAddressToString):5555"
$digest = (Get-FileHash -LiteralPath $apk -Algorithm SHA256).Hash
if ($digest -ne (Get-Content -LiteralPath "$apk.sha256" -Raw).Split(' ')[0]) { throw 'APK checksum mismatch.' }
$certs = & $java -jar $signer verify --print-certs $apk
Assert-ToolSuccess 'Signature verification'
if (!($certs | Select-String '^Signer #1 certificate SHA-256 digest: 80d94a9d67703aba0116623c68b91f4390dfb3a75572c6b435ffcf4ac58ed8f5$')) { throw 'Unexpected release identity.' }
$manifest = ([xml](Get-Content -LiteralPath "$PSScriptRoot\AndroidManifest.xml" -Raw)).manifest
$info = & "$tools\aapt2.exe" dump badging $apk | Select-String '^package:'
Assert-ToolSuccess 'Reading APK'
if ("$info" -notmatch "^package: name='$([regex]::Escape($packageName))' versionCode='(\d+)' versionName='([^']+)'") {
    throw 'Wrong package.'
}
$code = [int]$Matches[1]
$name = $Matches[2]
if ($code -ne $manifest.versionCode -or $name -ne $manifest.versionName) { throw 'Rebuild before installing.' }

function Get-InstalledRelease {
    $list = & $adb -s $device shell pm list packages --show-versioncode -U $packageName
    Assert-ToolSuccess 'Package list'
    $row = @($list | Where-Object { $_ -match "^package:$([regex]::Escape($packageName))\s+" })
    if (!$row.Count) { return $null }
    if ($row.Count -ne 1 -or $row[0] -notmatch 'versionCode:(\d+)\s+uid:(\d+)') { throw 'Unexpected installed package metadata.' }
    return @{ Code=[int]$Matches[1]; Uid=$Matches[2] }
}
function Get-InstalledDigest {
    $path = & $adb -s $device shell pm path $packageName | Select-Object -First 1
    if ($path -notmatch '^package:(/data/app/[a-zA-Z0-9~/_.+=-]+/base\.apk)$') { throw 'Missing installed APK.' }
    $installed = & $adb -s $device shell sha256sum $Matches[1]
    Assert-ToolSuccess 'Installed file checksum'
    return $installed.Split(' ')[0]
}
function Test-TVPower {
    $state = & $adb -s $device shell dumpsys power | Select-String '^\s*mWakefulness=' | Select-Object -First 1
    if (!$state -or "$state" -notmatch 'mWakefulness=Awake\b') {
        Write-Host "$ExpectedModel is asleep or power is unknown. No install or wake command sent."
        return $false
    }
    return $true
}
$existing = & $adb devices | Select-String "^$([regex]::Escape($device))\s+device\s*$"
if (!$existing) {
    $reply = & $adb connect $device
    if ($LASTEXITCODE -ne 0 -or $reply -notmatch '^(already )?connected to ') { throw "Could not connect to $ExpectedModel. $reply" }
}
try {
    $model = & $adb -s $device shell getprop ro.product.model
    if ($LASTEXITCODE -ne 0 -or $model -cne $ExpectedModel) { throw 'TV model did not match or ADB access is unavailable.' }
    if (!(Test-TVPower)) { return }
    $sdk = & $adb -s $device shell getprop ro.build.version.sdk
    if (!$sdk -or [int]$sdk -lt 31) { throw 'Android TV 12 or newer is required.' }
    if ((& $adb -s $device shell pm has-feature android.software.leanback) -ne 'true') { throw 'Missing TV launcher support.' }
    Write-Host "Confirmed $model on API $sdk."
    $before = Get-InstalledRelease
    if ($CheckOnly) { Write-Host "Ready for installation. No changes made."; return }
    if (!(Test-TVPower)) { return }
    if (!$before) {
        Write-Host "Installing Amazing Sniffio Sisters $name"
        & $adb -s $device install $apk
        Assert-ToolSuccess 'Installation'
    } elseif ($before.Code -lt $code) {
        $playing = & $adb -s $device shell dumpsys activity activities | Select-String "(?:mResumedActivity|topResumedActivity).*?$([regex]::Escape($packageName))/.+GameActivity"
        Assert-ToolSuccess 'Checking for a game in progress'
        if ($playing) { throw 'Amazing Sniffio Sisters is open on this TV. Finish the run and exit the game before updating.' }
        Write-Host "Updating Amazing Sniffio Sisters to $name"
        & $adb -s $device install -r $apk
        Assert-ToolSuccess 'Update'
    } elseif ($before.Code -gt $code) {
        throw 'Refusing to downgrade.'
    }
    $after = Get-InstalledRelease
    if (!$after -or $after.Code -ne $code -or ($before -and $after.Uid -ne $before.Uid)) { throw 'Installed app or version mismatch.' }
    if ((Get-InstalledDigest) -ne $digest) { throw 'The installed APK does not match this build.' }
    $launcher = & $adb -s $device shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER -p $packageName
    if (!($launcher | Select-String "$([regex]::Escape($packageName))/.+GameActivity")) { throw 'APK verified but TV launcher entry not found.' }
    Write-Host "Verified Amazing Sniffio Sisters $name, TV launcher and SHA-256 $digest on $model. The game was not launched."
} finally {
    if (!$existing) { & $adb disconnect $device | Out-Null }
}
