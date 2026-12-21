$ErrorActionPreference='Stop'
foreach($i in 0,1,2){
 $p=Start-Process './Astra-Setup-Duo-x64.exe' -ArgumentList "--verify $i" -PassThru -Wait -WindowStyle Hidden
 "mode $i exit $($p.ExitCode)"
 if($p.ExitCode){throw 'failed'}
 $dir=(Get-ChildItem "Проверка $i *" -Directory|Sort-Object LastWriteTime -Descending|Select-Object -First 1).FullName
 foreach($n in 'Astra Browser','Astra Lite'){
 $wanted=($i -eq 2 -or ($i -eq 0 -and $n -eq 'Astra Browser') -or ($i -eq 1 -and $n -eq 'Astra Lite'))
 if((Test-Path "$dir/$n") -ne $wanted){throw "unexpected $n"}
 if($wanted){
 foreach($f in "$n.exe","Uninstall.exe","appearance.js","start.html"){if(!(Test-Path "$dir/$n/$f")){throw $f}}
 if($n -eq 'Astra Lite'){
 if((Get-FileHash "$dir/$n/lite.py").Hash -ne (Get-FileHash "../../../outputs/Astra-Lite/lite.py").Hash){throw 'Lite mismatch'}
 }else{if((Get-FileHash "$dir/$n/engine/astra.cfg").Hash -ne (Get-FileHash "../../../outputs/Astra/engine/astra.cfg").Hash){throw 'Browser mismatch'}}
 "$n OK"
 }
 }
}
