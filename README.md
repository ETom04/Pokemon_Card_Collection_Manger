# Pokémon Card Collection Manager

A Java command-line application for tracking, searching, and valuing a Pokémon
card collection. The collection is saved to text files and reloaded on startup.
Prices can optionally be refreshed from the pokemontcg.io API; every other
feature works fully offline.

**Author:** Ethan Tomlinson | **Course:** CS121

## Problem
Collectors lose track of which cards they own, what they are worth, and which
binder holds which card. This program replaces notepads and memory with a
structured system that also reports total value and profit/loss.

## Users and Use Cases
Single user (a card collector). There is no login system, so no admin
credentials are needed.

| Use case | Menu | Description |
|---|---|---|
| Add a card | 1 | Choose type (Pokémon/Trainer/Energy), enter details |
| Remove a card | 2 | Find by name, ID or card number; confirm; removed (also from binders) |
| Search | 3 | Case-insensitive match on name or set |
| Sort / List | 4 | Sort by name, value (highest first) or rarity (rarest first) |
| Update value | 5 | Manually change a card's market value |
| Manage binders | 6 | Create binders, add/remove/view cards |
| Report | 7 | Total cards, total value, total spent, profit/loss |
| Save & exit | 8 | Writes `data/collection.txt` and `data/binders.txt` |
| Refresh prices | 9 | Optional: pull market prices from pokemontcg.io |

## OOP Design (see `docs/uml.png`)
- **Inheritance:** abstract `Card` is extended by `PokemonCard`, `TrainerCard`, `EnergyCard`.
- **Polymorphism:** `displayInfo()`, `getCardType()` and `extraFields()` are abstract in
  `Card` and implemented per subclass, so `toFileLine()` and the menu code work on any
  `Card`. `PriceService` is an interface implemented by `PokemonTcgApiClient`.
- **Encapsulation:** all fields are private. `Collection` and `Binder` return
  unmodifiable lists, so outside code must go through `addCard` / `removeCard`,
  which enforce the rules (binder limits, no duplicates).
- **Aggregation:** `Collection` aggregates `Card`s and `Binder`s; a `Binder` holds
  references to cards that also live in the `Collection`.

## Data Structures
`ArrayList<Card>` in `Collection` and in each `Binder`; `ArrayList<Binder>` in
`Collection`. Sorting uses `Comparator` classes (`ByName`, `ByValue`, `ByRarity`) with `Collections.sort`.

## File Formats (fields separated by `|`)
- `collection.txt`: `type|id|name|set|number|rarity|condition|paid|value|extra fields...`
  (extra fields: Pokémon = type, hp, stage; Trainer = trainer type; Energy = energy type, basic)
- `binders.txt`: `B|name|pageLimit` defines a binder; `C|name|cardId` places a card in it.

## Algorithm Summary
- **Save:** write one line per card using `Card.toFileLine()` (polymorphic), then binders.
- **Load:** read each line; the first field selects which subclass to construct.
  Bad lines are reported and skipped. Binders load second so each `C` line can find its card.
  The next card ID continues after the highest loaded ID.
- **Search:** linear scan; case-insensitive `contains` on name or set.
- **Find (remove/update/binder):** linear scan matching ID, exact name or card number;
  if several match, the user picks by ID.
- **Sort:** copy the list, then `Collections.sort` with a `Comparator`. Rarity uses a
  fixed order list (common < ... < hyper rare); unknown rarities sort last.
- **Estimated value:** market value × condition multiplier (M/NM 1.0, LP 0.85, MP 0.70, HP 0.50),
  because market prices are for Near Mint cards.
- **Report:** one pass summing estimated value and purchase price; profit = value − spent.
- **Binder add:** rejected if the binder is full (pages × 9) or already holds the card.
- **Remove card:** removed from every binder first, then from the collection.
- **Refresh prices:** for each card, send
  `GET https://api.pokemontcg.io/v2/cards?pageSize=1&q=name:"…" set.name:"…" number:N`,
  then use a regular expression to pull the first `"market"` price out of the `tcgplayer`
  part of the JSON reply. A failed or empty lookup skips that card and keeps its saved value. Without an API key requests are spaced ~2 s apart (30/min limit).

## Requirements
- Optional: `export POKEMONTCG_IO_API_KEY=yourkey` for higher API limits

## Build and Run
    make run      # compile and start
    make test     # run the unit tests
    make clean    # delete compiled files

## Online price refresh (optional)
Uses the free pokemontcg.io API. The API is scheduled to shut down on March 1, 2027
if the lookup fails or the API is offline, the card keeps its saved value. The price source is behind the `PriceService`
interface, so switching providers means writing one new class.

## Limitations
- Command line only; no GUI, images or multi-user support.
- API prices are Near Mint TCGplayer market prices, adjusted only by the condition multiplier.
- `|` is the file delimiter, so it is replaced with `/` in text you enter.

## UML

```mermaid
classDiagram
    class Card {
        <<abstract>>
        -int id
        -String name
        -String setName
        -String cardNumber
        -String rarity
        -String condition
        -double purchasePrice
        -double marketValue
        +displayInfo()* void
        +getEstimatedValue() double
        +toFileLine() String
    }

    class PokemonCard {
        -String pokemonType
        -int hp
        -String stage
        +displayInfo() void
    }

    class TrainerCard {
        -String trainerType
        +displayInfo() void
    }

    class EnergyCard {
        -String energyType
        -boolean basic
        +displayInfo() void
    }

    class Collection {
        -ArrayList~Card~ cards
        -ArrayList~Binder~ binders
        +addCard(Card c) void
        +removeCard(Card c) boolean
        +search(String query) List~Card~
        +sorted(Comparator order) List~Card~
        +report() Report
        +refreshPrices(PriceService service) int
    }

    class Binder {
        -String name
        -int pageLimit
        -ArrayList~Card~ cards
        +addCard(Card c) boolean
        +removeCard(Card c) boolean
    }

    class Report {
        -int totalCards
        -double totalValue
        -double totalSpent
        +getProfit() double
    }

    class FileManager {
        +save(Collection col) void
        +load() Collection
    }

    class PriceService {
        <<interface>>
        +fetchMarketPrice(Card card) double
    }

    class PokemonTcgApiClient {
        +fetchMarketPrice(Card card) double
    }

    Card <|-- PokemonCard
    Card <|-- TrainerCard
    Card <|-- EnergyCard
    Collection "1" o-- "0..*" Card
    Collection "1" o-- "0..*" Binder
    Binder "1" o-- "0..*" Card
    Collection ..> Report
    Collection ..> PriceService
    PriceService <|.. PokemonTcgApiClient
    FileManager ..> Collection
```

