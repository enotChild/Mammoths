# LandType

## Účel

Enum symbolov textového formátu mapy `.map`. Na jednom mieste drží, akým znakom sa zapisuje pevnina, oceán a komentár.

## Miesto v architektúre

Používa ho `LandMap` pri čítaní a zápise súboru. Nezamieňať s `TerrainType`: ten popisuje typ bunky v bežiacom modeli (vrátane degradovanej zeme), kým `LandType` obsahuje iba symboly súboru.

## Hodnoty

| Konštanta | Symbol (`name`) | Význam v súbore |
|---|---|---|
| `LAND` | `X` | Pevnina |
| `OCEAN` | `.` | Oceán |
| `COMMENTS` | `#` | Začiatok riadka-komentára |

Pole `name` je `char` so symbolom. Názov poľa sa zhoduje s metódou `name()` samotného enumu, ale sú to rôzne veci: `LandType.LAND.name` — symbol `'X'`, `LandType.LAND.name()` — reťazec `"LAND"`.

## Metódy

Predefinované je `toString()`: vracia názov konštanty (`"LAND"`), nie symbol. Preto sa na zápis do súboru musí použiť pole `name`, a nie pridávať konštantu do reťazca priamo: `sb.append(LandType.LAND)` zapíše slovo `LAND`.
