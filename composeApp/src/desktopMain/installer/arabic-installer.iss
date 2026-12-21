[Setup]
AppId={{870C0E51-8E5F-4960-BA61-AC9F2B75870D}
AppName=NuvioCodeineXO Arabic
AppVersion={#AppVersion}
AppPublisher=NuvioCodeineXO Arabic contributors
AppPublisherURL=https://github.com/Kkhalid07/NuvioCodeineXO
AppSupportURL=https://github.com/Kkhalid07/NuvioCodeineXO/issues
AppUpdatesURL=https://github.com/Kkhalid07/NuvioCodeineXO/releases
DefaultDirName={localappdata}\Programs\NuvioCodeineXO-Arabic
DefaultGroupName=NuvioCodeineXO Arabic
DisableDirPage=yes
UsePreviousAppDir=no
DisableProgramGroupPage=yes
OutputDir={#OutputDir}
OutputBaseFilename={#OutputBaseFilename}
SetupIconFile={#AppIconPath}
Compression=lzma2
SolidCompression=yes
WizardStyle=modern dark
PrivilegesRequired=lowest
ArchitecturesInstallIn64BitMode=x64compatible
ArchitecturesAllowed=x64compatible
MinVersion=10.0
CloseApplications=yes
RestartApplications=no
UninstallDisplayIcon={app}\NuvioCodeineXO.exe

[Languages]
Name: "english"; MessagesFile: "compiler:Default.isl"

[Tasks]
Name: "desktopicon"; Description: "{cm:CreateDesktopIcon}"; Flags: unchecked

[Files]
Source: "{#AppSourceDir}\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs
Source: "{#LicensePath}"; DestDir: "{app}"; DestName: "LICENSE.txt"; Flags: ignoreversion

[InstallDelete]
Type: filesandordirs; Name: "{app}\app"
Type: filesandordirs; Name: "{app}\runtime"

[Icons]
Name: "{autoprograms}\NuvioCodeineXO Arabic"; Filename: "{app}\NuvioCodeineXO.exe"
Name: "{autodesktop}\NuvioCodeineXO Arabic"; Filename: "{app}\NuvioCodeineXO.exe"; Tasks: desktopicon

[Run]
Filename: "{app}\NuvioCodeineXO.exe"; Description: "{cm:LaunchProgram,NuvioCodeineXO Arabic}"; Flags: nowait postinstall skipifsilent unchecked

[Code]
function PrepareToInstall(var NeedsRestart: Boolean): String;
begin
  Result := '';
  if CompareText(RemoveBackslashUnlessRoot(ExpandConstant('{app}')),
    ExpandConstant('{localappdata}\Programs\NuvioCodeineXO-Arabic')) <> 0 then
    Result := 'This installer uses a separate folder for NuvioCodeineXO Arabic.';
end;
