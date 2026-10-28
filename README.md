# Beer Club — System Zarządzania Klubem Piwnym

System służący do zarządzania klubem piwnym oraz jego programem lojalnościowym. Użytkownicy mogą przeglądać dostępne piwa, składać zamówienia oraz zbierać punkty piwne za dokonane zakupy. Zebrane punkty mogą następnie zostać wymienione na różnego rodzaju kupony (np. „2 piwa w cenie 1”, darmowe piwo lub zniżkę na wybrany produkt).

System obsługuje konta użytkowników, katalog piw, zamówienia, naliczanie i wykorzystanie punktów oraz katalog dostępnych kuponów.

---

## Skład grupy
- **Osoba 1** (Lead: Users, Security, Beer Catalog)
- **Osoba 2** (Lead: Orders, Loyalty, Coupons)

---

## Role w systemie
- **Klient** — przegląda ofertę piw, składa zamówienia, otrzymuje punkty za zakupy, sprawdza ich stan oraz wymienia je na kupony.
- **Pracownik** — obsługuje zamówienia, potwierdza ich realizację oraz może weryfikować i realizować kupony klientów.
- **Administrator** — zarządza użytkownikami, piwami, zamówieniami, punktami oraz kuponami.

---

## Logika biznesowa i przepływ procesu
```text
zamówienie → płatność / realizacja → naliczenie punktów → wymiana punktów → kupon → wykorzystanie kuponu
```
- **Naliczanie punktów:** 1 punkt za każde wydane 10 zł (np. zamówienie za 50 zł = 5 punktów piwnych). Punkty przyznawane są po zrealizowaniu zamówienia (`COMPLETED`).
- **Wymiana na kupony:** zebrane punkty można wymieniać na unikalne kupony (np. kupon „2 piwa w cenie 1” za 20 punktów). System generuje unikalny kod kuponu do wykorzystania przy kolejnych zamówieniach.
- **Statusy zamówień (Order Status):** `PLACED`, `IN_PROGRESS`, `READY`, `COMPLETED`, `CANCELLED`
- **Statusy kuponów (Coupon Status):** `ACTIVE`, `USED`, `EXPIRED`

---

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
  - Dokument `User` oraz enum `Role` (`CLIENT`, `EMPLOYEE`, `ADMIN`)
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
  - Walidacja, wymiana punktów i realizacja kuponów przez pracownika
- **Frontend (Vaadin):**
  - Koszyk zakupowy i składanie zamówień
  - Widok „Moje zamówienia” oraz panel zamówień pracownika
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

### Osoba 2
- `POST /api/orders` — utworzenie nowego zamówienia
- `GET /api/orders` — lista zamówień użytkownika
- `GET /api/orders/{id}` — szczegóły zamówienia
- `PUT /api/employee/orders/{id}/status` — zmiana statusu zamówienia (Pracownik)
- `GET /api/points` — aktualny stan punktów
- `GET /api/points/history` — historia naliczeń i wydatków punktów
- `GET /api/coupons` — katalog dostępnych kuponów do wymiany
- `POST /api/coupons/{couponId}/redeem` — wymiana punktów na kod kuponu
- `POST /api/employee/coupons/{code}/use` — realizacja kuponu klienta (Pracownik)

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
- **Backend:** Java 17, Spring Boot, Spring Data MongoDB, Spring Security, JWT
- **Baza danych:** MongoDB
- **Frontend:** Vaadin
- **API & Dokumentacja:** REST API + JSON, OpenAPI / Swagger
- **Testy:** JUnit, Spring Boot Test
- **DevOps:** Docker, Docker Compose, Git

---

## Uruchomienie projektu

### Wymagania wstępne
- Java JDK 17+
- Docker i Docker Compose (dla bazy MongoDB)

### Uruchomienie bazy MongoDB
```bash
docker run -d -p 27017:27017 --name beer-mongo mongo:latest
```
lub przez Docker Compose:
```bash
docker-compose up -d
```

### Budowanie i start aplikacji
```bash
./gradlew bootRun
```

### Dokumentacja Swagger UI
Po uruchomieniu aplikacji dokumentacja i testowanie endpointów dostępne są pod adresem:
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **Specyfikacja OpenAPI JSON:** http://localhost:8080/v3/api-docs

### Uruchomienie testów
```bash
./gradlew test
```
