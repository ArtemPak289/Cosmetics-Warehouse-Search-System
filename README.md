# Cosmetics Warehouse Search System

A layered browser and console application in Java 21 for browsing, sorting, searching, and analyzing a cosmetics warehouse inventory stored in CSV/text files.

**Author:** Artyom Pak
**Version:** 1.0.0

## Browser catalog

With Java 21 and Maven, run these commands from the repository root.

```sh
mvn package
java -cp target/cosmetics-warehouse-search-system-1.0.0.jar com.cosmetics.warehouse.startup.WarehouseWeb
```

Open http://127.0.0.1:4090/ to search by SKU, product name, brand or attributes, filter by stock and category, and inspect individual products. Low stock means 1–19 units. The summary covers the whole warehouse. The illustrations indicate categories. The server binds to loopback and reads a snapshot on startup. Restart it after changing a file.

You can append a port and a unified CSV path, for example `4091 src/main/resources/inventory.csv`. The executable JAR still launches the console.

## Overview

The application loads cosmetic products across four categories — **Skincare**, **Makeup**, **Fragrance**, and **Haircare** — and provides an interactive command-line interface with aligned Unicode tables, centered headers, multi-criteria filtering, sorting, and inventory statistics.

No external runtime dependencies or containers are required; only Java 21 and Maven are needed to build, test, and run the project.

## Features

- **Full Inventory Listing & Sorting** — View all products in a 100-column aligned table, sorted by ID, name, price, quantity, total stock value, category, or brand.
- **Targeted Lookup** — Find products by ID (`FIND_BY_ID`) or filter by category (`FIND_BY_CATEGORY`).
- **Flexible Multi-Criteria Search** — Combine general filters (`name`, `brand`, `country`, `minPrice`/`maxPrice`, `minQuantity`/`maxQuantity`, `minVolume`/`maxVolume`) with category-specific parameters (`skinType`, `minSpf`/`maxSpf`, `area`, `shade`, `waterproof`, `fragranceType`, `scent`, `hairType`, `sulfateFree`). Supports quoted multi-word values (e.g., `shade="Ruby Woo"`).
- **Warehouse Statistics** — Displays distinct product count, total units in stock, and total inventory value formatted in USD.
- **Interactive Prompts** — Entering a command name without arguments (e.g., `SORT`, `SEARCH`, `FIND_BY_ID`, `FIND_BY_CATEGORY`) prompts you for its parameters.
- **Custom Inventory Files** — Optionally pass a path to your own CSV/text inventory file as a CLI argument.
- **Graceful Validation & Errors** — Rejects invalid numbers (`NaN`, `Infinity`), inverted ranges, unknown enum values, and conflicting category parameters with clear `ERROR:` messages.

## Project Architecture

The codebase follows a strict layered MVC architecture with immutable domain entities:

```text
.
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/cosmetics/warehouse/
│   │   │   ├── startup/      # Entry point (Main) and layer wiring (WarehouseInitializer)
│   │   │   ├── view/         # Console UI loop (ConsoleView, ViewFactory)
│   │   │   ├── controller/   # Front controller (CosmeticController) & command pattern handlers
│   │   │   │   └── command/  # Command implementations, CommandProvider, CommandResponseFormatter
│   │   │   ├── service/      # Business logic, validation, SortOrder, inventory totals
│   │   │   ├── dao/          # Generic DAO contract, FileCosmeticProductDao, DaoFactory
│   │   │   │   └── source/   # Polymorphic CSV/text readers (Composite + 4 category sources)
│   │   │   ├── criteria/     # Composable Search Criteria (And/Or/Not, Range, Volumetric, category-specific)
│   │   │   └── model/        # Immutable Serializable entities (CosmeticProduct hierarchy, Brand, StockInfo)
│   │   └── resources/        # Default CSV datasets (inventory, skincare, makeup, fragrance, haircare)
│   └── test/
│       ├── java/com/cosmetics/warehouse/   # JUnit 5 unit and integration tests (mirrors main)
│       └── resources/                      # Test CSV/text fixtures
└── README.md
```

Default classpath data files live in `src/main/resources/`:
- `inventory.csv` — Unified inventory loaded by default (12 sample products across all 4 categories)
- `skincare.csv`, `makeup.csv`, `fragrance.csv`, `haircare.csv` — Category-specific datasets

## Requirements

- **Java:** JDK 21+
- **Build tool:** Apache Maven 3.8+
- **Test dependency:** JUnit Jupiter 5.10.2 (test scope only)

## Build, Test, and Run

Run all tests and build the executable JAR:

```bash
mvn clean package
```

Launch the console application with the built-in inventory:

```bash
java -jar target/cosmetics-warehouse-search-system-1.0.0.jar
```

Or pass a custom inventory file path:

```bash
java -jar target/cosmetics-warehouse-search-system-1.0.0.jar path/to/your_inventory.csv
```

Run tests only:

```bash
mvn test
```

## Available Commands

Commands are case-insensitive and support multiple whitespace separators (spaces or tabs).

| Command | Aliases | Description |
| :--- | :--- | :--- |
| `HELP` | — | Display available commands, sort orders, and aliases |
| `INFO` | — | Display application title, version, date, and author |
| `LIST_ALL` | `FIND_ALL`, `ALL`, `LIST` | List all products in the warehouse |
| `SORT <ORDER>` | — | List all products sorted by the given order |
| `FIND_BY_ID <ID>` | `FIND_ID` | Find a product by its unique ID (case-insensitive) |
| `FIND_BY_CATEGORY <CATEGORY>` | `FIND_CATEGORY`, `CATEGORY` | Filter products by category (`SKINCARE`, `MAKEUP`, `FRAGRANCE`, `HAIRCARE`) |
| `SEARCH <key=value ...>` | — | Search products using one or more `key=value` criteria |
| `STATS` | — | Display distinct product count, total units, and total inventory value |
| `EXIT` | `QUIT` | Exit the application |

### Sort Orders

Full orders: `ID_ASC`, `ID_DESC`, `NAME_ASC`, `NAME_DESC`, `PRICE_ASC`, `PRICE_DESC`, `QUANTITY_ASC`, `QUANTITY_DESC`, `TOTAL_COST_DESC`, `CATEGORY_ASC`, `BRAND_ASC`.

Shorthand aliases: `ID`, `NAME`, `PRICE`, `QUANTITY` (`QTY`), `TOTAL` (`TOTAL_COST`), `CATEGORY`, `BRAND`.

### Search Parameters

| Scope | Parameters |
| :--- | :--- |
| **Common** | `id`, `name` (`nameQuery`), `brand` (`brandName`), `country` (`brandCountry`), `category`, `minPrice`, `maxPrice`, `minQuantity` (`minQty`), `maxQuantity` (`maxQty`) |
| **Volumetric** | `minVolume` (`minVolumeMl`), `maxVolume` (`maxVolumeMl`) — applies to Skincare, Fragrance, and Haircare |
| **Skincare** | `skinType` (`ALL`, `DRY`, `OILY`, `COMBINATION`, `SENSITIVE`, `NORMAL`), `minSpf`, `maxSpf` |
| **Makeup** | `area` / `applicationArea` (`FACE`, `EYES`, `LIPS`, `NAILS`), `shade`, `waterproof` (`true`/`false`) |
| **Fragrance** | `fragranceType` (`PARFUM`, `EAU_DE_PARFUM`, `EAU_DE_TOILETTE`, `EAU_DE_COLOGNE`), `scent` (`scentFamily`) |
| **Haircare** | `hairType` (`ALL`, `NORMAL`, `DRY`, `OILY`, `DAMAGED`, `CURLY`), `sulfateFree` (`true`/`false`) |

Category-specific parameters from different categories cannot be mixed in a single `SEARCH` command, and must match `category=...` when specified.

### Example Queries

```text
warehouse> LIST_ALL
warehouse> SORT PRICE_DESC
warehouse> FIND_BY_ID SK-001
warehouse> FIND_BY_CATEGORY FRAGRANCE
warehouse> SEARCH category=SKINCARE country=France minSpf=30
warehouse> SEARCH category=MAKEUP area=LIPS shade="Ruby Woo" waterproof=true
warehouse> SEARCH fragranceType=EAU_DE_PARFUM scent="Woody Aromatic" minVolume=50
warehouse> SEARCH minVolume=250 maxPrice=40
warehouse> STATS
warehouse> EXIT
```

## Custom Inventory File Format

Custom files passed on startup may use either `,` or `;` as a delimiter. Lines starting with `#`, `//`, blank lines, and header rows starting with `Category` or `ID` are ignored.

Each row must contain 10 columns starting with the category name:

```csv
Category,ID,Name,Brand,Country,Price,Quantity,Specific1,Specific2,Specific3
SKINCARE,SK-001,Hydrating Facial Cleanser,CeraVe,USA,14.99,45,DRY,473,0
MAKEUP,MK-001,Retro Matte Lipstick,M.A.C,Canada,23.00,60,LIPS,Ruby Woo,true
FRAGRANCE,FR-001,Sauvage Eau de Parfum,Dior,France,145.00,15,EAU_DE_PARFUM,Woody Aromatic,100
HAIRCARE,HC-001,No. 4 Bond Maintenance Shampoo,Olaplex,USA,30.00,35,DAMAGED,250,true
```

Category-specific columns (`Specific1`, `Specific2`, `Specific3`):
- **SKINCARE:** `SkinType`, `VolumeMl`, `SPF`
- **MAKEUP:** `ApplicationArea`, `Shade`, `Waterproof`
- **FRAGRANCE:** `FragranceType`, `ScentFamily`, `VolumeMl`
- **HAIRCARE:** `HairType`, `VolumeMl`, `SulfateFree`

## Sample Console Output

```text
╔══════════════════════════════════════════════════════════════════════════════════════════════════╗
║                                                                                                  ║
║                                COSMETICS WAREHOUSE SEARCH SYSTEM                                 ║
║                                                                                                  ║
║                          Application: Cosmetics Warehouse Search System                          ║
║                                          Version: 1.0.0                                          ║
║                                       Created: 2026-10-01                                        ║
║                                      Developer: Artyom Pak                                       ║
║                                                                                                  ║
╚══════════════════════════════════════════════════════════════════════════════════════════════════╝

warehouse> FIND_BY_ID SK-002
Found 1 product(s):
┌────┬──────────┬────────┬────────────────────────────────────────────────┬────────┬─────┬─────────┐
│  # │ Category │ ID     │ Product                                        │  Price │ Qty │   Total │
├────┼──────────┼────────┼────────────────────────────────────────────────┼────────┼─────┼─────────┤
│  1 │ Skincare │ SK-002 │ Anthelios Mineral Sunscreen                    │ $24.50 │  30 │ $735.00 │
│    │          │        │ └─ La Roche-Posay (France) · Skin: SENSITIVE · 50 ml · SPF: 50          │
└────┴──────────┴────────┴─────────────────────────────────────────────────────────────────────────┘

warehouse> STATS
┌──────────────────────────────────────────────────────────────────────────────────────────────────┐
│                                      Warehouse Statistics:                                       │
├──────────────────────────────────────────────────────────────────────────────────────────────────┤
│                                Distinct Products: 12                                             │
│                                Total Units in Stock: 462                                         │
│                                Total Inventory Value: $14,118.55                                 │
└──────────────────────────────────────────────────────────────────────────────────────────────────┘
```
