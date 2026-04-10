## Uruchomienie

### 1. Cosmos DB Emulator

Uruchom emulator (Docker) i skonfiguruj SSL truststore:

```bash
./dev-cosmos.sh
```

Skrypt wypisze gotową komendę do uruchomienia backendu ze zmiennymi środowiskowymi.

### 2. Backend (Spring Boot, port 8080)

Wymagania: Java 21, Docker (emulator Cosmos DB).

```bash
AZURE_COSMOS_URI='https://localhost:8081/' \
AZURE_COSMOS_KEY='C2y6yDjf5/R+ob0N8A7Cgv30VRDJIWEHLM+4QDU5DE2nQ9nDuVTqobD4b8mGGyPMbIZnqyMsEcaGQy67XIw/Jw==' \
AZURE_COSMOS_DATABASE='notifier' \
./gradlew :backend:bootRun
```

### 3. Frontend (Vite + Lit, port 5173)

```bash
cd frontend
yarn install
yarn dev
```

Aplikacja frontendowa dostępna pod `http://localhost:5173`.  
Backend API dostępne pod `http://localhost:8080`.

---

## Wymagania

Napisz aplikację pozwalającą na definiowanie treści, odbiorców oraz reguł wysyłki komunikatów
mailowych w zależności od wartości przesyłanego do aplikacji "sygnału", informującego o nowej
cenie metalu szlachetnego.

Aplikacja dostanie informację o nowym kursie przez wywołanie API restowego metodą POST z body
w formacie JSON o strukturze takiej jak w poniższym przykładzie.

```http request
POST /api/new-price

{
  "itemType": "gold",
  "price": "32323.32"
}
```

`itemType` może przyjąć jedną z trzech wartości `gold`, `silver`, `platinum`

`price` to cena w USD (dwa miejsca po przecinku) - zauważ, że w body cena zapisana jest jako string
reprezentujący wartość liczbową ceny

W momencie odebrania przez aplikację "sygnału" o nowej cenie, część backendowa aplikacji
sprawdza czy dane wartości pasują do któregoś zbioru reguł wyzwalających wysłanie powiadomienia
mailowego i jeśli taki zbiór istnieje to wysyłają takie powiadomienia zgodnie z szablonami
wiadomości konfigurowanymi wcześniej przez użytkownika aplikacji.

Szablony wiadomości i reguły mówiące o tym, kiedy i do kogo dany typ wiadomości powinien być
wysłany, konfigurować można z poziomu części front-endowej aplikacji, za pomocą formatki, o
layoucie typu „list-details” podobnym jak poniżej.

![](01.png)

## Reguły

Reguły to nic innego jak pary operator - operand, gdzie zbiór operatorów to:

`Item is`

`Item is not`

`Price is equal to`

`Price is greater than or equal to`

`Price is greater than`

`Price is less than`

`Price is less than or equal to`

Operatory `Item is`, oraz `Item is not`, jako operand mogą przyjąć wartości: `gold`, `silver` lub `platinum`

Reszta operatorów (zaczynających się od "Price is...") przyjmuje jako operand wartość liczbową z
dwoma miejscami po przecinku.

Lista reguł działa na zasadzie koniunkcji, czyli wszystkie warunki muszą być spełnione, aby dla danego
"sygnału" wysłać daną notyfikację.

## Przykład

Aplikacja dostaje request jak niżej

```json
{
  "itemType": "silver",
  "price": "56.54"
}
```

Zakładając, że w aplikacji istnieją 2 szablony powiadomień, które spełniają kryterium wysyłki dla
metalu 'silver' w cenie '56.54':

### 1. „Srebro niebezpiecznie tanie!”

![](02.png)

### 2. „Srebro rekordowe tanie od roku”

![](03.png)

### Rezultat

W efekcie aplikacja powinna wysłać 4 wiadomość mail:

```
Odbiorca: janina@gdziestam.com
Tytuł : „Srebro rekordowo tanie od roku”
Treść: „Srebro najtańsze od roku!”

Odbiorca: grazyna@gdziestam.com
Tytuł : „Srebro rekordowo tanie od roku”
Treść: „Srebro najtańsze od roku!”

Odbiorca: ktos@gdziestam.com
Tytuł : „Srebro niebezpiecznie tanie!”
Treść: „Uwaga! Srebro bardzo tanie!

Odbiorca: nikt@gdziestam.com
Tytuł : „Srebro niebezpiecznie tanie!”
Treść: „Uwaga! Srebro bardzo tanie!
```

## Uproszczenia

- Nie musisz implementować samego wysyłania maila, wystarczy zaślepiona funkcjonalność objawiająca się tym, że w konsoli części backendowej aplikacji zalogują się informacje wysyłki (Odbiorca Tytuł Treść).
- Do zapisu i odczytu danych (szablonów i reguł) możesz użyć dowolnego opensourcowego systemu storagowego (może to być baza danych SQLowa, nosqlowa, jakiś prosty key-value storage, musi jednak umożliwiać działanie
  funkcjonalności z treści zadania i nie może być to zapis tylko in-memory.
- Sam wygląd aplikacji w treści zadania jest poglądowy - istotna jest funkcjonalność. Do wykonania części frontendowej użyj biblioteki Lit (https://lit.dev) i języka Javascript.
