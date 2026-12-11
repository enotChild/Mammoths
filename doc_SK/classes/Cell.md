# Cell

## Účel

Jedna bunka sveta (v NetLogo — patch). Drží typ terénu, farbu na vykreslenie a zoznam tvorov, ktoré na nej stoja. Zoznam tvorov v bunke umožňuje rýchlo nájsť susedov bez prechádzania všetkých tvorov sveta.

## Miesto v architektúre

- Vytvára sa a drží v `World`.
- `MapLoader` a `Climate` menia jej typ.
- `Population` / `World` pridávajú a odoberajú tvory.
- `WorldPanel` číta farbu.

## Stav

| Pole | Typ | Význam |
|---|---|---|
| `x`, `y` | int | Indexy bunky (nemenné) |
| `terrain` | `TerrainType` | Aktuálny typ terénu |
| `color` | `Color` | Farba na vykreslenie |
| `creatures` | `List<Creature>` | Tvory v bunke |

## Metódy

### Konštruktor `Cell(x, y)`

Vytvorí bunku-oceán bez tvorov.

### `setTerrain(terrain)`

Zmení typ a **resetuje farbu** na farbu typu. Pre `OCEAN` sa berie náhodný odtieň (`TerrainType.randomOceanColor()`), aby voda vyzerala nejednotne. Pre ostatné typy sa berie fixná farba.

### `setColor(color)`

Zmení iba farbu, typ ostáva. Momentálne sa v modeli nepoužíva, ponechané na zvýrazňovanie.

### `isLand()`

Vracia `terrain.isLand()`: `true` pre `LAND` a `DEGRADED_LAND`.

### `addCreature`, `removeCreature`

Pridajú a odstránia tvora zo zoznamu. `removeCreature` maže podľa `equals` (teda podľa referencie) iba prvý výskyt.

### `getCreatures()`

Vracia nemennú view živého zoznamu. Odráža neskoršie zmeny, preto sa nesmú pridávať ani odoberať tvory počas iterácie.

### `countOf(type)`

Spočíta tvory, ktorých trieda je **presne** `type` (`getClass() == type`). Podtriedy sa nezapočítavajú: pre `Mammoth.class` a `Human.class` je to presne to, čo treba.
