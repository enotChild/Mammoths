# Simulation

## Účel

Samotný model: drží stav sveta a určuje, ako sa mení za jeden tik. Trieda nezávisí od rozhrania, takže model sa dá spúšťať a testovať aj bez okna.

## Miesto v architektúre

- Vytvára sa v `Main`, používajú ju `Window` a `WorldPanel`.
- Vlastní: `Parameters`, `World`, `Population`, `Climate`.
- Pri `setup()` volá `MapLoader`.

## Stav

| Pole | Typ | Význam |
|---|---|---|
| `WORLD_SIZE` | `static final int` | Strana sveta v bunkách, kľúč `world.size` (97) |
| `MAP` | `static final String` | Cesta k resource s mapou, `world.map` |
| `MONTHS_PER_YEAR` | `static final int` | Mesiacov v roku, `months.perYear` (12) |
| `parameters` | `Parameters` | Slidery; vytvoria sa raz a prežijú `setup()` |
| `world`, `population`, `climate` | | Vytvárajú sa znova pri každom `setup()` |
| `ticks` | `int` | Počet vykonaných tikov od posledného `setup()` |

## Metódy

### `setup()`

**Čo robí.**

1. Vytvorí nový prázdny `World` veľkosti `WORLD_SIZE × WORLD_SIZE` (všetky bunky sú oceán).
2. `MapLoader` zmení časť buniek na pevninu.
3. Vytvorí prázdnu `Population`.
4. Rozmiestni `numberOfMammoths` mamutov a `numberOfHumans` ľudí.
5. Vytvorí `Climate`.
6. Vynuluje `ticks`.

**Vedľajšie účinky.** Predchádzajúci stav sveta sa stratí. Grafy v `Window` vyčistí samotné `Window`.

**Chyby.** `IllegalStateException`, ak mapa nie je nájdená alebo na nej nie je pevnina v požadovanej oblasti.

**Poznámka.** Metóda je `final`, lebo sa volá z konštruktora.

### `go()`

**Čo robí.** Vykoná jeden tik v tomto poradí:

1. `climate.degradeLand()` — časť pevniny degraduje.
2. `population.stepMammoths()` — ťahajú mamuty.
3. `population.stepHumans()` — ťahajú ľudia.
4. `population.dieNaturally()` — kontroly prirodzenej smrti.
5. `population.ageAll()` — všetci sú o mesiac starší.
6. `population.removeDead()` — mŕtvi sa odstránia zo zoznamu.
7. `ticks++`.

**Prečo na poradí záleží.** Degradácia ide pred ťahmi, preto mamut, ktorý vstúpi na degradovanú bunku, môže zahynúť v tom istom tiku. Smrť sa kontroluje pred starnutím, takže novorodenec nezomrie na starobu.

### `getYears()`

Vracia `ticks / MONTHS_PER_YEAR` (celočíselné delenie).

### Ostatné metódy

`getWorld()`, `getPopulation()`, `getParameters()`, `getTicks()` — prístup k stavu.
