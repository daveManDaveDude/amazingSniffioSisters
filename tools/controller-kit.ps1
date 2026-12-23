# Package just the adapters, guides and examples. No APK, keys or local settings.
[CmdletBinding()]
param()
. "$PSScriptRoot\..\android\env.ps1"
$stage=Join-Path $root ('build\gamepad-'+[guid]::NewGuid().ToString('N'))
$out=Join-Path $stage 'kit'
$verified=Join-Path $stage 'verified'
$files='CONTROLLERS.md','GAMEPAD-KIT.md','android/src/Gamepad.java','android/src/PadState.java','site/dist/gamepad.js'
foreach($item in $files) {
    $dest=Join-Path $out $item
    New-Item -ItemType Directory -Path (Split-Path $dest -Parent) -Force | Out-Null
    Copy-Item -LiteralPath (Join-Path $root $item) -Destination $dest
}
$doc=Get-Content -LiteralPath "$out\GAMEPAD-KIT.md" -Raw -Encoding UTF8
function Write-KitExample([string]$Language,[string]$File) {
    $match=[regex]::Match($doc,'(?s)\x60{3}'+$Language+'\r?\n(.*?)\x60{3}')
    if(!$match.Success){throw "Missing $Language sample."}
    $content=$match.Groups[1].Value
    if($Language -eq 'html') {
        $content="<!doctype html><html lang='en'><meta charset='utf-8'><title>Gamepad input test</title><body>$content</body></html>"
    }
    [IO.File]::WriteAllText((Join-Path $out $File),$content,[Text.UTF8Encoding]::new($false))
}
Write-KitExample 'java' 'android/src/ControllerActivity.java'
Write-KitExample 'html' 'index.html'
$zip=Join-Path $stage 'Sniffio-Gamepad-Kit.zip'
Compress-Archive -LiteralPath "$out\android","$out\site","$out\CONTROLLERS.md","$out\GAMEPAD-KIT.md","$out\index.html" -DestinationPath $zip
Expand-Archive -LiteralPath $zip -DestinationPath $verified
foreach($item in $files) {
    if((Get-FileHash -LiteralPath (Join-Path $verified $item)).Hash -ne (Get-FileHash -LiteralPath (Join-Path $root $item)).Hash){throw "File mismatch for $item"}
}
$entries=Get-ChildItem -LiteralPath $verified -File -Recurse
if($entries.Count -ne 7){throw 'Unexpected archive contents.'}
$sources=Get-ChildItem -LiteralPath "$verified\android\src" -Filter '*.java' -File
& $javac -encoding UTF-8 --release 8 -classpath $platform -d "$stage\classes" $sources.FullName
Assert-ToolSuccess 'Compiling extracted Android example'
node --check "$verified\site\dist\gamepad.js"
Assert-ToolSuccess 'Checking extracted browser adapter'
$html=Get-Content -LiteralPath "$verified\index.html" -Encoding UTF8 -Raw
$script=[regex]::Match($html,'(?s)<script>(.*?)</script>').Groups[1].Value
if(!$script -or $html -notmatch 'src="\./site/dist/gamepad.js"'){throw 'Missing browser example.'}
$script | node --check
Assert-ToolSuccess 'Checking browser example'
Copy-Item -LiteralPath $zip -Destination $root
Write-Output "Verified $root\Sniffio-Gamepad-Kit.zip"
