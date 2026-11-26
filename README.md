# Beer Club — System Zarządzania Klubem Piwnym

System służący do zarządzania klubem piwnym oraz jego programem lojalnościowym. Użytkownicy mogą przeglądać dostępne piwa, składać zamówienia oraz zbierać punkty piwne za dokonane zakupy. Zebrane punkty mogą następnie zostać wymienione na różnego rodzaju kupony (np. „2 piwa w cenie 1”, darmowe piwo lub zniżkę na wybrany produkt).

System obsługuje konta użytkowników, katalog piw, zamówienia, naliczanie i wykorzystanie punktów oraz katalog dostępnych kuponów.

---

## Wymagania projektu zaliczeniowego

Warunkiem zaliczenia przedmiotu jest oddanie projektu oraz prezentacja działającej aplikacji. Projekt może być wykonany samodzielnie lub w zespole 2–3 osobowym. W przypadku pracy zespołowej należy jasno określić podział zadań dla poszczególnych osób.

### Wymagania obowiązkowe

- **Architektura klient–serwer:** aplikacja kliencka (np. Android, JavaFX lub Vaadin) z backendem opartym na Spring Boot.
- **Trwałe przechowywanie danych:** połączenie z bazą danych i implementacja co najmniej podstawowych operacji CRUD.
- **Bezpieczeństwo i uwierzytelnianie:** logowanie użytkowników z podziałem na role, np. z użyciem JWT i Spring Security.
- **Serializacja danych:** obsługa importu oraz eksportu plików w formacie XML lub JSON.
- **Testy i dokumentacja:** testy jednostkowe i integracyjne oraz dokumentacja REST API (OpenAPI), plik README i opis podziału ról w zespole.

### Wymagania opcjonalne

- Harmonogram rozwoju projektu, np. w Jira, Asana lub Trello.
- System kontroli wersji Git.
- Konteneryzacja aplikacji przy użyciu Dockera.

Projekt powinien spełniać powyższe wymagania niezależnie od wybranego tematu.

## Skład grupy
- **Osoba 1** (Lead: Users, Security, Beer Catalog)
- **Osoba 2** (Lead: Orders, Loyalty, Coupons)

---

## Role w systemie
- **Klient** — przegląda ofertę piw, składa zamówienia, otrzymuje punkty za zakupy, sprawdza ich stan oraz wymienia je na kupony.
- **Administrator** — dodaje piwa i kupony do katalogu.

Przy dodawaniu piwa administrator może podać adres zdjęcia (URL) lub ścieżkę do pliku w `src/main/resources/static`, np. `/images/beers/ipa.png`. Katalog wyświetla zapisane zdjęcie. W projekcie znajdują się wygenerowane przykładowe zdjęcia piw.

Rejestracja publiczna tworzy wyłącznie konto klienta. Rola administratora nie jest wybierana w formularzu rejestracji.

Na nowej, pustej bazie przy pierwszym uruchomieniu automatycznie tworzone są konta demonstracyjne:

| Rola | Login | Hasło |
|---|---|---|
| Administrator | `admin` | `admin123` |
| Klient | `anna` | `anna123` |

Konto Anny startuje ze 120 punktami. Dane kont są dodawane przez aplikację przy inicjalizacji pustej bazy — osobny skrypt ani ręczne tworzenie konta nie są potrzebne.

## Logika biznesowa i cykl życia procesów (Business Flow & Statuses)

### 1. Cykl życia zamówienia (Order Lifecycle)
```text
Klient składa zamówienie ──► COMPLETED ──► naliczenie punktów
```
- **Statusy zamówień (`OrderStatus`):**
  - `PLACED` — zamówienie złożone przez klienta (koszyk zatwierdzony).
  - `IN_PROGRESS` i `READY` — dodatkowe statusy, które nie są potrzebne w podstawowym przepływie aplikacji.
  - `COMPLETED` — zamówienie opłacone w aplikacji. System od razu nalicza punkty klientowi.
  - `CANCELLED` — zamówienie anulowane (punkty nie są przyznawane).

- **Algorytm naliczania punktów lojalnościowych:**
  - Przypisanie 1 punktu za każde wydane 10 zł (np. zamówienie za 50 zł = 5 punktów piwnych).
  - Naliczanie następuje wyłącznie po osiągnięciu statusu `COMPLETED`, co eliminuje ryzyko naliczenia punktów za anulowane transakcje.

---

### 2. Cykl życia kuponów (Coupon Lifecycle)
```text
Punkty lojalnościowe ──► Wymiana ──► ACTIVE (kod) ──► USED (realizacja)
                                        │
                                        └──► EXPIRED (przeterminowany)
```
- **Statusy kuponów (`CouponStatus`):**
  - `ACTIVE` — kupon aktywny z wygenerowanym unikalnym kodem promocyjnym, gotowy do wykorzystania przy kolejnym zamówieniu.
  - `USED` — kupon został zastosowany przy zamówieniu.
  - `EXPIRED` — kupon wygasły (termin ważności upłynął, brak możliwości realizacji).

## Macierz odpowiedzialności w zespole

| Wymaganie | Osoba 1 | Osoba 2 |
|---|---|---|
| **Spring Boot** | + | + |
| **Baza danych** | Konfiguracja MongoDB, kolekcje `User`, `Beer` | Kolekcje `Orders`, `Points`, `Coupons` |
| **CRUD** | `Users`, `Beers` | `Orders`, `Coupons` |
| **Spring Security** | Lead | Support |
| **JWT** | Lead | Support |
| **REST API** | `User`, `Beer` | `Order`, `Loyalty`, `Coupon` |
| **Vaadin (Frontend)** | Login, Register, Profile, Beers | Orders, Loyalty, Coupons |
| **Testy jednostkowe** | `User`, `Beer`, `Security` | `Order`, `Loyalty`, `Coupon` |
| **Testy integracyjne** | `Auth`, `Beer` | `Orders`, `Coupons` |
| **Dokumentacja OpenAPI** | `User`, `Beer` | `Order`, `Loyalty`, `Coupon` |
| **Docker** | Backend Dockerfile, Spring config | MongoDB Docker config, `docker-compose.yml` |
| **Git** | Wspólnie | Wspólnie |
| **Jira** | Wspólnie | Wspólnie |
| **README** | Wspólnie | Wspólnie |

---

## Szczegółowy zakres zadań

### Osoba 1 — Users, Security & Beer Catalog
- **Backend:**
  - Konfiguracja projektu Spring Boot oraz Spring Data MongoDB
  - Dokument `User` oraz enum `Role` (`CLIENT`, `ADMIN`)
  - Rejestracja i logowanie użytkowników
  - Konfiguracja Spring Security i uwierzytelnianie tokenami JWT
  - Obsługa profilu użytkownika
  - Dokument `Beer` oraz pełny CRUD
  - REST API katalogu piw oraz walidacja / obsługa błędów
- **Frontend (Vaadin):**
  - Widoki logowania i rejestracji
  - Widok profilu użytkownika
  - Katalog piw oraz szczegóły piwa
  - Panel administratora do zarządzania piwami
- **Testy:**
  - Testy jednostkowe użytkowników i serwisów
  - Testy integracyjne autoryzacji i zabezpieczeń
  - Testy CRUD dla piw
- **Dokumentacja:**
  - Opis architektury i zabezpieczeń
  - Role użytkowników
  - Specyfikacja OpenAPI dla modułów `User` i `Beer`
  - Dockerfile dla backendu

### Osoba 2 — Orders, Loyalty & Coupons
- **Backend:**
  - Dokumenty `Order`, `OrderItem`, obsługa statusów zamówienia
  - Logika koszyka zakupowego, składanie i przetwarzanie zamówień
  - Dokument `PointTransaction`, algorytm naliczania i historia punktów
  - Dokument `Coupon`, typy kuponów, generowanie unikalnych kodów
  - Walidacja i wymiana punktów na kupony
- **Frontend (Vaadin):**
  - Koszyk zakupowy i składanie zamówień
  - Widok „Moje zamówienia”
  - Stan konta i historia punktów
  - Katalog kuponów, widok „Moje kupony” i realizacja kuponu
- **Testy:**
  - Testy jednostkowe zamówień i serwisów
  - Testy modułu punktów i kuponów
  - Testy integracyjne zamówień
- **Dokumentacja:**
  - Opis logiki biznesowej i bazy danych
  - Przepływ zamówień, punktów i kuponów
  - Specyfikacja OpenAPI dla modułów `Order`, `Loyalty` i `Coupon`
  - Konfiguracja bazy MongoDB w Dockerze oraz `docker-compose.yml`

---

## Punkty końcowe REST API

### Osoba 1
- `POST /api/auth/register` — rejestracja nowego konta
- `POST /api/auth/login` — logowanie i generowanie tokena JWT
- `GET /api/users/me` — profil zalogowanego użytkownika
- `GET /api/beers` — publiczny katalog piw
- `GET /api/beers/{id}` — szczegóły wybranego piwa
- `POST /api/admin/beers` — dodanie nowego piwa (Admin)
- `PUT /api/admin/beers/{id}` — edycja piwa (Admin)
- `DELETE /api/admin/beers/{id}` — usunięcie piwa (Admin)
- `GET /api/admin/data/beers/export` — pobranie katalogu piw jako `beers.json` (Admin)
- `POST /api/admin/data/beers/import` — import katalogu z pliku JSON; istniejące ID są ignorowane (Admin)
- `GET /api/admin/data/users/export` — pobranie profili użytkowników jako `users.json` bez haseł (Admin)
- `POST /api/admin/data/users/import` — import lub aktualizacja profili użytkowników z JSON (Admin)

Import i eksport są dostępne również w panelu administratora. Przy imporcie użytkowników rekord jest dopasowywany po loginie: istniejący profil można aktualizować bez zmiany hasła, a dla nowego konta wymagane jest pole `password` o długości co najmniej 8 znaków. Eksport nigdy nie zawiera haseł ani ich skrótów.

Przykładowy rekord nowego użytkownika w importowanym pliku `users.json`:
```json
[
  {
    "username": "jan",
    "email": "jan@example.com",
    "name": "Jan Kowalski",
    "points": 0,
    "roles": ["ROLE_CLIENT"],
    "password": "new-password-123"
  }
]
```

### Osoba 2
- `POST /api/orders` — utworzenie nowego zamówienia
- `GET /api/orders` — lista zamówień użytkownika
- `GET /api/orders/{id}` — szczegóły zamówienia
- `GET /api/points` — aktualny stan punktów
- `GET /api/points/history` — historia naliczeń i wydatków punktów
- `GET /api/coupons` — katalog dostępnych kuponów do wymiany
- `POST /api/coupons/{couponId}/redeem` — wymiana punktów na kod kuponu

---

## Model gałęzi Git
```text
main
  │
  └── develop
       ├── feature/auth
       ├── feature/beers
       ├── feature/orders
       ├── feature/loyalty
       └── feature/coupons
```

---

## Stack technologiczny
- **Backend:** Java 21, Spring Boot, Spring Data MongoDB, Spring Security, JWT
- **Baza danych:** MongoDB
- **Frontend:** Vaadin
- **API & Dokumentacja:** REST API + JSON, OpenAPI / Swagger
- **Testy:** JUnit, Spring Boot Test
- **DevOps:** Docker, Docker Compose, Git

---

## Uruchomienie projektu

### Wymagania wstępne
- Docker Desktop z Docker Compose

### Pierwsze uruchomienie
Sklonuj repozytorium i uruchom aplikację z jego katalogu:
```powershell
git clone https://github.com/zlatkeus/beer-club.git
cd beer-club
docker compose up --build
```
Docker buduje aplikację na Java 21, uruchamia MongoDB 9.0 i po jej gotowości uruchamia backend. Lokalna instalacja Java nie jest wymagana. Aplikacja dostępna jest pod adresem http://localhost:8080.

Na nowym wolumenie MongoDB aplikacja automatycznie dodaje piwa, kupony i konta demo opisane wyżej. Zaloguj się jako `admin`, aby zarządzać piwami i kuponami, albo jako `anna`, aby korzystać ze strony klienta. Haslo admin123, anna123

Zatrzymanie: naciśnij `Ctrl+C`. Dane MongoDB są zachowywane w Docker volume, więc pozostaną po ponownym uruchomieniu. Następne uruchomienie z katalogu repozytorium: `docker compose up`.

Compose udostępnia MongoDB na porcie `27018`, aby nie kolidowała z bazą działającą lokalnie na porcie `27017`.

### Uruchomienie aplikacji bez Dockera
Opcjonalnie wymaga lokalnego JDK 21 lub nowszego i działającej MongoDB na porcie `27017`:
```bash
./gradlew bootRun
```

### Dokumentacja Swagger UI
Po uruchomieniu aplikacji dokumentacja i testowanie endpointów dostępne są pod adresem:
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **Specyfikacja OpenAPI JSON:** http://localhost:8080/v3/api-docs

### Uruchomienie testów
Wymaga JDK 21 lub nowszego oraz MongoDB dostępnej na porcie `27017`:
```bash
./gradlew test
```
