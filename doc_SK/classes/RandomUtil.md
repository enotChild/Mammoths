# RandomUtil

## Účel

Spoločný zdroj náhodných čísel s názvami blízkymi NetLogo. Jeden generátor na celý model uľahčuje výmenu (napr. za generátor s fixným seedom pre reprodukovateľné behy).

## Miesto v architektúre

Utility trieda. Používa sa v `Creature`, `Human`, `Mammoth`, `Population`, `World`, `Climate`, `TerrainType`.

## Stav

`RND` — jediná inštancia `java.util.Random` (bez fixného seedu).

## Metódy

| Metóda | NetLogo | Výsledok |
|---|---|---|
| `nextInt(n)` | `random n` | Celé číslo od 0 do `n-1`. Pri `n <= 0` vráti 0 namiesto výnimky |
| `nextFloat(x)` | `random-float x` | Desatinné číslo z `[0, x)` |
| `oneOf(list)` | `one-of` | Náhodný prvok zoznamu |
| `getRandom()` | — | Samotný `Random`, potrebný pre `Collections.shuffle` |

### Typické použitie

Kontrola šance v percentách: `RandomUtil.nextFloat(100) < chance`. Pre celočíselné šance sa používa `nextInt(100) < chance`.

## Obmedzenia

- `oneOf` s prázdnym zoznamom vyvolá `IllegalArgumentException`. Volajúci kód musí zoznam skontrolovať.
- `Random` nie je thread-safe z hľadiska reprodukovateľnosti, ale model beží v jednom vlákne (EDT).
