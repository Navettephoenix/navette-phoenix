# Compatible with Windows PowerShell 5.1. Signing secrets stay on this computer.
[CmdletBinding()]
param(
    [int]$HighestVersionCode = 0,
    [string]$UploadSha256 = '',
    [string]$KeyStorePath = '',
    [string]$KeyAlias = ''
)

$ErrorActionPreference = 'Stop'

function Read-SigningPassword([string]$Prompt) {
    $secret = Read-Host $Prompt -AsSecureString
    $pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secret)
    try {
        [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer)
    } finally {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer)
        $secret.Dispose()
    }
}

$androidRoot = Split-Path -Parent $PSScriptRoot
if ($HighestVersionCode -eq 0) {
    $entered = Read-Host 'Plus grand code de version deja importe dans Play Console'
    if (-not [int]::TryParse($entered, [ref]$HighestVersionCode)) {
        throw 'Le code de version doit etre un nombre entier releve dans Play Console.'
    }
}
if ($HighestVersionCode -lt 1 -or $HighestVersionCode -ge 2100000000) {
    throw 'Le plus grand code existant doit etre compris entre 1 et 2099999999.'
}
$nextVersionCode = $HighestVersionCode + 1

if ([string]::IsNullOrWhiteSpace($UploadSha256)) {
    $UploadSha256 = Read-Host 'SHA-256 du certificat de cle d importation dans Play Console'
}
$UploadSha256 = $UploadSha256 -replace '[:\s]', ''
if ($UploadSha256 -notmatch '^[0-9a-fA-F]{64}$') {
    throw 'Copiez les 64 caracteres du SHA-256 du certificat de cle d importation.'
}
if ([string]::IsNullOrWhiteSpace($KeyStorePath)) {
    $KeyStorePath = Read-Host 'Chemin du fichier de cle d importation existant (.jks ou .keystore)'
}
$KeyStorePath = (Resolve-Path -LiteralPath $KeyStorePath.Trim().Trim('"')).Path
if (-not (Test-Path -LiteralPath $KeyStorePath -PathType Leaf)) {
    throw 'Le fichier de cle d importation est introuvable.'
}
if ([string]::IsNullOrWhiteSpace($KeyAlias)) {
    $KeyAlias = Read-Host 'Alias de la cle dans ce fichier'
}
if ([string]::IsNullOrWhiteSpace($KeyAlias)) {
    throw 'L alias de la cle est obligatoire.'
}

$releaseConfig = Join-Path $androidRoot 'app\src\release\google-services.json'
$sharedConfig = Join-Path $androidRoot 'app\google-services.json'
$firebasePath = if (Test-Path -LiteralPath $releaseConfig) { $releaseConfig } else { $sharedConfig }
if (-not (Test-Path -LiteralPath $firebasePath -PathType Leaf)) {
    throw 'Ajoutez la configuration Firebase de com.phoenix.navette dans app\src\release\google-services.json.'
}
$firebase = Get-Content -LiteralPath $firebasePath -Raw | ConvertFrom-Json
$packages = @($firebase.client | ForEach-Object { $_.client_info.android_client_info.package_name })
if ($packages -notcontains 'com.phoenix.navette') {
    throw 'Le fichier Firebase selectionne doit contenir l application com.phoenix.navette.'
}

$names = @('JAVA_HOME', 'NAVETTE_UPLOAD_STORE', 'NAVETTE_UPLOAD_ALIAS',
    'NAVETTE_UPLOAD_STORE_PASSWORD', 'NAVETTE_UPLOAD_KEY_PASSWORD')
$previous = @{}
foreach ($name in $names) {
    $previous[$name] = [Environment]::GetEnvironmentVariable($name, 'Process')
}
Push-Location $androidRoot
try {
    if (-not $env:JAVA_HOME -or -not (Test-Path (Join-Path $env:JAVA_HOME 'bin\javac.exe'))) {
        $studioJava = Join-Path $env:ProgramFiles 'Android\Android Studio\jbr'
        if (-not (Test-Path (Join-Path $studioJava 'bin\javac.exe'))) {
            throw 'Definissez JAVA_HOME vers le JDK 21 fourni avec Android Studio.'
        }
        $env:JAVA_HOME = $studioJava
    }
    $env:NAVETTE_UPLOAD_STORE = $KeyStorePath
    $env:NAVETTE_UPLOAD_ALIAS = $KeyAlias
    $env:NAVETTE_UPLOAD_STORE_PASSWORD = Read-SigningPassword 'Mot de passe du fichier de cle'
    if ([string]::IsNullOrEmpty($env:NAVETTE_UPLOAD_STORE_PASSWORD)) {
        throw 'Le mot de passe du fichier de cle est obligatoire.'
    }
    $env:NAVETTE_UPLOAD_KEY_PASSWORD = Read-SigningPassword 'Mot de passe de la cle (Entree si identique)'
    if ([string]::IsNullOrEmpty($env:NAVETTE_UPLOAD_KEY_PASSWORD)) {
        $env:NAVETTE_UPLOAD_KEY_PASSWORD = $env:NAVETTE_UPLOAD_STORE_PASSWORD
    }
    Write-Output "Construction de com.phoenix.navette avec le code $nextVersionCode."
    & .\gradlew.bat --no-daemon --no-configuration-cache :app:bundleRelease `
        "-PnavettePlayHighestVersionCode=$HighestVersionCode" `
        "-PnavettePlayVersionCode=$nextVersionCode" `
        "-PnavettePlayUploadSha256=$UploadSha256" `
        '-PnavetteGoogleMail=true'
    if ($LASTEXITCODE -ne 0) {
        throw 'La construction a echoue. Corrigez le message Gradle avant de televerser un fichier.'
    }

    $bundle = Join-Path $androidRoot 'app\build\outputs\bundle\release\app-release.aab'
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive = [IO.Compression.ZipFile]::OpenRead($bundle)
    try {
        $entries = @($archive.Entries | ForEach-Object { $_.FullName })
        if ($entries -notcontains 'BundleConfig.pb' -or
            $entries -notcontains 'base/manifest/AndroidManifest.xml' -or
            -not ($entries -match '^META-INF/[^/]+\.(RSA|DSA|EC)$')) {
            throw 'Le fichier genere ne correspond pas a un Android App Bundle signe.'
        }
    } finally {
        $archive.Dispose()
    }
    Write-Output "AAB signe genere : $bundle"
    Write-Output "Code de version : $nextVersionCode. Importez ce fichier dans le test interne de com.phoenix.navette."
} finally {
    foreach ($name in $names) {
        [Environment]::SetEnvironmentVariable($name, $previous[$name], 'Process')
    }
    Pop-Location
}
