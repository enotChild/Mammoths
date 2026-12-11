# TerrainType

## Účel

Vymenúva typy terénu a spája každý typ s farbou a príznakom „toto je pevnina“. Oddeľuje pravidlá (dá sa ísť?) od konkrétnych buniek.

## Miesto v architektúre

Používa sa v `Cell` (drží typ), `MapLoader` (nastavuje `LAND`), `Climate` (nastavuje `DEGRADED_LAND`), `Mammoth` (smrť na degradovanej zemi), `World` (výber pevniny).

## Hodnoty

| Hodnota | Pevnina | Farba (RGB) | V NetLogo | Význam |
|---|---|---|---|---|
| `OCEAN` | nie | (50, 92, 168) | blue | Voda, tvory neprechádzajú |
| `LAND` | áno | (89, 176, 60) | green | Obyčajná pevnina |
| `DEGRADED_LAND` | áno | (188, 223, 177) | green + 3 | Pevnina postihnutá klimatickou zmenou |

Prechod je možný iba `LAND → DEGRADED_LAND` (robí to `Climate`).

## Stav

`color` a `land` — nemenné vlastnosti hodnoty.

## Metódy

- `getColor()` — základná farba typu.
- `isLand()` — `true` pre `LAND` a `DEGRADED_LAND`.
- `randomOceanColor()` (static) — farba vody s miernym náhodným stmavením. Multiplikátor `1 - 0.2·(0.25 + random-float 0.25)` leží v rozsahu od 0.9 do 0.95. Každá zložka RGB sa ním vynásobí. Analóg NetLogo `blue - 0.25 - random-float 0.25`.

## Obmedzenia

Degradovaná pevnina je stále priechodná, ovplyvňuje iba úmrtnosť mamutov.
