# Window

## Účel

Hlavné okno aplikácie: zostavuje rozhranie (slidery, tlačidlá, monitory, grafy, pohľad na svet) a spúšťa simuláciu cez timer. Analóg záložky rozhrania v NetLogo.

## Miesto v architektúre

Potomok `JFrame`. Vytvára sa v `Main` so `Simulation`. Používa `WorldPanel`, `PlotPanel`, `Parameters`, `Config`. Samo model nemení, iba volá `Simulation.setup()` a `go()`.

## Stav

| Pole | Význam |
|---|---|
| `simulation` | Riadený model |
| `worldPanel` | Pohľad na svet |
| `populationPlot`, `deathsPlot` | Grafy počtov a príčin smrti |
| `yearsLabel`, `mammothsLabel`, `humansLabel` | Monitory |
| `goButton` | Prepínač `go` |
| `timer` | `javax.swing.Timer` s periódou `window.timerDelayMs` (33 ms, približne 30 tikov za sekundu) |

## Kompozícia

`BorderLayout`: vľavo ovládanie, v strede svet, vpravo monitory a grafy.

## Metódy

### `createControls()` (private)

Vytvorí ľavý panel: osem sliderov a tlačidlá `setup` a `go`.

- Slidery sú prepojené s poľami `Parameters` cez lambda handlery.
- `setup`: zavolá `Simulation.setup()`, vyčistí oba grafy, obnoví obrazovku.
- `go`: pri zapnutí spustí timer, pri vypnutí ho zastaví.

### `addSlider(parent, name, key, initial, onChange)` (private)

Pridá popis a slider.

- Rozsah `min,max,step` sa berie z `slider.<key>`.
- `JSlider` pracuje iba s celými číslami, preto sa vnútri drží `value / step`. Reálna hodnota `value·step` sa zaokrúhli na 3 desatinné miesta (odstráni chyby ako `0.15000000000000002`) a odovzdá do `onChange`.
- Popis sa aktualizuje pri každom pohybe.

### `format(name, value)` (private static)

Reťazec `"meno: hodnota"` s najviac troma desatinnými miestami. Nevýznamné nuly sa odstránia (`0.150 → 0.15`, `12.000 → 12`). `Locale.ROOT` fixuje bodku ako oddeľovač nezávisle od jazyka systému.

### `createRightSide()`, `createMonitor(name, label)` (private)

Pravý panel: tri monitory (roky, mamuty, ľudia) a dva grafy.

### `goOnce()` (private)

Volá ho timer. Vykoná `simulation.go()`, pridá body: počet mamutov a ľudí do prvého grafu, kumulatívne počítadlá úmrtí do druhého. Potom `refresh()`.

### `refresh()` (private)

Aktualizuje tri monitory a prekreslí svet.

## Vlákna

Timer Swingu volá `goOnce()` vo vlákne EDT, takže model a rozhranie nepotrebujú synchronizáciu. Ak jeden tik trvá dlhšie ako perióda timera, rozhranie sa seká.

## Obmedzenia

Slidery počtu mamutov a ľudí pôsobia až po stlačení `setup`. Ostatné menia model okamžite.
