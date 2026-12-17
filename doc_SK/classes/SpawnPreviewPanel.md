# SpawnPreviewPanel

## Účel

Obrázok poľa pre editor objavenia: mapa bez tvorov a nad ňou kruh objavenia. Kliknutie na pevninu oznámi editoru nový stred.

## Miesto v architektúre

Potomok `JPanel`. Vytvára sa v `SpawnEditorDialog`. Číta `World` a `SpawnArea`, model nemení.

## Stav

| Pole | Význam |
|---|---|
| `CELL_SIZE` | Veľkosť bunky v pixeloch, `spawn.editor.cellSize` (6) |
| `world` | Svet, ktorý sa vykresľuje |
| `area` | Aktuálny kruh (nahrádza sa cez `setArea`) |
| `onCenterPicked` | Obslužná funkcia kliknutia, dostane `(x, y)` bunky |

Preferovaná veľkosť je veľkosť sveta vynásobená `CELL_SIZE`.

## Metódy

### `paintComponent(g)`

1. Bunky farbou `Cell.getColor()`.
2. Nad bunkami pevniny pokrytými kruhom polopriesvitná žltá výplň: sú to bunky, kde sa môžu objaviť ľudia.
3. Červená kružnica kruhu a bod stredu.

### `setArea(area)`

Nahradí kruh a prekreslí panel.

### `setOnCenterPicked(listener)`

Nastaví obslužnú funkciu kliknutia.

### `pick(event)` (private)

Prevedie pixel na bunku (os `y` sa prevracia, ako vo `WorldPanel`). Kliknutie a ťahanie po pevnine zavolá obslužnú funkciu; po oceáne a mimo poľa sa ignoruje.

## Poznámky

Panel sám kruh nekontroluje a nič neukladá: pravidlá (stred na pevnine, upozornenie) vykonáva `SpawnEditorDialog`.
