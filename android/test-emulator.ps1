# The smoke test runs only on the project's disposable, headless TV emulator.
[CmdletBinding()]
param([switch]$VirtualPad)
. "$PSScriptRoot\env.ps1"
$build = Join-Path $root 'build'
$env:ANDROID_AVD_HOME = Join-Path $build 'avd'
$avd='SniffioSistersTV12'
$serial='emulator-5588'
New-Item -ItemType Directory -Path $env:ANDROID_AVD_HOME -Force | Out-Null
if (!(Test-Path -LiteralPath "$env:ANDROID_AVD_HOME\$avd.ini")) {
    'no' | & "$env:ANDROID_HOME\cmdline-tools\latest\bin\avdmanager.bat" create avd -n $avd -k 'system-images;android-31;android-tv;x86' -d tv_1080p
    Assert-ToolSuccess 'TV AVD creation'
}
& $adb start-server
Assert-ToolSuccess 'ADB start'
if (& $adb devices | Select-String "^$serial\s") { throw "Port 5588 is already occupied." }
function Get-TVScreen([string]$Name) {
    Start-Sleep -Milliseconds 450
    & $adb -s $serial shell screencap -p /data/local/tmp/sisters.png
    Assert-ToolSuccess 'TV screenshot'
    & $adb -s $serial pull /data/local/tmp/sisters.png "$build\tv-$Name.png"
    Assert-ToolSuccess 'TV screenshot copy'
}
function Send-TVKey([int]$Key) {
    & $adb -s $serial shell input keyevent $Key
    Assert-ToolSuccess 'D-pad event'
    Start-Sleep -Milliseconds 240
}
function Send-PadKeys([int[]]$Keys) {
    foreach ($key in $Keys) {
        & $adb -s $serial shell input gamepad keyevent $key
        Assert-ToolSuccess 'Emulated gamepad event'
        Start-Sleep -Milliseconds 185
    }
}
function Start-TVGame {
    & $adb -s $serial shell am start -W -n "$packageName/.GameActivity"
    Assert-ToolSuccess 'Start game'
    Start-Sleep -Seconds 2
    if (!(& $adb -s $serial shell dumpsys activity activities | Select-String "mResumedActivity.*$packageName/.GameActivity")) {
        & $adb -s $serial logcat -d -s AndroidRuntime:E | Select-Object -Last 20
        throw 'The game did not start.'
    }
}
function Test-TVGame {
    $gamePid = & $adb -s $serial shell pidof -s $packageName
    if (!$gamePid) { throw 'The game stopped.' }
    $issues = & $adb -s $serial logcat -d "--pid=$gamePid" -s AndroidRuntime:E SoundPool:E Sisters:E
    if ($issues) { throw ($issues | Out-String) }
    $audio = & $adb -s $serial logcat -d "--pid=$gamePid" -s Sisters:I
    if (!($audio | Select-String '13 effects ready') -or !($audio | Select-String 'Music ready 0')) { throw "Audio check failed. $audio" }
}
$flags="-avd $avd -port 5588 -no-window -no-audio -no-snapshot -no-boot-anim -gpu swiftshader_indirect -no-metrics"
$emu=Start-Process -FilePath "$env:ANDROID_HOME\emulator\emulator.exe" -ArgumentList $flags -WindowStyle Hidden -PassThru -RedirectStandardOutput "$build\emulator.log" -RedirectStandardError "$build\emulator-errors.log"
$owned=$false
try {
    $ready=$false
    for($i=0;$i -lt 100;$i++){
        Start-Sleep -Seconds 2
        if($emu.HasExited){throw 'Emulator stopped. Check build/emulator.log.'}
        if(!(& $adb devices | Select-String "^$serial\s+device\s*$")){continue}
        if(!$owned){
            if((& $adb -s $serial emu avd name | Select-Object -First 1).Trim() -cne $avd){throw 'Unexpected emulator.'}
            $owned=$true
        }
        if((& $adb -s $serial shell getprop sys.boot_completed) -eq '1'){$ready=$true;break}
    }
    if(!$ready -or (& $adb -s $serial shell getprop ro.build.version.sdk) -ne '31'){throw 'API 31 emulator failed to boot.'}
    if((& $adb -s $serial shell pm has-feature android.software.leanback) -ne 'true'){throw 'Expected TV image.'}
    & $adb -s $serial install -r $apk
    Assert-ToolSuccess 'APK installation'
    $path=& $adb -s $serial shell pm path $packageName
    if($path -notmatch '^package:(/data/app/[a-zA-Z0-9~/_.+=-]+/base\.apk)$'){throw 'Invalid installation.'}
    $hash=& $adb -s $serial shell sha256sum $Matches[1]
    if($hash.Split(' ')[0] -ne (Get-FileHash -LiteralPath $apk).Hash){throw 'Emulator hash differs.'}
    $launcher=& $adb -s $serial shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER -p $packageName
    if(!($launcher | Select-String "$packageName/.+GameActivity")){throw 'Launcher missing.'}
    Start-TVGame
    # Explicitly choose Modern to keep repeated runs independent of a previous style.
    Send-TVKey 19
    Send-TVKey 23
    Send-TVKey 20
    Get-TVScreen 'title'
    Send-TVKey 20
    Send-TVKey 23
    Get-TVScreen 'map'
    Send-TVKey 4
    Send-TVKey 23
    Start-Sleep -Seconds 3
    Get-TVScreen 'modern'
    & $adb -s $serial shell input keyevent --longpress 22
    & $adb -s $serial shell input keyevent 23
    & $adb -s $serial shell input keyevent --longpress 22
    Get-TVScreen 'move'
    Send-TVKey 20
    Get-TVScreen 'switch'
    Send-TVKey 4
    Get-TVScreen 'pause'
    Send-TVKey 19
    Send-TVKey 22
    Send-TVKey 23
    Send-TVKey 20
    Send-TVKey 23
    Get-TVScreen 'retro'
    Test-TVGame
    Send-TVKey 4
    Send-TVKey 4
    & $adb -s $serial shell am force-stop $packageName
    Start-TVGame
    Get-TVScreen 'cold'
    Send-TVKey 23
    Start-Sleep -Seconds 3
    Get-TVScreen 'restored'
    Test-TVGame
    # Options pauses and resumes. Circle twice returns to the title.
    Send-PadKeys @(108)
    Get-TVScreen 'pad-pause'
    Send-PadKeys @(108)
    Get-TVScreen 'pad-resume'
    Send-PadKeys @(97,97,20,22,96,22,96,99)
    Get-TVScreen 'pad-retro'
    # Triangle must have no side effect while testing. Toggle on the title.
    Send-PadKeys @(100,97,97,100,20,22,96,22,96,96)
    Get-TVScreen 'pad-modern'
    Send-PadKeys @(97,97,96)
    Get-TVScreen 'pad-play'
    Send-PadKeys @(99)
    Get-TVScreen 'pad-switch'
    Send-PadKeys @(100)
    Get-TVScreen 'pad-style'
    Test-TVGame
    & $adb -s $serial shell dumpsys gfxinfo $packageName | Select-String 'Total frames|Janky frames|percentile'
    node "$root\tests\emulator.cjs"
    Assert-ToolSuccess 'TV visual checks'
    if ($VirtualPad) {
        node "$root\tests\virtual-pad.cjs"
        Assert-ToolSuccess 'Virtual controller and disconnect checks'
    }
} finally {
    if($owned){ & $adb -s $serial emu kill }
}
