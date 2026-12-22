# Stand-Up NOW - Sistem de Gestiune Evenimente

[![CI](https://github.com/LSStefan/stand-up-app/actions/workflows/ci.yml/badge.svg)](https://github.com/LSStefan/stand-up-app/actions/workflows/ci.yml)

Stand-Up NOW este o aplicație web completă dezvoltată în **Spring Boot** destinată managementului spectacolelor de comedie. Aplicația permite administrarea artiștilor, a evenimentelor și procesarea rezervărilor de bilete în timp real.

## 🚀 Tehnologii Utilizate

* **Backend:** Java 25, Spring Boot 3.5.9
* **Acces Date:** Spring JDBC (JdbcTemplate)
* **Bază de date:** MySQL 8.4 (Docker), migrări Flyway
* **Frontend:** Thymeleaf, Bootstrap 5, HTML5, CSS3
* **Securitate:** Spring Security (roluri CLIENT/ADMIN, BCrypt, CSRF), Prepared Statements

## ⚙️ Configurare și rulare

### Ce ai nevoie
* [Git](https://git-scm.com/downloads)
* [Java 25 (JDK)](https://adoptium.net/), cu variabila `JAVA_HOME` setată
* [Docker Desktop](https://www.docker.com/products/docker-desktop/), pornit

Maven nu trebuie instalat: proiectul include Maven Wrapper (`mvnw`).

### 1. Descarcă proiectul
```bash
git clone https://github.com/LSStefan/stand-up-app.git
cd stand-up-app
```

### 2. Configurează parolele
Copiază `.env.example` ca `.env`:

```bash
cp .env.example .env
```

Deschide `.env` și completează ambele valori, doar cu litere și cifre:

| Variabilă | La ce folosește |
| :--- | :--- |
| `DB_PASSWORD` | parola bazei de date MySQL |
| `ADMIN_PASSWORD` | parola contului `admin` din aplicație |

Fișierul `.env` este ignorat de Git și nu trebuie urcat pe GitHub.

### 3. Pornește baza de date
```bash
docker compose up -d
```

La prima pornire, MySQL are nevoie de aproximativ 30 de secunde ca să fie gata.

### 4. Pornește aplicația
Windows (PowerShell):
```powershell
.\mvnw.cmd spring-boot:run
```

Linux / macOS:
```bash
./mvnw spring-boot:run
```

În IntelliJ, deschide proiectul și rulează clasa `StandUpApplication`.

La prima pornire, Flyway creează tabelele și câteva date demo, iar aplicația creează contul `admin`.

### 5. Deschide aplicația

| Pagină | Adresă |
| :--- | :--- |
| Pagina de start | http://localhost:8080/index |
| Spectacole și artiști | http://localhost:8080/home |
| Login | http://localhost:8080/login |
| Administrare | http://localhost:8080/admin |

Administrator: utilizatorul `admin`, cu parola din `ADMIN_PASSWORD`. Pentru un cont de client, folosește pagina de înregistrare.

### Teste
```bash
./mvnw test
```

Pe Windows: `.\mvnw.cmd test`. Docker trebuie să fie pornit; testele folosesc un MySQL temporar și nu ating baza ta de date.

### Oprire
Oprește aplicația cu `Ctrl + C`, apoi baza de date cu `docker compose down`. Datele rămân salvate. Cu `docker compose down -v` se șterg și datele.

### Probleme frecvente

| Mesaj | Rezolvare |
| :--- | :--- |
| `Seteaza DB_PASSWORD in .env` | lipsește fișierul `.env` sau parola din el |
| `Communications link failure` | MySQL încă pornește; așteaptă puțin și încearcă din nou |
| `Access denied for user 'standup'` | parola din `.env` a fost schimbată după prima pornire; revino la cea veche sau recreează baza cu `docker compose down -v` (șterge datele) |
| `Port 8080 was already in use` | altă aplicație folosește portul 8080; oprește-o |

## 📋 Funcționalități Principale

### Administrare (Panou de Control)
* **Management Artiști:** CRUD complet (Creare, Citire, Actualizare, Ștergere) pentru comedianti, inclusiv gestionarea biografiilor.
* **Management Spectacole:** Adăugarea evenimentelor, setarea prețurilor și a capacității sălii.
* **Alocare Artiști:** Sistem de legătură Many-to-Many între artiști și spectacole.
* **Dashboard Statistici:** Analiză avansată a datelor prin interogări complexe.

### Utilizatori / Clienți
* **Vizualizare Evenimente:** Listă dinamică a spectacolelor disponibile.
* **Profil Artist:** Pagini dedicate cu descrieri preluate din baza de date.
* **Rezervare Bilete:** Proces automatizat de achiziție cu scăderea stocului în timp real.

## 🔌 API REST

| Metodă | Adresă | Acces | Răspuns |
| :--- | :--- | :--- | :--- |
| GET | `/api/spectacole` | public | 200 |
| GET | `/api/spectacole/{id}` | public | 200, 404 |
| POST | `/api/register` | public | 201, 400, 409 |
| GET | `/api/rezervari` | client | 200, 401 |
| GET | `/api/rezervari/{id}` | client | 200, 401, 404 |
| POST | `/api/rezervari` | client | 201, 400, 401, 404, 409 |

Rezervările folosesc HTTP Basic, iar fiecare client le vede doar pe ale lui. Exemplu:

```bash
curl -u utilizator:parola -H "Content-Type: application/json" \
  -d '{"showId": 1, "nrBilete": 2}' http://localhost:8080/api/rezervari
```

## 📊 Analiza Datelor (SQL Business Intelligence)

Proiectul include interogări complexe pentru monitorizarea afacerii:
1.  **Top Artiști:** Clasament bazat pe volumul de bilete vândute.
2.  **Jurnal Vânzări:** Raport detaliat care conectează 5 tabele (Plăți, Rezervări, Clienți, Show-uri, Artiști).
3.  **Clienți Premium:** Identificarea utilizatorilor cu cheltuieli peste media sistemului.
4.  **Grad de Ocupare:** Calculul procentual al biletelor vândute față de capacitatea sălii.




## 🔒 Securitate

Aplicația implementează cele mai bune practici de securitate la nivel de bază de date prin utilizarea **parametrilor variabili (`?`)**, eliminând riscul de SQL Injection:

```java
String sql = "UPDATE Showuri SET NrBilete = NrBilete - ? WHERE ShowID = ? AND NrBilete >= ?";
jdbcTemplate.update(sql, nrBilete, showId, nrBilete);
```

## 📸 Capturi

| | |
| :---: | :---: |
| **Pagina de start**<br><img src="https://github.com/user-attachments/assets/1cc7705c-9097-47d7-bea3-2fa34deeb79a" alt="Pagina de start" width="420"> | **Spectacole**<br><img src="https://github.com/user-attachments/assets/29056744-ba9a-4438-af59-26dd488f0ace" alt="Spectacole" width="420"> |
| **Artiști**<br><img src="https://github.com/user-attachments/assets/c97f18b8-9032-4d7d-aecc-f0a18cdff6c1" alt="Artiști" width="420"> | **Biletele clientului**<br><img src="https://github.com/user-attachments/assets/e21da4fd-264f-4ba8-b459-77b3a4b0e1d7" alt="Biletele clientului" width="420"> |
| **Panou de administrare**<br><img src="https://github.com/user-attachments/assets/0dd7775b-dff9-4aac-8531-ddfb1cb23d69" alt="Panou de administrare" width="420"> | **Gestionare artiști**<br><img src="https://github.com/user-attachments/assets/86e3d348-3f19-492d-95ec-b7883c50adc5" alt="Gestionare artiști" width="420"> |

**Rapoarte pentru administrator**<br>
<img src="https://github.com/user-attachments/assets/7d999c07-90ad-487b-88b4-b0ef3b0c3960" alt="Rapoarte pentru administrator" width="850">
