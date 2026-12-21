param([switch]$Preview)
$fw='C:\Windows\Microsoft.NET\Framework64\v4.0.30319'
$opts=@('/nologo','/optimize+','/platform:x64','/resource:window.xaml,window.xaml','/win32icon:..\payload\Astra.ico','/r:System.IO.Compression.dll','/r:System.Windows.Forms.dll','/r:Microsoft.CSharp.dll')
foreach($r in 'WindowsBase','PresentationCore','PresentationFramework','System.Xaml'){if(Test-Path "$fw\WPF\$r.dll"){$opts+="/r:$fw\WPF\$r.dll"}else{$opts+="/r:$fw\$r.dll"}}
if($Preview){$opts+=@('/define:PREVIEW','/out:Preview.exe')}else{$opts+=@('/target:winexe','/out:Astra-Setup-Duo-x64.exe','/resource:lite.zip,lite.zip','/resource:browser.zip,browser.zip')}
$code=Get-Content Studio.cs -Raw
if(!$Preview){
  $ErrorActionPreference='Stop'
  $code=$code.Replace('LITEHASH',(Get-FileHash lite.zip).Hash).Replace('HASHHERE',(Get-FileHash browser.zip).Hash)
}
$code|Set-Content build.cs -Encoding utf8BOM
& "$fw\csc.exe" @opts build.cs
if($LASTEXITCODE -eq 0 -and $Preview){./Preview.exe}





