# Beer Club

Prosta aplikacja klubu piwnego: klient przegląda piwa, składa zamówienia, zbiera punkty i wymienia je na kupony. Administrator zarządza katalogiem piw, kuponami i danymi aplikacji.

## Projekt zaliczeniowy

Warunkiem zaliczenia jest oddanie projektu i prezentacja działającej aplikacji. Projekt można wykonać samodzielnie lub w zespole 2–3 osób; w zespole trzeba jasno opisać podział zadań.

Do uzyskania pozytywnej oceny potrzebne są pozytywna ocena z zaliczenia i odpowiednia frekwencja. Dopuszczalne są 2 nieusprawiedliwione nieobecności; każda kolejna obniża ocenę końcową o 0,5. Usprawiedliwione nieobecności nie obniżają oceny.

### Wymagania i ich realizacja

| Wymaganie | Realizacja w projekcie |
|---|---|
| Aplikacja klient–serwer | Interfejs Vaadin, backend Spring Boot |
| Trwałe dane i CRUD | MongoDB; zarządzanie użytkownikami, piwami, zamówieniami i kuponami |
| Logowanie i role | Spring Security i JWT; role klienta, pracownika i administratora |
| Import i eksport | Pliki JSON: piwa, użytkownicy, zamówienia, kupony i historia punktów |
| Testy | Testy jednostkowe oraz integracyjne |
| Dokumentacja API | OpenAPI / Swagger UI |
| Dokumentacja projektu | Ten plik README.md |

Git i Docker są używane w projekcie. Harmonogram w Jira/Asana/Trello jest opcjonalny.

### Podział zadań

- **Osoba 1:** użytkownicy, rejestracja i logowanie, Spring Security, katalog piw, panel administratora, import/eksport piw i użytkowników.
- **Osoba 2:** zamówienia, punkty lojalnościowe, kupony, import/eksport tych danych.
- **Wspólnie:** integracja modułów, testy, dokumentacja i uruchamianie aplikacji.

## Role i konta demonstracyjne

- **Klient:** przegląda piwa, składa zamówienia, otrzymuje punkty i wymienia je na kupony.
- **Pracownik:** obsługuje zamówienia i sprawdza kupony.
- **Administrator:** zarządza piwami i kuponami.

Rejestracja tworzy konto klienta. Roli administratora ani pracownika nie wybiera się podczas rejestracji.

Na pustej bazie aplikacja tworzy konta demonstracyjne:

| Rola | Login | Hasło |
|---|---|---|
| Administrator | `admin` | `admin123` |
| Pracownik | `bartender` | `emp123` |
| Klient | `anna` | `anna123` |

Konto Anny ma 120 punktów, konto pracownika 50. Hasła są przechowywane w bazie w postaci skrótów BCrypt. Konta są dodawane automatycznie przy pierwszym uruchomieniu na pustej bazie.

## Uruchomienie przez Docker

Wymagany jest Docker Desktop z Docker Compose. Java na komputerze nie jest potrzebna — obraz aplikacji buduje się na JDK 21.

```bash
git clone https://github.com/zlatkeus/beer-club.git
cd beer-club
docker compose up --build -d
```

Aplikacja: <http://localhost:8080>

MongoDB jest dostępne z komputera na porcie `27018`. Dane są przechowywane w wolumenie `mongo-data` i pozostają po zatrzymaniu kontenerów.

```bash
docker compose logs -f backend  # logi aplikacji
docker compose down            # zatrzymanie kontenerów, dane zostają
```

Aby usunąć również bazę i konta demonstracyjne, użyj `docker compose down -v`. Przy następnym uruchomieniu baza zostanie utworzona od nowa.

## Import i eksport JSON

Administrator może pobierać i wgrywać pliki również w panelu administracyjnym. Import/eksport obejmuje:

- `beers.json` — katalog piw;
- `users.json` — profile, role i saldo punktów; eksport nie zawiera haseł;
- `orders.json` — zamówienia z pozycjami, ceną, statusem i danymi klienta;
- `coupons.json` — szablony kuponów i kupony klientów;
- `points.json` — historię naliczeń i wykorzystania punktów.

Wszystkie endpointy wymagają roli administratora. Dla każdego zasobu dostępne są `GET /api/admin/data/{zasób}/export` i `POST /api/admin/data/{zasób}/import`. Wartości `{zasób}`:

```text
beers, users, orders, coupons, points
```

Przy przenoszeniu bazy najpierw importuj użytkowników i piwa, a potem zamówienia, kupony i historię punktów. Nowy użytkownik w imporcie musi mieć hasło o długości co najmniej 8 znaków; dla istniejącego użytkownika można pominąć hasło, aby je zachować.

## REST API i testy

- **Swagger UI:** <http://localhost:8080/swagger-ui/index.html>
- **OpenAPI JSON:** <http://localhost:8080/v3/api-docs>

Testy są uruchamiane przez Gradle Wrapper. Wymagają JDK 21 i MongoDB. W PowerShell można użyć bazy testowej z Compose:

```powershell
docker compose up -d mongodb
$env:SPRING_MONGODB_URI = "mongodb://localhost:27018/beerclub_test_db"
$env:SPRING_DATA_MONGODB_URI = "mongodb://localhost:27018/beerclub_test_db"
.\gradlew.bat test
```

## Technologie

Java 21 · Spring Boot · Vaadin · Spring Security · JWT · MongoDB · Gradle · JUnit · Docker Compose
