Unicode True
!include "MUI2.nsh"
!include "x64.nsh"
!include "FileFunc.nsh"
Name "Astra Browser"
OutFile "Astra-Browser-Setup-1.0-x64.exe"
InstallDir "$LOCALAPPDATA\Programs\Astra Browser"
RequestExecutionLevel user
SetCompressor /SOLID lzma
SetCompressorDictSize 32
SetDatablockOptimize on
BrandingText "Astra Browser  1.0  •  x64"
VIProductVersion "1.0.0.0"
VIAddVersionKey "ProductName" "Astra Browser"
VIAddVersionKey "FileDescription" "Astra Browser Setup"
VIAddVersionKey "FileVersion" "1.0.0.0"
VIAddVersionKey "ProductVersion" "1.0"
VIAddVersionKey "LegalCopyright" "Astra Browser | Component licenses in README.txt"
!define MUI_ICON "payload\Astra.ico"
!define MUI_UNICON "payload\Astra.ico"
!define MUI_ABORTWARNING
!define MUI_WELCOMEPAGE_TITLE "Установка Astra Browser"
!define MUI_WELCOMEPAGE_TEXT "Astra Browser 1.0 для Windows x64$\r$\n$\r$\nПрограмма установится для текущего пользователя. Закройте окна Astra перед обновлением.$\r$\n$\r$\nЭто независимая экспериментальная сборка. Проверяйте обновления вручную. Исходники изменений и сведения о лицензиях прилагаются."
!define MUI_FINISHPAGE_RUN "$INSTDIR\Astra Browser.exe"
!define MUI_FINISHPAGE_RUN_TEXT "Открыть Astra Browser"
!insertmacro MUI_PAGE_WELCOME
!insertmacro MUI_PAGE_COMPONENTS
!insertmacro MUI_PAGE_INSTFILES
!insertmacro MUI_PAGE_FINISH
!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_LANGUAGE "Russian"
!define ARP "Software\Microsoft\Windows\CurrentVersion\Uninstall\AstraBrowser"
Var Extract
Function .onInit
  ${IfNot} ${RunningX64}
    MessageBox MB_ICONSTOP "Нужна 64-разрядная версия Windows."
    Abort
  ${EndIf}
  SetShellVarContext current
  ${GetParameters} $R0
  ClearErrors
  ${GetOptions} $R0 "/EXTRACT" $R1
  ${IfNot} ${Errors}
    StrCpy $Extract "yes"
  ${Else}
    StrCpy $INSTDIR "$LOCALAPPDATA\Programs\Astra Browser"
  ${EndIf}
FunctionEnd
Section "Astra Browser" Core
  SectionIn RO
  SetOutPath "$INSTDIR"
  File /r "payload\*"
  WriteUninstaller "$INSTDIR\Uninstall.exe"
  ${If} $Extract != "yes"
    CreateShortcut "$SMPROGRAMS\Astra Browser.lnk" "$INSTDIR\Astra Browser.exe" "" "$INSTDIR\Astra.ico"
    WriteRegStr HKCU "${ARP}" "DisplayName" "Astra Browser"
    WriteRegStr HKCU "${ARP}" "DisplayVersion" "1.0"
    WriteRegStr HKCU "${ARP}" "InstallLocation" "$INSTDIR"
    WriteRegStr HKCU "${ARP}" "DisplayIcon" "$INSTDIR\Astra.ico"
    WriteRegStr HKCU "${ARP}" "UninstallString" '"$INSTDIR\Uninstall.exe"'
    WriteRegDWORD HKCU "${ARP}" "NoModify" 1
    WriteRegDWORD HKCU "${ARP}" "NoRepair" 1
    ${GetSize} "$INSTDIR" "/S=0K" $0 $1 $2
    WriteRegDWORD HKCU "${ARP}" "EstimatedSize" "$0"
  ${EndIf}
SectionEnd
Section "Ярлык на рабочем столе" Desktop
  ${If} $Extract != "yes"
    CreateShortcut "$DESKTOP\Astra Browser.lnk" "$INSTDIR\Astra Browser.exe" "" "$INSTDIR\Astra.ico"
  ${EndIf}
SectionEnd
!insertmacro MUI_FUNCTION_DESCRIPTION_BEGIN
!insertmacro MUI_DESCRIPTION_TEXT ${Core} "Браузер и ярлык в меню «Пуск». Установка в $INSTDIR."
!insertmacro MUI_DESCRIPTION_TEXT ${Desktop} "Открывайте Astra Browser с рабочего стола."
!insertmacro MUI_FUNCTION_DESCRIPTION_END
Section "Uninstall"
  SetShellVarContext current
  ReadRegStr $0 HKCU "${ARP}" "InstallLocation"
  ${If} $0 == $INSTDIR
    Delete "$SMPROGRAMS\Astra Browser.lnk"
    Delete "$DESKTOP\Astra Browser.lnk"
    DeleteRegKey HKCU "${ARP}"
  ${EndIf}
  !include "remove-files.nsh"
  Delete "$INSTDIR\region.js"
  Delete "$INSTDIR\Uninstall.exe"
  RMDir "$INSTDIR"
SectionEnd
