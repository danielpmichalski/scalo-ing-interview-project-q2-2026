# CLAUDE.md — Metal Price Notifier

Przewodnik architektoniczny i instrukcje dla Claude Code.

---

## 1. Cel projektu

Aplikacja do zarządzania powiadomieniami e-mail wyzwalanymi sygnałami cenowymi metali szlachetnych (gold, silver, platinum). Użytkownik definiuje szablony powiadomień wraz z regułami (koniunkcja warunków), a backend
ocenia przychodzące sygnały cenowe i wysyła maile do skonfigurowanych odbiorców.

---

## 2. Struktura repozytoriów (Azure Repos / monorepo)

```
metal-price-notifier/
├── backend/                  # Spring Boot (Java 21)
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/notifier/
│   │       │   ├── api/              # REST controllers
│   │       │   ├── domain/           # encje, value objects
│   │       │   ├── service/          # logika biznesowa
│   │       │   ├── repository/       # Spring Data JPA
│   │       │   ├── mail/             # interfejs MailService + LoggingMailService
│   │       │   └── config/           # konfiguracja Spring (CORS, itp.)
│   │       └── resources/
│   │           └── application.yml
│   ├── pom.xml
│   └── Dockerfile
├── frontend/                 # Lit v3 + Vite + JavaScript
│   ├── src/
│   │   ├── components/       # Web Components (Lit v3, pliki *.js)
│   │   ├── services/         # API client (fetch wrapper, pliki *.js)
│   │   └── index.html
│   ├── package.json
│   ├── vite.config.js
│   └── Dockerfile
├── infra/                    # Azure Bicep / ARM templates
│   ├── main.bicep
│   └── parameters.json
├── azure-pipelines.yml       # CI/CD pipeline
└── CLAUDE.md                 # ten plik
```

---

## 3. Backend — Java 21 + Spring Boot 3.x

### 3.1 Technologie

| Technologia                  | Wersja / uwagi                                      |
|------------------------------|-----------------------------------------------------|
| Java                         | 21 (LTS)                                            |
| Spring Boot                  | 3.x                                                 |
| Spring Data for Azure Cosmos DB | persistence (`azure-spring-data-cosmos`)         |
| Azure Cosmos DB (NoSQL API)  | baza danych — trwały storage (wymóg z README)       |
| H2 (dev/lokalne testy)       | opcjonalnie, tylko in-memory na potrzeby unit testów |
| Lombok                       | boilerplate reduction                               |
| MapStruct                    | mapowanie DTO ↔ encje                               |
| Maven                        | build tool                                          |

### 3.2 Cosmos DB — uwagi

- Używamy **Azure Cosmos DB for NoSQL** (dawniej Core API) z SDK `azure-spring-data-cosmos`.
- `NotificationTemplate` to główny dokument (container `templates`). `Recipient` i `Rule` są zagnieżdżone jako listy wewnątrz dokumentu — brak osobnych containerów.
- Partition key: `/id`.
- Connection string pochodzi ze zmiennej środowiskowej `AZURE_COSMOS_URI` + `AZURE_COSMOS_KEY` + `AZURE_COSMOS_DATABASE`.
- Lokalnie można używać emulatora Cosmos DB (Docker) lub konta Azure.

### 3.3 Model domenowy

```
NotificationTemplate
  id: UUID
  name: String
  subject: String
  body: String                        -- może zawierać {{itemType}}, {{price}}
  recipients: List<Recipient>
  rules: List<Rule>
  active: boolean

Recipient
  id: UUID
  email: String
  template: NotificationTemplate (ManyToOne)

Rule
  id: UUID
  operator: RuleOperator (enum)
  operand: String
  template: NotificationTemplate (ManyToOne)

RuleOperator (enum)
  ITEM_IS
  ITEM_IS_NOT
  PRICE_EQUAL
  PRICE_GTE
  PRICE_GT
  PRICE_LTE
  PRICE_LT
```

### 3.3 REST API

#### Sygnał cenowy (zewnętrzny)

```
POST /api/new-price
Body: { "itemType": "gold|silver|platinum", "price": "12345.67" }
Response: 200 OK lub 400 Bad Request
```

#### CRUD szablonów powiadomień

```
GET    /api/templates              -- lista wszystkich szablonów
GET    /api/templates/{id}         -- szczegóły szablonu (z regułami i odbiorcami)
POST   /api/templates              -- utwórz szablon
PUT    /api/templates/{id}         -- aktualizuj szablon
DELETE /api/templates/{id}         -- usuń szablon
```

#### Reguły (operacje inline w ramach szablonu — PUT /api/templates/{id})

Reguły i odbiorcy są przesyłane jako zagnieżdżona lista w body szablonu. Brak oddzielnych endpointów CRUD dla reguł — cały szablon jest zastępowany atomowo.

### 3.4 Logika wyzwalania

Klasa `PriceSignalService`:

1. Parsuje `itemType` i `price` z DTO.
2. Pobiera wszystkie aktywne `NotificationTemplate`.
3. Dla każdego szablonu sprawdza wszystkie `Rule` — **koniunkcja** (wszystkie muszą być `true`).
4. Jeśli koniunkcja spełniona → wywołuje `MailService.send(template, signal)`.

Ewaluacja reguł (`RuleEvaluator`):

- `ITEM_IS` / `ITEM_IS_NOT` → porównanie stringa (case-insensitive)
- `PRICE_*` → parsowanie operandu jako `BigDecimal`, porównanie z ceną sygnału

### 3.5 Wysyłka e-mail — implementacja mockowa (tylko logi)

Wysyłka e-mail jest celowo **zamockowana** — brak zależności `spring-boot-starter-mail`, brak konfiguracji SMTP.

Interfejs `MailService` ma jedną metodę `send(NotificationTemplate template, PriceSignal signal)`. Jedyna implementacja — `LoggingMailService` — jedynie loguje zdarzenie przez SLF4J na poziomie `INFO`.

Format logu (jeden wpis na odbiorcę, zgodnie z README):

```
Odbiorca: <email>
Tytuł: <subject>
Treść: <body>
```

Podstawianie zmiennych szablonu (`{{itemType}}`, `{{price}}`) w `subject` i `body` odbywa się w `LoggingMailService` przed zalogowaniem — gotowe do podpięcia prawdziwego transportu w przyszłości.

Żadna inna zależność mailowa nie jest dodawana do `pom.xml`.

### 3.6 CORS

`CorsConfig` zezwala na origin frontendowej aplikacji (zmienna env `FRONTEND_URL`). W dev — `http://localhost:5173`.

---

## 4. Frontend — Lit v3 + Vite

### 4.1 Technologie

| Technologia               | Wersja / uwagi                                                                                           |
|---------------------------|----------------------------------------------------------------------------------------------------------|
| Lit                       | v3 (`lit@3`)                                                                                             |
| Vite                      | bundler + dev server                                                                                     |
| JavaScript                | **bez TypeScript** — wymóg z README                                                                      |
| Lion Web Components (ING) | bazowe UI components (`@lion/form-core`, `@lion/input`, `@lion/select`, `@lion/button`, `@lion/listbox`) |
| Vanilla Fetch             | komunikacja z backendem (brak Redux/MobX — mała aplikacja)                                               |

Lion (https://github.com/ing-bank/lion) dostarcza dostępne (a11y), białoetykietowe web components zbudowane na bazie Lit — idealny fundament dla formularzy i list bez narzucania stylów.

### 4.2 Struktura komponentów

```
<app-root>
  ├── <template-list>              -- lewa kolumna: lista szablonów
  │     └── <template-list-item>  -- pojedynczy wiersz listy
  └── <template-detail>           -- prawa kolumna: formularz szczegółów
        ├── <recipient-list>      -- zarządzanie odbiorcami
        │     └── <recipient-row>
        └── <rule-list>           -- zarządzanie regułami
              └── <rule-row>      -- operator + operand
```

Layout: CSS Grid (dwie kolumny) lub Flexbox — layout "list-details".

### 4.3 Komunikacja z backendem

Singleton serwis `TemplateApiService` (klasa TypeScript, nie web component):

- `fetchAll()` → `GET /api/templates`
- `fetchOne(id)` → `GET /api/templates/{id}`
- `create(dto)` → `POST /api/templates`
- `update(id, dto)` → `PUT /api/templates/{id}`
- `remove(id)` → `DELETE /api/templates/{id}`

URL backendu pochodzi ze zmiennej środowiskowej Vite: `import.meta.env.VITE_API_BASE_URL`.

### 4.4 UX formularza reguł

Każda reguła (`<rule-row>`) to:

1. `<lion-select>` z listą operatorów.
2. Dynamiczny operand:
    - Dla `ITEM_IS` / `ITEM_IS_NOT` → `<lion-select>` z opcjami `gold / silver / platinum`.
    - Dla `PRICE_*` → `<lion-input type="number" step="0.01">`.

Zmiana operatora powoduje reaktywną zmianę pola operandu (właściwość reaktywna Lit).

---

## 5. Deployment na Azure (Free Tier)

### 5.1 Usługi Azure (darmowe tier)

| Usługa                        | Wariant                  | Cel                                                      |
|-------------------------------|--------------------------|----------------------------------------------------------|
| Azure App Service             | **F1 Free**              | hosting backendu (Spring Boot JAR)                       |
| Azure Static Web Apps         | **Free**                 | hosting frontendu (pliki statyczne Vite build)           |
| Azure Cosmos DB               | **Free tier** (400 RU/s, 25 GB) | trwały storage — spełnia wymóg trwałości z README |
| Azure Repos                   | Free (do 5 użytkowników) | repozytorium kodu                                        |
| Azure Pipelines               | Free (1800 min/miesiąc)  | CI/CD                                                    |

> **Uwaga:** Azure App Service F1 ma ograniczenia: brak custom domain SSL, 60 min CPU/dzień, 1 GB RAM. Dla małego projektu wystarczy.

### 5.2 Strategia bazy danych

> **Wymóg z README:** storage **nie może być in-memory** — dane muszą być trwałe (przeżywać restart aplikacji).

Używamy **Azure Cosmos DB** (NoSQL API). Free tier konta Cosmos DB: 400 RU/s + 25 GB — wystarczy na ten projekt.

Lokalne testy deweloperskie: emulator Cosmos DB przez Docker (`mcr.microsoft.com/cosmosdb/linux/azure-cosmos-emulator`).

### 5.3 Zmienne środowiskowe (App Service → Configuration → App Settings)

```
AZURE_COSMOS_URI           (https://<account>.documents.azure.com:443/)
AZURE_COSMOS_KEY           (primary key konta Cosmos DB)
AZURE_COSMOS_DATABASE      (nazwa bazy, np. notifier)
FRONTEND_URL               (URL Static Web App dla CORS)
```

---

## 6. Azure Pipelines — CI/CD

Plik `azure-pipelines.yml` w korzeniu repo. Dwa stage:

### Stage 1: Build & Test

```
trigger: main

stages:
  - stage: Build
    jobs:
      - job: BuildBackend
        pool: ubuntu-latest
        steps:
          - Maven: mvn clean package -DskipTests=false
          - PublishArtifact: backend/target/*.jar → drop/backend

      - job: BuildFrontend
        pool: ubuntu-latest
        steps:
          - npm ci
          - npm run build        (vite build)
          - PublishArtifact: frontend/dist/ → drop/frontend
```

### Stage 2: Deploy

```
  - stage: Deploy
    dependsOn: Build
    jobs:
      - deployment: DeployBackend
        environment: production
        strategy:
          runOnce:
            deploy:
              steps:
                - AzureWebApp@1:
                    appName: metal-notifier-api
                    package: drop/backend/*.jar

      - deployment: DeployFrontend
        environment: production
        strategy:
          runOnce:
            deploy:
              steps:
                - AzureStaticWebApp@0:
                    app_location: drop/frontend
```

Service connection w Azure DevOps: `AzureRM` → subscription → resource group.

---

## 7. Dockerfile (backend)

```dockerfile
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/notifier-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Frontend jest serwowany jako pliki statyczne przez Azure Static Web Apps — nie wymaga Dockerfile.

---

## 8. Konwencje kodu

### Backend

- Pakiet główny: `com.example.notifier`
- Klasy kontrolerów: `*Controller` w pakiecie `api`
- DTO (record): `*Request`, `*Response`
- Encje: bez adnotacji `@JsonIgnore` — mapowanie przez MapStruct
- Wszystkie pola pieniężne jako `BigDecimal`
- Testy: JUnit 5 + Mockito; `@WebMvcTest` dla kontrolerów, `@DataJpaTest` dla repozytoriów

### Frontend

- Nazwy tagów: kebab-case z prefiksem `mpn-` (metal-price-notifier), np. `<mpn-template-list>`
- Każdy komponent w osobnym pliku `*.js` w `src/components/`
- Serwisy API w `src/services/`
- Styl: CSS custom properties (zmienne), brak zewnętrznego CSS framework — Lion zapewnia bazę
- Eventy między komponentami: CustomEvent z `bubbles: true, composed: true`

---

## 9. Kolejność implementacji (sugerowana)

1. **Backend szkielet** — Spring Boot init, encje, migracje (Flyway lub Liquibase), puste kontrolery
2. **Backend logika** — PriceSignalService, RuleEvaluator, LoggingMailService (mock logujący)
3. **Frontend szkielet** — Vite + Lit setup, `<mpn-app-root>`, layout list-details
4. **Frontend lista szablonów** — `<mpn-template-list>` + integracja z GET /api/templates
5. **Frontend formularz** — `<mpn-template-detail>` z regułami i odbiorcami
6. **Integracja end-to-end** — manualne testy, CORS
7. **Pipeline CI/CD** — `azure-pipelines.yml`, service connections
8. **Deploy na Azure** — App Service + Static Web Apps + zmienne środowiskowe

---

## 10. Przydatne komendy

```bash
# Backend
cd backend
mvn spring-boot:run                         # uruchom lokalnie (port 8080)
mvn test                                    # testy
mvn clean package                           # build JAR

# Frontend
cd frontend
npm install
npm run dev                                 # dev server (port 5173)
npm run build                               # produkcyjny build do dist/
npm run preview                             # podgląd buildu produkcyjnego
```

---

## 11. Zewnętrzne zasoby

- Lit v3 dokumentacja: https://lit.dev/docs/
- Lit codelab (the-lit-path): https://codelabs.developers.google.com/codelabs/the-lit-path
- Lion Web Components: https://github.com/ing-bank/lion | https://lion-web.netlify.app/
- Azure App Service Free Tier limity: https://azure.microsoft.com/pricing/details/app-service/
- Azure Static Web Apps: https://azure.microsoft.com/products/app-service/static
- Azure Pipelines YAML schema: https://learn.microsoft.com/azure/devops/pipelines/yaml-schema
- Azure Cosmos DB emulator (Docker): https://learn.microsoft.com/azure/cosmos-db/local-emulator
- Spring Data for Azure Cosmos DB: https://learn.microsoft.com/azure/cosmos-db/nosql/sdk-java-spring-data-v3