# Population

## Účel

Spravuje všetky tvory sveta: drží ich zoznam, rozmiestňuje ich na začiatku, určuje poradie ťahov a úmrtí, vedie počítadlá príčin úhynu mamutov (pre graf). Existuje preto, aby `Simulation` nemusela poznať detaily prechádzania tvorov.

## Miesto v architektúre

- Vytvára sa v `Simulation.setup()`.
- Drží `Creature`, tie ju používajú (`hatch`, počítadlá cez `getPopulation()`).
- Číta ju `Window` (počty, počítadlá) a `WorldPanel` (zoznam na vykreslenie).
- Používa `World` na umiestňovanie.

## Stav

| Pole | Význam |
|---|---|
| `world`, `parameters` | Svet a parametre |
| `creatures` | Všetky tvory (živé aj tie, čo zomreli v aktuálnom tiku) |
| `mammothsKilledByHumans` | Kumulatívny počet mamutov zabitých ľuďmi |
| `mammothsKilledByClimateChange` | Kumulatívny počet mamutov, čo zahynuli na degradovanej zemi |
| `MAMMOTH_START_AGE`, `HUMAN_START_AGE` | Horná hranica náhodného počiatočného veku (`*.startAgeMonths`) |
| `HUMAN_HEADING_SPREAD` | Rozptyl počiatočného smeru ľudí |

## Metódy

### Pridávanie

#### `add(creature)`

Pridá tvora do spoločného zoznamu a do bunky sveta. Používa sa pri rozmiestňovaní a pri narodení (`Creature.reproduce`). Novorodenec je v bunke hneď viditeľný (`density`, lov), ale v tomto tiku nechodí (pozri `stepAll`).

### Počiatočné rozmiestnenie

#### `spawnMammoths(count)`

Pre každého z `count` mamutov vyberie náhodnú bunku `LAND`, náhodný smer `0..359` a náhodný vek `0 .. startAge-1`.

#### `spawnHumans(count, area)`

Podobne, ale bunka sa vyberá náhodne z pevniny pokrytej kruhom `area` (`SpawnArea.landCells`). Voda vnútri kruhu sa preskakuje. Ak kruh nepokrýva pevninu, vyhodí `IllegalStateException`. Smer `-spread/2 + random(spread)` (okolo 0°, teda na sever; vzorec zodpovedá NetLogo `-5 + random 10`), vek `0 .. startAge-1`.

### Ťah tiku

#### `stepMammoths()`, `stepHumans()`

Volajú `stepAll` pre živé tvory druhu.

#### `stepAll(group)` (private)

1. Vezme kópiu zoznamu a zamieša ju (náhodné poradie, ako `ask` v NetLogo).
2. Pre každého tvora skontroluje, či ešte žije (mohol byť zabitý skôr v tom istom prechode), a zavolá `step()`.

Kópia je potrebná, lebo `step()` môže pridávať nové tvory; novorodenci sa do kópie nedostanú a v tomto tiku nechodia.

#### `dieNaturally()`

Pre ľudí, potom pre mamuty: zamieša kópiu a zavolá `dieNaturally()` u živých.

#### `ageAll()`

Zvýši vek každého tvora o 1 mesiac (metóda `Creature.ageOneMonth`).

#### `removeDead()`

Odstráni zo zoznamu tvory s `alive == false`. Z buniek už boli odstránené v `Creature.die()`.

### Dotazy

- `getMammoths()`, `getHumans()` — nové zoznamy živých tvorov druhu (metóda `living`).
- `getMammothCount()`, `getHumanCount()` — ich veľkosti. Volajú zostavenie zoznamu, takže bežia v O(N).
- `getCreatures()` — nemenná view všetkých tvorov (vrátane ešte neodstránených mŕtvych). Vykresľovanie mŕtvych preskakuje.
- `getMammothsKilledByHumans()`, `getMammothsKilledByClimateChange()`, `addKilledBy...()` — počítadlá.

## Obmedzenia

Medzi volaním `die()` a `removeDead()` mŕtvy tvor ostáva v zozname, preto sa všade, kde sa tvory prechádzajú, kontroluje `isAlive()` alebo sa používa `living`.
