# Window

## Účel

Hlavné okno aplikácie: zostavuje rozhranie (slidery, tlačidlá, monitory, grafy, pohľad na svet) a spúšťa simuláciu cez timer. Analóg záložky rozhrania v NetLogo.

## Miesto v architektúre

Potomok `JFrame`. Vytvára sa v `Main` so `Simulation`. Používa `WorldPanel`, `PlotPanel`, `Parameters`, `Config`, ako aj dialógy `SpawnEditorDialog` a `MapEditorDialog`. Samo model nemení, iba volá `Simulation.setup()`, `go()`, `setSpawnArea()` a `useMap()`.

## Stav

| Pole | Význam |
|---|---|
| `simulation` | Riadený model |
| `worldPanel` | Pohľad na svet |
| `populationPlot`, `deathsPlot` | Grafy počtov a príčin smrti |
| `yearsLabel`, `mammothsLabel`, `humansLabel` | Monitory |
| `goButton` | Prepínač `go` |
| `mapCombo` | Rozbaľovací zoznam máp: `americas (default)` a všetky platné mapy z `MapLibrary` |
| `updatingMaps` | Príznak: zoznam plní program, výber sa nespracúva |
| `timer` | `javax.swing.Timer` s periódou `window.timerDelayMs` (33 ms, približne 30 tikov za sekundu) |

## Kompozícia

`BorderLayout`: vľavo ovládanie, v strede svet, vpravo monitory a grafy.

## Metódy

### `createControls()` (private)

Vytvorí ľavý panel zhora nadol: mriežka tlačidiel 2×2, zoznam máp `map`, osem sliderov.

- Tlačidlá: `setup`, `go`, `spawn editor`, `map editor`. Výška mriežky je obmedzená, šírka sa roztiahne na stĺpec.
- Slidery sú prepojené s poľami `Parameters` cez lambda handlery.
- `setup`: `doSetup()`.
- `go`: pri zapnutí spustí timer, pri vypnutí ho zastaví.
- `spawn editor` a `map editor`: otvárajú editory (nižšie).

### `addSlider(parent, name, key, initial, onChange)` (private)

Pridá popis a slider.

- Rozsah `min,max,step` sa berie z `slider.<key>`.
- `JSlider` pracuje iba s celými číslami, preto sa vnútri drží `value / step`. Reálna hodnota `value·step` sa zaokrúhli na 3 desatinné miesta (odstráni chyby ako `0.15000000000000002`) a odovzdá do `onChange`.
- Popis sa aktualizuje pri každom pohybe.

### `format(name, value)` (private static)

Reťazec `"meno: hodnota"` s najviac troma desatinnými miestami. Nevýznamné nuly sa odstránia (`0.150 → 0.15`, `12.000 → 12`). `Locale.ROOT` fixuje bodku ako oddeľovač nezávisle od jazyka systému.

### `createRightSide()`, `createMonitor(name, label)` (private)

Pravý panel: tri monitory (roky, mamuty, ľudia) a dva grafy.

### `doSetup()` (private)

Zavolá `Simulation.setup()`, vyčistí oba grafy, obnoví obrazovku. Spoločný kód tlačidla `setup` a aplikovania nového kruhu alebo mapy.

### `openSpawnEditor()` (private)

Zastaví timer, vypne `go` a otvorí `SpawnEditorDialog` s aktuálnym kruhom. Po `Save` uloží kruh do `Simulation` a zavolá `doSetup()`, teda nové pole sa vytvorí hneď.

### `openMapEditor()` (private)

Zastaví timer, vypne `go` a otvorí `MapEditorDialog`. Uloženú mapu vyberie cez `applyMap`; po zatvorení okna sa zoznam máp obnoví (`refreshMapList`).

### `refreshMapList()`, `onMapSelected()`, `applyMap(name)` (private)

- `refreshMapList()` naplní zoznam: najprv `americas (default)`, potom mená z `MapLibrary.listValid()`, vyberie aktuálnu mapu. Na čas plnenia je zapnutý príznak `updatingMaps`.
- `onMapSelected()` reaguje na výber používateľa: `americas (default)` zodpovedá `null`, inak meno mapy.
- `applyMap(name)` zavolá `Simulation.useMap(name)` a `doSetup()`. Ak sa mapu nepodarilo otvoriť, ukáže chybu a vráti zoznam k aktuálnej mape.

### `goOnce()` (private)

Volá ho timer. Vykoná `simulation.go()`, pridá body: počet mamutov a ľudí do prvého grafu, kumulatívne počítadlá úmrtí do druhého. Potom `refresh()`.

### `refresh()` (private)

Aktualizuje tri monitory a prekreslí svet.

## Vlákna

Timer Swingu volá `goOnce()` vo vlákne EDT, takže model a rozhranie nepotrebujú synchronizáciu. Ak jeden tik trvá dlhšie ako perióda timera, rozhranie sa seká.

## Obmedzenia

Slidery počtu mamutov a ľudí pôsobia až po stlačení `setup`. Ostatné menia model okamžite.

Výber mapy, uloženie kruhu objavenia a uloženie mapy v editore hneď vykonajú `setup`: aktuálna simulácia a grafy sa vynulujú. Vybraná mapa sa medzi spusteniami neukladá.
