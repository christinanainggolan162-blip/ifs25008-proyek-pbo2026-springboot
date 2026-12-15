# Mengganti username default "student" dengan username Anda di seluruh proyek.
# Pakai (PowerShell, dari folder proyek):  .\rename-username.ps1 -Username 11S25008
# Catatan: nama package Java tidak boleh diawali angka. Bila username diawali angka,
# package otomatis memakai awalan "u" + huruf kecil (11S25008 -> u11s25008).
param([Parameter(Mandatory = $true)][string]$Username)
$ErrorActionPreference = "Stop"
$old = "student"
$pkg = $Username
if ($Username -match '^\d') { $pkg = "u" + $Username.ToLower() }
$root = Split-Path -Parent $MyInvocation.MyCommand.Path

$files = Get-ChildItem -Path $root -Recurse -File -Include *.java, *.xml, *.yaml, *.md, *.json, *.properties, .env, .env.example, Jenkinsfile |
    Where-Object { $_.FullName -notmatch '\\(target|node_modules|\.git)\\' }

foreach ($f in $files) {
    $c = Get-Content -Raw -Encoding UTF8 $f.FullName
    $n = $c.Replace("${old}springbootcampuscomplaint", "${pkg}springbootcampuscomplaint").Replace("${old}-proyek-pbo2026-springboot-campuscomplaint", "${Username}-proyek-pbo2026-springboot-campuscomplaint")
    if ($n -ne $c) {
        [System.IO.File]::WriteAllText($f.FullName, $n, (New-Object System.Text.UTF8Encoding($false)))
    }
}

foreach ($base in @("src\main\java\org\delcom", "src\test\java\org\delcom")) {
    $p = Join-Path $root "$base\${old}springbootcampuscomplaint"
    if (Test-Path $p) { Rename-Item $p "${pkg}springbootcampuscomplaint" }
}

Write-Host "Selesai. Package: org.delcom.${pkg}springbootcampuscomplaint"
Write-Host "Ganti nama folder proyek menjadi: $Username-proyek-pbo2026-springboot-campuscomplaint"
