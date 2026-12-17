# Simulation

## Účel

Samotný model: drží stav sveta a určuje, ako sa mení za jeden tik. Trieda nezávisí od rozhrania, takže model sa dá spúšťať a testovať aj bez okna.

## Miesto v architektúre

- Vytvára sa v `Main`, používajú ju `Window` a `WorldPanel`.
- Vlastní: `Parameters`, `World`, `Population`, `Climate`.
- Pri `setup()` volá `MapLoader`.
- Drží kruh objavenia ľudí (`SpawnArea`) a vybranú mapu; zoznam uložených máp dáva `MapLibrary`.

## Stav

| Pole | Typ | Význam |
|---|---|---|
| `WORLD_SIZE` | `static final int` | Strana sveta v bunkách, kľúč `world.size` (97) |
| `MAP` | `static final String` | Cesta k resource s mapou, `world.map` |
| `HUMAN_START_MAX_X` | `static final int` | Hranica oblasti pre predvolený kruh objavenia, `human.startMaxX` (10) |
| `MONTHS_PER_YEAR` | `static final int` | Mesiacov v roku, `months.perYear` (12) |
| `parameters` | `Parameters` | Slidery; vytvoria sa raz a prežijú `setup()` |
| `world`, `population`, `climate` | | Vytvárajú sa znova pri každom `setup()` |
| `maps` | `MapLibrary` | Priečinok máp nakreslených v editore (`map.dir`) |
| `mapName` | `String` | Meno vybranej mapy z priečinka; `null` znamená obrázok `americas.png`. Neukladá sa medzi spusteniami |
| `spawnArea` | `SpawnArea` | Kruh objavenia ľudí; prežije `setup()` |
| `ticks` | `int` | Počet vykonaných tikov od posledného `setup()` |

## Metódy

### `setup()`

**Čo robí.**

1. Vytvorí nový prázdny `World` veľkosti `WORLD_SIZE × WORLD_SIZE` (všetky bunky — oceán).
2. `MapLoader` premení časť buniek na pevninu: z obrázka alebo zo súboru `.map` vybranej mapy.
3. Ak kruh objavenia ešte neexistuje (prvé spustenie alebo po zmene mapy), vypočíta ho: `SpawnArea.fromLandUpTo(world, HUMAN_START_MAX_X)`.
4. Vytvorí prázdnu `Population`.
5. Rozmiestni `numberOfMammoths` mamutov po celej pevnine a `numberOfHumans` ľudí vnútri kruhu objavenia.
6. Vytvorí `Climate`.
7. Vynuluje `ticks`.

**Vedľajšie účinky.** Predchádzajúci stav sveta sa stratí. Grafy vo `Window` čistí samotné `Window`.

**Chyby.** `IllegalStateException`, ak mapa nie je nájdená alebo je nečitateľná, nie je na nej pevnina, alebo kruh objavenia nepokrýva pevninu.

**Poznámka.** Metóda je `final`, lebo sa volá z konštruktora.

### `go()`

**Čo robí.** Vykoná jeden tik v tomto poradí:

1. `climate.degradeLand()` — časť pevniny degraduje.
2. `population.stepMammoths()` — chodia mamuty.
3. `population.stepHumans()` — chodia ľudia.
4. `population.dieNaturally()` — kontroly prirodzenej smrti.
5. `population.ageAll()` — všetci o mesiac zostarnú.
6. `population.removeDead()` — mŕtvi sa odstránia zo zoznamu.
7. `ticks++`.

**Prečo záleží na poradí.** Degradácia ide pred ťahmi, preto mamut, ktorý vstúpi na degradovanú bunku, môže zahynúť v tom istom tiku. Smrť sa kontroluje pred starnutím, takže novorodenec neumrie od staroby.

### `useMap(name)`

Vyberie mapu z priečinka (`null` — predvolený obrázok); platí od nasledujúceho `setup()`.

Pre meno skontroluje, že mapa je čitateľná a je na nej pevnina. Ak nie, vyhodí `IllegalArgumentException` a nič sa nezmení. Po výbere sa kruh objavenia vynuluje a vypočíta sa nanovo pre novú pevninu.

### `setSpawnArea(area)`, `getSpawnArea()`

Nastaví a vracia kruh objavenia. Nový kruh platí od nasledujúceho `setup()`; `Window` ho volá hneď po uložení v editore.

### `getMapName()`, `getMapLibrary()`

Meno vybranej mapy a prístup k `MapLibrary`.

### `getYears()`

Vracia `ticks / MONTHS_PER_YEAR` (celočíselné delenie).

### Ostatné metódy

`getWorld()`, `getPopulation()`, `getParameters()`, `getTicks()` — prístup k stavu.
