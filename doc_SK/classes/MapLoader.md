# MapLoader

## Účel

Vytvorí mapu sveta z obrázka: premení obrázok `americas.png` na rozmiestnenie pevniny a oceánu na mriežke `World`. Umožňuje meniť mapu výmenou súboru.

## Miesto v architektúre

Vytvára sa a volá v `Simulation.setup()`. Číta resource z classpath, mení bunky `World`.

## Stav

| Pole | Význam |
|---|---|
| `LAND_THRESHOLD` | Prah priehľadnosti, `world.map.landThreshold` (0.5) |
| `resource` | Cesta k resource s obrázkom |

## Ako sa určuje pevnina

Obrázok sa na mriežku škáluje implicitne: každej bunke zodpovedá obdĺžnikový blok pixelov. Pre blok sa počíta **priemerná nepriehľadnosť** (alfa kanál každého pixela, normalizovaný na 0..1). Ak nie je menšia ako `LAND_THRESHOLD`, bunka sa stane `LAND`.

Nepriehľadné pixely sa považujú za pevninu, priehľadné za oceán.

## Metódy

### `loadInto(world)`

**Čo robí.** Pre každú bunku `(x, y)`:

1. Nájde horizontálny rozsah pixelov `[x0, x1)`: `x0 = x·w/W`, `x1 = max(x0+1, (x+1)·w/W)`, kde `w` je šírka obrázka, `W` šírka sveta.
2. Nájde vertikálny rozsah. Os `y` sveta smeruje nahor, v obrázku nadol, preto sa používa `yTop = H-1-y`.
3. Spočíta `averageAlpha` cez blok.
4. Pri dostatočnej nepriehľadnosti nastaví `TerrainType.LAND`.

`max(x0+1, ...)` zaručuje, že blok obsahuje aspoň jeden pixel, aj keď je obrázok menší ako mriežka.

**Vedľajšie účinky.** Mení iba typ buniek pevniny. Oceán ostáva predvolenou hodnotou.

### `averageAlpha(image, x0, x1, y0, y1)` (private)

Priemerná hodnota `(argb >>> 24) / 255.0` cez blok. Vracia číslo od 0 do 1.

### `readImage()` (private)

Číta PNG cez `ImageIO`. Vyhodí `IllegalStateException`, ak resource nie je nájdený alebo je nečitateľný.

## Obmedzenia

- Ak je obrázok uložený bez alfa kanála, všetky pixely sú nepriehľadné a celý svet sa stane pevninou.
- Metóda nekontroluje, či je na mape pevnina: prázdna mapa vedie k chybe neskôr, pri rozmiestňovaní tvorov (`World.randomLandCell`).
