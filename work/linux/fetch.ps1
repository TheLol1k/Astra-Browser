$ErrorActionPreference='Stop'
function Fetch-Verified($url,$file,$hash){
 if(!(Test-Path $file)){curl.exe -fsSL --retry 3 $url -o $file}
 if($LASTEXITCODE -or ($hash -and (Get-FileHash $file).Hash -ne $hash)){throw $file}
 "$file OK"
}
Fetch-Verified https://github.com/AppImage/type2-runtime/releases/download/continuous/runtime-x86_64 runtime $null
$base="https://archive.mozilla.org/pub/firefox/releases/162.0.2"
$rel="linux-x86_64/ru/firefox-162.0.2.tar.xz"
$hash=((curl.exe -fsSL "$base/SHA256SUMS"|Select-String "  $rel$").Line -split ' ')[0]
if(!$hash){throw 'sha'}
Fetch-Verified "$base/$rel" firefox.tar.xz $hash
foreach($n in 'PySide6_WebEngine','PySide6_Essentials','shiboken6','PySide6_Pdf','PySide6_Addons'){
 $v=if($n -match 'Pdf|WebEngine'){'6.12.1.140'}else{'6.12.1'}
 $w=(Invoke-RestMethod "https://pypi.org/pypi/$n/$v/json").urls|Where-Object filename -Match 'abi3-manylinux.*x86_64'
 Fetch-Verified $w.url "$n.zip" $w.digests.sha256
}
