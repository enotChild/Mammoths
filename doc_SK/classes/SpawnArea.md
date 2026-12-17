# SpawnArea

## Účel

Kruh, v ktorom sa pri `setup()` objavujú ľudia: stred `(x, y)` v súradniciach buniek a polomer. Nahrádza predchádzajúce pravidlo „pevnina s `x <= 10`“ kruhom, ktorý možno meniť v editore (pozri [SpawnEditorDialog](SpawnEditorDialog.md)).

## Miesto v architektúre

- Drží ho `Simulation` a prežije `setup()`.
- Odovzdáva sa do `Population.spawnHumans(count, area)`.
- Vykresľuje ho `SpawnPreviewPanel`, vytvára a mení `SpawnEditorDialog`.
- Používa `World` a `Cell`.

Objekt je **nemenný**: na zmenu kruhu sa vytvorí nový (`withCenter`, `withRadius`). Preto editor môže pri zrušení pokojne zahodiť zmeny.

## Stav

| Pole | Význam |
|---|---|
| `centerX`, `centerY` | Stred kruhu, indexy bunky |
| `radius` | Polomer v bunkách (`double`) |

## Metódy

### `covers(x, y)`

`true`, ak vzdialenosť bunky `(x, y)` od stredu (`Math.hypot`) nie je väčšia ako polomer. Bunky sa berú ako body vo svojich indexoch, bez posunu o 0.5.

### `landCells(world)`

Všetky bunky sveta, ktoré sú zároveň pevninou (`Cell.isLand()`) a sú pokryté kruhom. Voda vnútri kruhu sa nezahŕňa. Zoznam sa pri každom volaní vytvára nanovo.

Práve z neho si `Population.spawnHumans` vyberá bunky.

### `isValid(world)`

`true`, ak stred leží vnútri sveta, na pevnine a polomer nie je záporný. Momentálne ju nikto nevolá: kontrolu „stred na pevnine“ robí samotný editor.

### `withCenter(x, y)`, `withRadius(r)`

Vracajú nový kruh so zmeneným stredom alebo polomerom.

### `fromLandUpTo(world, maxX)` (static)

Vytvorí predvolený kruh tak, aby zodpovedal predchádzajúcemu pravidlu „pevnina pri `x <= maxX`“ (`maxX` — `human.startMaxX`, 10):

1. Zozbiera bunky pevniny s `x <= maxX`. Ak žiadne nie sú (napríklad na nakreslenej mape), vezme všetku pevninu. Ak pevnina neexistuje vôbec, vyhodí `IllegalStateException`.
2. Nájde ohraničujúci obdĺžnik týchto buniek a jeho stred.
3. Stredom sa stane **bunka pevniny** najbližšia k tomuto stredu spomedzi zozbieraných, takže stred je vždy na pevnine.
4. Polomer je vzdialenosť k najvzdialenejšej z buniek, zaokrúhlená nahor.

Pre mapu `americas.png` vychádza stred `(5, 88)` a polomer 8.

## Obmedzenia

- Kruh je širší ako pôvodná oblasť: zachytáva aj časť buniek s `x > maxX`.
- Polomer môže byť desatinný, ale editor ho mení s krokom 1.
- Kruh nekontroluje hranice sveta: časť kruhu môže vybiehať mimo mapy, takéto bunky jednoducho neexistujú.
