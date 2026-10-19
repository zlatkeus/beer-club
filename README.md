# Beer Club — System zarządzania klubem piwnym

System służący do zarządzania klubem piwnym oraz jego programem lojalnościowym. Użytkownicy mogą przeglądać dostępne piwa, składać zamówienia oraz zbierać punkty piwne za dokonane zakupy. Zebrane punkty mogą następnie zostać wymienione na różnego rodzaju kupony (np. „2 piwa w cenie 1”, darmowe piwo lub zniżkę na wybrany produkt).

## Skład grupy
- **Zavorui Oleksandr** – 101765
- **Voloshyn Maksym** – 101761

---

## Role w systemie
- **Klient** – przegląda ofertę piw, składa zamówienia, otrzymuje punkty za zakupy, sprawdza ich stan oraz wymienia je na kupony.
- **Pracownik** – obsługuje zamówienia, potwierdza ich realizację oraz może weryfikować i realizować kupony klientów.
- **Administrator** – zarządza użytkownikami, katalogiem piw, zamówieniami, punktami oraz kuponami.

## Funkcjonalności systemu
- Rejestracja i logowanie użytkowników (JWT, Spring Security)
- Obsługa profilu użytkownika
- Przeglądanie katalogu piw oraz zarządzanie ofertą (CRUD dla Administratora)
- Koszyk i składanie zamówień
- Obsługa statusów zamówienia: *złożone*, *w realizacji*, *gotowe*, *zrealizowane*
- System lojalnościowy (naliczanie punktów za zrealizowane zamówienia, np. 1 pkt za 10 zł)
- Katalog i wymiana punktów na unikalne kupony promocyjne
- Realizacja i weryfikacja kuponów przez pracownika

## Podział ról w zespole

| Obszar | Osoba 1 (Zavorui Oleksandr) | Osoba 2 (Voloshyn Maksym) |
|---|---|---|
| **Główne moduły** | Users, Security, Beer Catalog | Orders, Loyalty/Points, Coupons |
| **Backend** | Spring Boot, Spring Security, JWT, User entity, Role, Beer CRUD, walidacja | Order, OrderItem, logistyka koszyka, transakcje punktów, generowanie i obsługa kuponów |
| **Baza danych** | Konfiguracja DB, tabele/kolekcje User & Beer | Tabele/kolekcje Orders, Points, Coupons |
| **REST API** | Auth & Users endpoints, Beer catalog endpoints | Orders endpoints, Points endpoints, Coupons endpoints |
| **Testy** | Testy jednostkowe i integracyjne (Auth, Beer) | Testy jednostkowe i integracyjne (Order, Loyalty, Coupons) |
| **Dokumentacja & DevOps** | OpenAPI (Auth/Beer), Docker Backend | OpenAPI (Orders/Loyalty), Docker Compose, README |

---

## Stack technologiczny
- **Język:** Java 17
- **Framework:** Spring Boot 4
- **Baza danych:** MongoDB / MySQL + Spring Data
- **Bezpieczeństwo:** Spring Security + JWT
- **Komunikacja:** REST API + JSON
- **Dokumentacja API:** OpenAPI / Swagger
- **Narzędzie budowania:** Gradle (Wrapper)
- **Konteneryzacja:** Docker & Docker Compose

---

## Model gałęzi Git
Zgodnie z wymaganiami projektowymi:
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

## Uruchomienie aplikacji

### Wymagania wstępne
- Java JDK 17 lub nowszy

### Budowanie i uruchomienie
```bash
# Budowanie projektu
./gradlew build

# Uruchomienie aplikacji
./gradlew bootRun
```

### Uruchomienie testów
```bash
./gradlew test
```
