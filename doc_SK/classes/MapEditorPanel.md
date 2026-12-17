# MapEditorPanel

## Účel

Plátno editora máp: prázdne pole zakryté čiernou mriežkou. Používateľ na ňom kreslí obrys ľavým tlačidlom myši. Panel uchováva kresbu a nevie nič o pevnine a vode.

## Miesto v architektúre

Potomok `JPanel`. Vytvára sa v `MapEditorDialog`. Kresbu (`getMarks`) premieňa na pevninu `LandMap.fromOutline`.

## Stav

| Pole | Význam |
|---|---|
| `CELL_SIZE` | Veľkosť bunky v pixeloch, `map.editor.cellSize` (7) |
| `columns`, `rows` | Veľkosť poľa v bunkách |
| `marks` | `boolean[x][y]`, `true` — zafarbená bunka; `y` rastie nahor, ako vo svete |
| `paintValue` | Čo robí aktuálny ťah: zafarbuje alebo maže |
| `lastX`, `lastY` | Posledná bunka ťahu (`-1` mimo ťahu) |

## Ovládanie

- **Stlačenie ĽTM** na bunku mení jej stav. Stav prvej bunky ťahu určuje režim: ak bola prázdna, ťah kreslí; ak zafarbená, maže.
- **Ťahanie s ĽTM** opakuje túto akciu na všetkých bunkách po ceste.
- Ostatné tlačidlá myši sa ignorujú.
- Ak kurzor pri ťahaní vybehol za okraj poľa, berie sa najbližšia bunka vnútri poľa.

## Metódy

### `line(x0, y0, x1, y1)` (private)

Bresenhamov algoritmus: zafarbí všetky bunky po priamke medzi dvoma bunkami. Je potrebný, lebo pri rýchlom pohybe myši sú susedné udalosti vzdialené o niekoľko buniek a bez vypĺňania by čiara mala medzery a neuzavrela by sa.

### `getMarks()`

Kópia kresby `marks[x][y]`.

### `setMarks(newMarks)`

Nahradí kresbu (veľkosť musí zodpovedať poľu). Používa sa pri otvorení uloženej mapy.

### `clear()`

Zmaže celú kresbu.

### `paintComponent(g)`

Zafarbené bunky oranžovou, navrch čierna mriežka z čiar cez každú bunku.

## Poznámky

Prepočet súradníc: pixel `y` obrazovky a bunka `y` sveta smerujú opačne, preto `y = rows - 1 - pixel / CELL_SIZE` (rovnako ako vo `WorldPanel.screenY`).
