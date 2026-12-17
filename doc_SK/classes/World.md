# World

## Účel

Dvojrozmerná mriežka buniek, na ktorej žijú tvory (v NetLogo — patches). Trieda odpovedá na priestorové otázky: aká bunka je v bode, je tam pevnina, aké tvory sú v bunke alebo v okolí, kde vybrať náhodnú bunku pevniny.

## Miesto v architektúre

- Vytvára sa v `Simulation.setup()`, napĺňa ju `MapLoader`.
- Obsahuje pole `Cell`.
- Používajú ju `Creature` (pohyb, hustota), `Human` (hľadanie mamutov), `Population` (počiatočné rozmiestnenie), `Climate`, `WorldPanel`.

## Stav

| Pole | Význam |
|---|---|
| `width`, `height` | Rozmery mriežky v bunkách |
| `cells` | Pole `Cell[width][height]`, indexy `0 .. size-1` |

Svet nie je zacyklený: vybočenie za hranicu sa považuje za neexistenciu bunky.

## Dva súradnicové systémy

- **Indexy buniek** — celé `x`, `y`.
- **Presné súradnice tvorov** — `double`. Tvor stojí v bunke `toCell(coordinate)`.

`toCell(c) = floor(c + 0.5)`: bunka `(5, 5)` pokrýva presné súradnice od 4.5 (vrátane) do 5.5 (bez nej).

## Metódy

### Bunky a hranice

- `isInside(x, y)` — indexy ležia v `0 .. size-1`.
- `getCell(x, y)` — bunka podľa indexov alebo `null` mimo sveta.
- `getCellAt(x, y)` — bunka podľa presných súradníc alebo `null` mimo sveta.
- `isLandAt(x, y)` — `true`, ak bunka existuje a je pevninou (`LAND` alebo `DEGRADED_LAND`). Používa sa pred krokom tvora.
- `getAllCells()` — nový zoznam všetkých buniek. Vytvára sa nanovo pri každom volaní.
- `getNeighbors(x, y)` — až 8 susedných buniek (horizontálne, vertikálne a diagonálne); pri okraji menej.

### Tvory

- `placeCreature(c)`, `removeCreature(c)` — pridajú alebo odstránia tvora v bunke zodpovedajúcej jeho **aktuálnym** súradniciam. Preto sa pri presune najprv volá `removeCreature`, potom sa zmenia súradnice, potom `placeCreature` (tak to robí `Creature.forward`).
- `getCreaturesHere(x, y, type)` — tvory triedy `type` (vrátane podtried) v bunke bodu. Vráti kópiu zoznamu, dá sa meniť.
- `getCreaturesInRadius(x, y, radius, type)` — tvory triedy `type`, ktorých vzdialenosť podľa presných súradníc nie je väčšia ako `radius`.
  - Algoritmus: prechádzajú sa bunky v štvorci okolo bodu so stranou `2·(ceil(radius)+1)+1`, vnútri sa kontroluje skutočná vzdialenosť `Math.hypot`. Rezerva jednej bunky je potrebná, lebo presná súradnica môže byť od stredu bunky vzdialená až o 0.5.
  - Záver: výsledok nezávisí od rozdelenia na bunky, iba od vzdialenosti.

### Výber náhodnej pevniny

- `randomLandCell()` — zozbiera všetky bunky typu `LAND` a vyberie jednu náhodne. Bunky `DEGRADED_LAND` sa nevyberajú. Ak pevnina neexistuje, vyhodí `IllegalStateException` so správou o mape.

Rozmiestnenie ľudí sa touto metódou už nevykonáva: bunky sa berú z kruhu objavenia (`SpawnArea.landCells`).

Zoznam sa zostavuje nanovo pri každom volaní, takže rozmiestnenie 900 mamutov prejde mriežku 900-krát. Pre veľkosť 97×97 je to prijateľné.

## Obmedzenia

Pevnina sa určuje podľa typu bunky, nie podľa farby. Metóda `getCell` pri nesprávnych indexoch nevyhodí výnimku, ale vráti `null`: volajúci kód to musí zohľadniť.
