# Menjalankan aplikasi dengan pemeriksaan awal:
#   1. JDK harus 25 atau lebih baru
#   2. .env tersedia dan password terisi
#   3. mvnw spring-boot:run   (database dibuat otomatis bila belum ada)
# Pakai:  .\run.cmd            -> menjalankan aplikasi
#         .\run.cmd test       -> menjalankan tes
param([string]$Goal = "spring-boot:run")

Set-Location $PSScriptRoot

function Fail($message) {
    Write-Host ""
    Write-Host "[GAGAL] $message" -ForegroundColor Red
    exit 1
}

# ---- 1. Cek JDK (memakai java yang sama dengan yang dipakai Maven) ----
$javaExe = "java"
if ($env:JAVA_HOME) {
    $candidate = Join-Path $env:JAVA_HOME "bin\java.exe"
    if (-not (Test-Path $candidate)) {
        Fail "JAVA_HOME menunjuk ke lokasi yang tidak valid: $($env:JAVA_HOME)"
    }
    $javaExe = $candidate
}
$versionText = ""
try {
    $previous = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    $versionText = (& $javaExe -version 2>&1 | Out-String)
    $ErrorActionPreference = $previous
} catch {
    $versionText = ""
}
if ($versionText -notmatch 'version "(\d+)') {
    Fail "Java tidak ditemukan. Pasang JDK 25 lalu set JAVA_HOME ke folder JDK tersebut."
}
$major = [int]$Matches[1]
if ($major -lt 25) {
    Fail "JDK yang terdeteksi versi $major. Proyek ini WAJIB JDK 25 atau lebih baru. Pasang JDK 25 dan set JAVA_HOME ke folder JDK 25."
}
Write-Host "[OK] JDK $major terdeteksi." -ForegroundColor Green

# ---- 2. Siapkan .env ----
if (-not (Test-Path ".env")) {
    Copy-Item ".env.example" ".env"
    Write-Host "[INFO] File .env dibuat dari .env.example."
}
$utf8 = New-Object System.Text.UTF8Encoding($false)
$lines = [System.IO.File]::ReadAllLines((Join-Path $PSScriptRoot ".env"))

function Get-EnvValue($key) {
    foreach ($line in $lines) {
        if ($line -match "^\s*$key\s*=(.*)$") { return $Matches[1].Trim() }
    }
    return ""
}
function Set-EnvValue($key, $value) {
    $found = $false
    $script:lines = $script:lines | ForEach-Object {
        if ($_ -match "^\s*$key\s*=") { $found = $true; "$key=$value" } else { $_ }
    }
    if (-not $found) { $script:lines = @($script:lines) + "$key=$value" }
    [System.IO.File]::WriteAllLines((Join-Path $PSScriptRoot ".env"), $script:lines, $utf8)
}

if ((Get-EnvValue "DB_PASSWORD") -eq "") {
    $secure = Read-Host "Masukkan password PostgreSQL untuk user '$(Get-EnvValue 'DB_USERNAME')'" -AsSecureString
    $plain = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure))
    if ([string]::IsNullOrEmpty($plain)) { Fail "Password tidak boleh kosong." }
    Set-EnvValue "DB_PASSWORD" $plain
    Write-Host "[OK] Password disimpan ke .env (file ini tidak ikut git)." -ForegroundColor Green
}

if ((Get-EnvValue "ROOT_PASSWORD") -eq "") {
    $chars = (48..57) + (65..90) + (97..122)
    $generated = -join ($chars | Get-Random -Count 16 | ForEach-Object { [char]$_ })
    Set-EnvValue "ROOT_PASSWORD" $generated
    Write-Host "[OK] Password admin dibuat otomatis: $generated  (juga tersimpan di .env)" -ForegroundColor Yellow
}

Write-Host "[INFO] Login admin -> username: $(Get-EnvValue 'ROOT_USERNAME'), password: lihat ROOT_PASSWORD di .env"

# ---- 3. Jalankan Maven Wrapper ----
Write-Host "[INFO] Menjalankan: mvnw $Goal  (run pertama bisa beberapa menit)"
& (Join-Path $PSScriptRoot "mvnw.cmd") $Goal
exit $LASTEXITCODE
