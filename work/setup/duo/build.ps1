param([switch]$Preview)
$fw='C:\Windows\Microsoft.NET\Framework64\v4.0.30319'
$opts=@('/nologo','/optimize+','/platform:x64','/resource:window.xaml,window.xaml','/win32icon:..\payload\Astra.ico','/r:System.IO.Compression.dll','/r:System.Windows.Forms.dll','/r:Microsoft.CSharp.dll')
foreach($r in 'WindowsBase','PresentationCore','PresentationFramework','System.Xaml'){if(Test-Path "$fw\WPF\$r.dll"){$opts+="/r:$fw\WPF\$r.dll"}else{$opts+="/r:$fw\$r.dll"}}
if($Preview){$opts+=@('/define:PREVIEW','/out:Preview.exe')}else{$opts+=@('/target:winexe','/out:Astra-Setup-Duo-x64.exe','/resource:lite.zip,lite.zip','/resource:browser.zip,browser.zip')}
(Get-Content Studio.cs -Raw).Replace('LITEHASH',(Get-Content litehash.txt -First 1)).Replace('HASHHERE',(Get-Content hash.txt -First 1))|Set-Content build.cs -Encoding utf8BOM
& "$fw\csc.exe" @opts build.cs
if($LASTEXITCODE -eq 0 -and $Preview){./Preview.exe}




