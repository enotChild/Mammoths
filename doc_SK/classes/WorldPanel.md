# WorldPanel

## Účel

Vykresľuje stav sveta: mapu (pevnina, oceán) a tvory. Jediná časť, ktorá ukazuje používateľovi polohu objektov.

## Miesto v architektúre

Potomok `JPanel`. Vytvára sa vo `Window`. Číta `Simulation.getWorld()` a `getPopulation()`. Model nemení.

## Stav

| Pole | Význam |
|---|---|
| `CELL_SIZE` | Veľkosť bunky v pixeloch, `window.cellSize` (6) |
| `simulation` | Zdroj stavu |

Preferovaná veľkosť panelu — `WORLD_SIZE · CELL_SIZE` na každú stranu (97 · 6 = 582 pixelov).

## Metódy

### `paintComponent(g)`

Kreslí v dvoch vrstvách:

1. **Bunky.** Pre každú bunku štvorec `CELL_SIZE × CELL_SIZE` vo farbe `Cell.getColor()`.
2. **Tvory.** Živé tvory — kruhy s priemerom `size · CELL_SIZE · 0.7`, vycentrované podľa presných súradníc tvora. Výplň `Creature.getColor()`, obrys čierny.

Zapnuté je vyhladzovanie. Mŕtve tvory sa preskakujú.

### `screenY(world, y)` (private)

Prevádza súradnicu sveta na obrazovkovú. Vo svete `y` rastie nahor, na obrazovke nadol, preto `screenY = (height - 1 - y) · CELL_SIZE`.

## Poznámky

Panel si zakaždým berie `World` zo `Simulation`: po `setup()` sa objekt sveta zmení a panel hneď kreslí nový. Prekreslenie vyvoláva `Window.refresh()`.
