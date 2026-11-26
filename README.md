# Beer Club

Beer Club to aplikacja klubu piwnego. Klient przegląda katalog piw, składa zamówienia, zbiera punkty i wymienia je na kupony. Administrator zarządza katalogiem oraz kuponami. Aplikacja ma interfejs Vaadin, backend Spring Boot i bazę MongoDB.

## Zaliczenie i wymagania projektu

| Wymaganie obowiązkowe | Co jest w projekcie |
|---|---|
| Architektura klient–serwer | Vaadin jako UI, Spring Boot jako backend |
| Trwałe dane i CRUD | MongoDB; operacje na użytkownikach i piwach, obsługa zamówień i kuponów |
| Logowanie i role | Rejestracja, logowanie JWT, Spring Security, role klienta i administratora |
| Import i eksport | JSON: piwa, użytkownicy, zamówienia, kupony i historia punktów |
| Testy | Testy jednostkowe usług oraz testy integracyjne kontrolerów |
| Dokumentacja | Ten README oraz OpenAPI generowane z kodu |

Git i Docker są używane. Harmonogram w Jira/Asana/Trello jest opcjonalny i nie jest częścią projektu.

## Podział pracy

Podział poniżej opisuje odpowiedzialność za moduły i pliki w projekcie. Wspólna klasa `DataImportExportController` jest dzielona według rodzaju danych.

| Osoba | Moduł i główne klasy | Interfejs Vaadin | Testy |
|---|---|---|---|
| **Osoba 1** | Użytkownicy: `User`, `Role`, `UserRepository`, `UserService`, `UserRestController`. Logowanie: `AuthController`, klasy DTO `LoginRequest`, `RegisterRequest`, `AuthResponse`; pakiet `security` (`SecurityConfig`, `JwtUtils`, `AuthTokenFilter`, `UserDetailsServiceImpl`). Piwa: `Beer`, `BeerRepository`, `BeerService`, `BeerController`. Import/eksport profili i piw: metody users/beers w `DataImportExportController`. | `LoginView`, `RegisterView`, `ProfileView`, `BeersView`; część piw/importu w `AdminView`. | Jednostkowe: `UserServiceTest`, `BeerServiceTest`. Integracyjne/API: `AuthControllerTest`, `BeerSecurityTest`; użytkownicy/piwa: odpowiednie przypadki w `DataImportExportControllerTest`. |
| **Osoba 2** | Zamówienia: `Order`, `OrderItem`, `OrderStatus`, `OrderRepository`, `OrderItemRepository`, `OrderService`, `OrderServiceImpl`, `OrderController`. Punkty: `PointTransaction`, `PointTransactionType`, `LoyaltyService`, `LoyaltyServiceImpl`, `LoyaltyController`. Kupony: `Coupon`, `CouponTemplate`, `CouponStatus`, ich repozytoria, `CouponService`, `CouponServiceImpl`, `CouponController`. Import/eksport zamówień, kuponów i punktów: odpowiednie metody w `DataImportExportController`. | `CartView`, `MyOrdersView`, `LoyaltyView`, `CouponsView`, `MyCouponsView`; część kuponów/importu w `AdminView`. | Jednostkowe: `OrderServiceTest`, `LoyaltyServiceTest`, `CouponServiceTest`. Integracyjne/API: `OrderControllerTest`, `LoyaltyControllerTest`, `CouponControllerTest`; odpowiednie przypadki w `DataImportExportControllerTest`. |
| **Wspólnie** | Integracja modułów, `OpenApiConfig`, `DataImportExportController`, `ApiClient`, konfiguracja Docker i README. | `MainLayout`, wspólna nawigacja i integracja widoków. | `BeerClubApplicationTests` oraz integracja całego zestawu testów. |

### Gałęzie Git

| Odpowiedzialność | Gałęzie modułów |
|---|---|
| Osoba 1 | `feature/auth`, `feature/beers`, `feature/beer-security-tests`, `feature/user-beer-security-tests` |
| Osoba 2 | `feature/orders`, `feature/loyalty`, `feature/coupons` |
| Integracja | `main`; `develop` jest dodatkową, nieaktualną gałęzią |

Moduły z wymienionych gałęzi zostały już włączone do `main`. Aktualne gałęzie funkcjonalne są starsze od `main`; przed dalszą pracą należy utworzyć nową gałąź od aktualnego `main` albo najpierw ją zaktualizować. Przykładowe nazwy nowych gałęzi: `feature/person1-user-beer`, `feature/person2-orders-coupons`.

## Role i konta demonstracyjne

- **Klient (`ROLE_CLIENT`)**: katalog, koszyk, zamówienia, punkty i kupony.
- **Administrator (`ROLE_ADMIN`)**: panel zarządzania piwami i kuponami oraz import/eksport danych.

Publiczna rejestracja tworzy konto klienta. Nie ma osobnego ekranu ani przepływu pracy dla pracownika. W bazie zachowano testowe konto `bartender` z rolą `ROLE_EMPLOYEE`, ale nie opisujemy go jako działającej funkcji aplikacji.

Na pustej bazie automatycznie tworzone są konta:

| Login | Hasło | Rola w aplikacji | Punkty |
|---|---|---|---:|
| `admin` | `admin123` | Administrator | 0 |
| `anna` | `anna123` | Klient | 120 |

Hasła w bazie są przechowywane jako skróty BCrypt.

## Uruchomienie

Wymagany jest Docker Desktop z Docker Compose. Java nie musi być zainstalowana lokalnie — obraz backendu budowany jest na JDK 21.

```bash
git clone https://github.com/zlatkeus/beer-club.git
cd beer-club
docker compose up --build -d
```

- Aplikacja: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>
- MongoDB z hosta: port `27018`

```bash
docker compose logs -f backend  # logi aplikacji
docker compose down            # zatrzymanie; dane zostają w wolumenie
```

`docker compose down -v` usuwa także bazę i jej dane demonstracyjne.

## REST API i OpenAPI

OpenAPI nie jest osobnym YAML-em w repozytorium. Springdoc generuje specyfikację z kontrolerów i ich adnotacji `@Operation` przy uruchomieniu aplikacji. JSON jest dostępny pod `/v3/api-docs`, interaktywny opis — w Swagger UI. Logowanie zwraca JWT; dla endpointów wymagających uwierzytelnienia token można wprowadzić przyciskiem **Authorize** jako Bearer token.

| Metoda i endpoint | Opis | Dostęp według obecnego `SecurityConfig` |
|---|---|---|
| `POST /api/auth/register` | Rejestracja klienta | Publiczny |
| `POST /api/auth/login` | Logowanie, zwraca JWT | Publiczny |
| `GET /api/users/me` | Profil zalogowanego użytkownika | Uwierzytelniony |
| `GET /api/beers?availableOnly=true` | Lista piw, opcjonalnie tylko dostępne | Publiczny |
| `GET /api/beers/{id}` | Szczegóły piwa | Publiczny |
| `POST /api/admin/beers` | Dodanie piwa | Administrator |
| `PUT /api/admin/beers/{id}` | Edycja piwa | Administrator |
| `DELETE /api/admin/beers/{id}` | Usunięcie piwa | Administrator |
| `GET /api/admin/users` | Lista użytkowników | Administrator |
| `GET /api/admin/users/{id}` | Użytkownik po ID | Administrator |
| `POST /api/admin/users` | Dodanie użytkownika | Administrator |
| `PUT /api/admin/users/{id}` | Edycja użytkownika | Administrator |
| `DELETE /api/admin/users/{id}` | Usunięcie użytkownika | Administrator |
| `POST /api/orders` | Złożenie zamówienia | Obecnie publiczny |
| `GET /api/orders` | Lista zamówień; opcjonalny filtr `?status=` | Obecnie publiczny |
| `GET /api/orders/{id}` | Szczegóły zamówienia | Obecnie publiczny |
| `PATCH /api/orders/{id}/status` | Zmiana statusu zamówienia | Obecnie publiczny |
| `GET /api/points?email=` | Saldo punktów | Obecnie publiczny |
| `GET /api/points/history?email=` | Historia punktów | Obecnie publiczny |
| `POST /api/points/bonus` | Dodanie bonusowych punktów | Obecnie publiczny |
| `GET /api/coupons` | Dostępne szablony kuponów | Publiczny |
| `GET /api/coupons/my?email=` | Kupony klienta | Obecnie publiczny |
| `POST /api/coupons/redeem` | Wymiana punktów na kupon | Obecnie publiczny |
| `GET /api/admin/coupons` | Lista szablonów kuponów | Administrator |
| `POST /api/admin/coupons` | Dodanie szablonu kuponu | Administrator |
| `DELETE /api/admin/coupons/{id}` | Usunięcie szablonu kuponu | Administrator |

Kontrolery zamówień obsługują też alias `/api/v1/orders`; zamówienie można aktualizować przez `PATCH` lub `PUT /api/orders/{id}/status`.

### Import i eksport JSON (administrator)

Wszystkie poniższe endpointy wymagają `ROLE_ADMIN`; te same operacje są dostępne w panelu administratora. Eksport użytkowników nie zawiera haseł ani ich skrótów.

| Dane | Eksport | Import |
|---|---|---|
| Piwa | `GET /api/admin/data/beers/export` | `POST /api/admin/data/beers/import` |
| Użytkownicy | `GET /api/admin/data/users/export` | `POST /api/admin/data/users/import` |
| Zamówienia | `GET /api/admin/data/orders/export` | `POST /api/admin/data/orders/import` |
| Kupony i szablony | `GET /api/admin/data/coupons/export` | `POST /api/admin/data/coupons/import` |
| Historia punktów | `GET /api/admin/data/points/export` | `POST /api/admin/data/points/import` |

Przenosząc dane do pustej bazy, najpierw importuj użytkowników i piwa, a potem zamówienia, kupony oraz historię punktów. Nowy użytkownik wymaga hasła o długości co najmniej 8 znaków; przy aktualizacji istniejącego można pominąć hasło.

> **Ograniczenie bezpieczeństwa API:** obecny `SecurityConfig` oznacza ścieżki `/api/orders/**`, `/api/v1/**`, `/api/points/**` i `/api/coupons/**` jako publiczne. Zabezpieczenie działa dla panelu admina, endpointów `/api/admin/**` i zapisu katalogu piw. Pełne ograniczenie API zamówień, punktów i kuponów do zalogowanych użytkowników wymaga dalszej zmiany konfiguracji.

## Testy

- Testy jednostkowe usług: `src/test/java/pl/beerclub/beer_club/service` (`UserServiceTest`, `BeerServiceTest`, `OrderServiceTest`, `LoyaltyServiceTest`, `CouponServiceTest`).
- Testy integracyjne API: `src/test/java/pl/beerclub/beer_club/controller` (`AuthControllerTest`, `OrderControllerTest`, `LoyaltyControllerTest`, `CouponControllerTest`, `DataImportExportControllerTest`).
- Testy bezpieczeństwa: `src/test/java/pl/beerclub/beer_club/security/BeerSecurityTest`.

Uruchomienie na Windows/PowerShell (JDK 21 i MongoDB; przykład używa testowej bazy w Compose):

```powershell
docker compose up -d mongodb
$env:SPRING_MONGODB_URI = "mongodb://localhost:27018/beerclub_test_db"
$env:SPRING_DATA_MONGODB_URI = "mongodb://localhost:27018/beerclub_test_db"
.\gradlew.bat test
```

## Technologie

Java 21 · Spring Boot · Vaadin · Spring Security · JWT · MongoDB · Gradle · JUnit · Docker Compose
