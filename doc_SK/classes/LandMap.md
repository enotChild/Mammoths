# LandMap

## Účel

Maska „pevnina alebo oceán“ pre celé pole. Premieňa ručne nakreslený obrys na pevninu, číta a zapisuje textový formát mapy `.map` a vracia obrys späť editoru na úpravu hotovej mapy.

## Miesto v architektúre

- Číta ju `MapLoader` (aplikovanie mapy na `World`) a `MapLibrary` (kontrola a načítanie súborov).
- Vytvára ju `MapEditorDialog` z kresby `MapEditorPanel`.
- Používa `LandType` (symboly formátu), `World`, `TerrainType`.

Súradnice ako vo `World`: `x` na východ, `y` na sever.

## Stav

| Pole | Význam |
|---|---|
| `width`, `height` | Veľkosť masky v bunkách |
| `land` | `boolean[x][y]`, `true` — pevnina |

## Formát súboru `.map`

```
# Mammoths map 97x97
# X = land, . = ocean, first line is the north
# DON`T EDIT BY HAND. ONLY FOR PROGRAM LandMap.java
.................XXXXX......
...............XXXXXXXXX....
...
```

- Riadky začínajúce `#` a prázdne riadky sa preskakujú.
- Ostatné riadky sú rady mapy: presne `height` riadkov po `width` znakov, `X` — pevnina, `.` — oceán. Iné znaky sa nesmú vyskytnúť.
- **Prvý riadok súboru je severný rad** (`y = height - 1`), ako obrázok na obrazovke.

## Metódy

### `fromOutline(marks)` (static)

Vytvorí pevninu z kresby: `marks[x][y] == true` pre zafarbené bunky.

1. **Záplava zvonku.** Od všetkých prázdnych buniek na okraji poľa ide prehľadávanie v štyroch smeroch (hore, dole, vľavo, vpravo) cez nezafarbené bunky. Zafarbené bunky záplavu nepustia. Keďže prehľadávanie ide v štyroch smeroch, aj čiara z buniek spojených uhlopriečne sa považuje za stenu.
2. **Vnútro** — prázdne bunky, ku ktorým záplava nedosiahla.
3. Ak vnútro neexistuje, vyhodí `IllegalArgumentException` („čiara nie je uzavretá“). Túto správu zobrazí editor.
4. **Pevnina** = vnútro + zafarbené bunky dotýkajúce sa vnútra (spomedzi 8 susedov) + všetko, čo je s nimi spojené cez zafarbené bunky (chvost, výbežok).

Dôsledky:

- Čiara, ktorá nič neuzatvára a nie je spojená s uzavretým útvarom, sa ignoruje.
- Možno nakresliť viac uzavretých útvarov, vznikne viac ostrovov.
- Čiara opierajúca sa o okraj poľa útvar neuzatvára: za okrajom záplava prechádza voľne.
- Jazero vnútri pevniny nakresliť nemožno: všetko vnútri uzavretej čiary sa stane pevninou.

### `outline()`

Kresba, z ktorej `fromOutline` obnoví túto mapu: pevnina, ktorej aspoň jeden zo štyroch susedov je oceán alebo okraj poľa. Používa sa pri otvorení uloženej mapy v editore.

### `sameLandAs(other)`

`true`, ak sa zhodujú rozmery aj všetka pevnina.

### `parse(lines, width, height)` (static)

Rozoberie text mapy. Vyhodí `IllegalArgumentException` s číslom riadka, ak počet radov alebo dĺžka radu nezodpovedá veľkosti, alebo sa vyskytol neznámy znak.

### `read(file, width, height)` (static)

Prečíta súbor a zavolá `parse`. Vyhodí `IOException`, ak sa súbor nedá prečítať.

### `toText()`, `save(file)`

`toText()` vytvorí obsah súboru podľa formátu vyššie. `save` vytvorí chýbajúce priečinky a zapíše súbor.

### Ostatné

- `applyTo(world)` — nastaví `TerrainType.LAND` na bunky pevniny (svet musí byť prázdny oceán).
- `hasLand()` — či existuje aspoň jedna bunka pevniny.
- `isLand(x, y)` — `false` mimo poľa.
- `setLand`, `getWidth`, `getHeight`.

## Obmedzenia

- Veľkosť mapy je pevne daná veľkosťou sveta (`world.size`). Súbor inej veľkosti sa považuje za neplatný, škálovanie sa nevykonáva.
- Degradovaná zem sa do súboru nezapisuje: mapa uchováva iba pevninu a oceán.
