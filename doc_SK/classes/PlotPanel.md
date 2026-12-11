# PlotPanel

## Účel

Jednoduchý čiarový graf s viacerými čiarami a automatickým meradlom (analóg NetLogo plot). Používa sa na dynamiku počtov a príčin smrti.

## Miesto v architektúre

Potomok `JPanel`. Dve inštancie vytvára `Window`, ktoré pridáva body po každom tiku a pri `setup` grafy čistí. Model ho nepoužíva.

## Stav

| Pole | Význam |
|---|---|
| `title` | Nadpis |
| `names` | Názvy čiar (legenda) |
| `colors` | Farby čiar |
| `points` | Zoznam bodov; bod je pole hodnôt, po jednej na čiaru |

Veľkosť panelu — 355 × 200, pozadie biele.

## Metódy

### `addPoint(double... values)`

Pridá bod (počet hodnôt nesmie byť menší ako počet čiar) a prekreslí graf.

### `clear()`

Odstráni všetky body a prekreslí.

### `paintComponent(g)`

1. Nakreslí nadpis a rámik grafu.
2. **Meradlo na `y`:** od 0 po maximum zo všetkých bodov, ale najmenej 10.
3. **Meradlo na `x`:** na šírku rámika sa zmestí `n = max(10, počet bodov)` dielikov, preto sa graf s rastúcim počtom bodov horizontálne stláča.
4. Pre každú čiaru spojí susedné body úsečkami a napíše názov do legendy.
5. Popisy osí: maximum na `y`, nula a `n` na `x`.

## Obmedzenia

- Ukladajú sa všetky body, preto sa pri veľmi dlhých behoch graf spomaľuje. Popisy osí ukazujú iba krajné hodnoty.
