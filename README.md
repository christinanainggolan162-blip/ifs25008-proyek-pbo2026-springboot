# Aplikasi Pengaduan Fasilitas Kampus

Java 25 · Spring Boot 4.1.2 · Vaadin 25.3.4 · JDBC PostgreSQL · Clean Architecture · Integrasi AI (OpenAI-compatible)

Mengikuti pola **Deskripsi Proyek Akhir PBO 2026** (domain: pengaduan fasilitas kampus).

## Penamaan
| Item | Nilai |
|---|---|
| Folder / artifact | `{{username}}-proyek-pbo2026-springboot-campuscomplaint` (bawaan: `student-…`) |
| Package | `org.delcom.{{username}}springbootcampuscomplaint` |
| Database | `proyek_pbo2026_campuscomplaint` |
| Branch | `main` |

Ganti `student` dengan username Anda: `.\rename-username.ps1 -Username username_anda`, lalu ganti nama folder.

## Syarat
- **JDK 25+** dan PostgreSQL berjalan (database dibuat otomatis bila belum ada)
- Koneksi internet saat run pertama (dependency + frontend Vaadin)
- Maven tidak perlu dipasang (ada Maven Wrapper)

## Menjalankan (VS Code, Windows)
```
.\run.cmd            # jalankan aplikasi (password PostgreSQL ditanya sekali, disimpan di .env)
.\run.cmd test       # jalankan tes
.\mvnw.cmd clean verify          # tes + JaCoCo 100%
.\mvnw.cmd -B clean verify -Pproduction   # seperti di Jenkins
```
Buka http://localhost:8080 — admin: `admin` / `ROOT_PASSWORD` di `.env`. Mahasiswa: daftar lewat `/register`.

## Konfigurasi `.env` (jangan di-commit)
`APP_PORT, DB_HOST, DB_PORT, DB_DATABASE, DB_USERNAME, DB_PASSWORD, ROOT_USERNAME, ROOT_PASSWORD, UPLOAD_DIR, OPENAI_ENDPOINT, OPENAI_KEY, OPENAI_MODEL`
`OPENAI_KEY` kosong = mode demo tanpa internet (InMemoryAiService).

## Fitur & hak akses
| Rute | Akses |
|---|---|
| `/login`, `/register` | Anonim (sudah login → `/`) |
| `/uploads/**`, `/icons/**` | Publik statis |
| `/`, `/profile` | USER & ADMIN (belum login → `/login`) |
| `/dashboard`, `/users`, `/user-complaints` | ADMIN (USER → `/`) |

- Auth: register (username unik, password ≥ 8), login, logout; password **BCrypt** (salted); seed admin dari `ROOT_*`.
- Pengaduan: CRUD + validasi, cari / filter status / urut (default terbaru), kartu ringkasan, foto bukti + zoom 1.0x↔1.8x.
- Generate AI: prompt → ProgressBar (async) → preview → Terapkan (simpan). Plus saran kategori, draf balasan, ringkasan tren.
- Admin: daftar pengguna, pengaduan per pengguna (read-only), dashboard statistik.
- ID elemen uji login: `login-username`, `login-password`, `login-submit`.
- Seed: admin + 5 contoh pengaduan (hanya bila tabel kosong).

## Arsitektur
```
domain/      entity, exception, repository (port), ai (port IAiService), PasswordHasher (port)
usecase/     AuthUseCase, UserUseCase, ComplaintUseCase, AiAssistantUseCase
adapter/     repository (InMemory + Jdbc), ai (OpenAI-compatible + InMemory), security (BCrypt), storage, presenter
framework/   auth (AuthSession, AuthGuard), view (Vaadin), web (UploadFilter /uploads/**)
config/      AppConfig (composition root)
```
Dependency Rule: domain ← usecase ← adapter/framework (domain tidak mengimpor Spring/Vaadin/JDBC/HTTP).

## Alur status
BARU → DITINJAU → DIPROSES → SELESAI. DITOLAK hanya dari BARU atau DITINJAU. SELESAI dan DITOLAK final.

## Testing & CI/CD
- JaCoCo 0.8.14 wajib 100% (INSTRUCTION, BRANCH, LINE, METHOD, CLASS); dikecualikan: `framework/view`, `framework/auth`, `App`.
- `Jenkinsfile` 8 stage: Checkout → Build & Test → Trivy → SonarQube → Quality Gate → Package → Publish → Deploy.
- `sonar-project.properties` sudah disiapkan.

## Masalah umum
| Gejala | Solusi |
|---|---|
| "WAJIB memakai JDK 25" | Pasang JDK 25, set `JAVA_HOME`, buka terminal baru |
| `password authentication failed` | Kosongkan `DB_PASSWORD` di `.env`, jalankan `.\run.cmd` lagi |
| Login admin lama gagal | Hash lama SHA-256 tidak dipakai lagi; database baru `proyek_pbo2026_campuscomplaint` otomatis dibuat |
| JaCoCo gagal | Buka `target/site/jacoco/index.html`, tambah test untuk baris merah |
| Halaman putih lama di awal | Vaadin membangun frontend; tunggu lalu refresh |
