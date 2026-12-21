Unicode True
!include "MUI2.nsh"
!include "LogicLib.nsh"
Name "Astra Lite"
OutFile "writer.exe"
RequestExecutionLevel user
SilentInstall silent
Icon "lite\Astra.ico"
!define MUI_UNICON "lite\Astra.ico"
!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_LANGUAGE "Russian"
Section
WriteUninstaller "$EXEDIR\lite\Uninstall.exe"
SectionEnd
Section "Uninstall"
SetShellVarContext current
SetRegView 64
ReadRegStr $0 HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\AstraLite" "InstallLocation"
${If} $0 == $INSTDIR
 Delete "$SMPROGRAMS\Astra Lite.lnk"
 Delete "$DESKTOP\Astra Lite.lnk"
 DeleteRegKey HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\AstraLite"
${EndIf}
!include "remove-lite.nsh"
Delete "$INSTDIR\Uninstall.exe"
RMDir "$INSTDIR"
SectionEnd
