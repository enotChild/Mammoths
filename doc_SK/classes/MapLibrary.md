# MapLibrary

## Účel

Priečinok s mapami nakreslenými v editore: jeden súbor `meno.map` na mapu. Odpovedá na otázku „aké mapy sú dostupné“, kontroluje mená a číta a zapisuje mapy. Všetko, čo trieda označí za dostupné, sa rovnako otvorí v hlavnom okne aj v editore.

## Miesto v architektúre

- Vytvára sa v `Simulation` (priečinok z `map.dir`, veľkosť z `world.size`); dostupná cez `Simulation.getMapLibrary()`.
- Zoznam máp zobrazuje `Window` (rozbaľovací zoznam `map`), prácu so súbormi vedie `MapEditorDialog`.
- Na čítanie a zápis používa `LandMap`.

## Stav

| Pole | Význam |
|---|---|
| `directory` | Priečinok máp, kľúč `map.dir` (`src/mammoths/resources/maps`, cesta od priečinka spustenia) |
| `width`, `height` | Veľkosť, ktorej musí mapa zodpovedať |
| `EXTENSION` | `.map` |
| `NAME` | Prípustné meno: písmená, číslice, medzera, `_`, `-`, dĺžka 1–40 |

## Metódy

### `isValidName(name)` (static)

`true`, ak meno nie je prázdne, nemá medzery na okrajoch a skladá sa iba z povolených znakov. Bodky a lomky sú zakázané, takže podľa mena sa nedá vyjsť z priečinka.

### `pathOf(name)`

Cesta k súboru `meno.map`. Pre nesprávne meno vyhodí `IllegalArgumentException`.

### `exists(name)`

Či taký súbor existuje.

### `listValid()`

Mená všetkých čitateľných máp, zoradené bez ohľadu na veľkosť písmen.

Mapa sa dostane do zoznamu, ak súbor končí na `.map`, meno bez prípony je prípustné a obsah sa úspešne rozoberie pre aktuálnu veľkosť (`LandMap.read`). Súbor inej veľkosti, poškodený alebo s nadbytočnými znakmi sa do zoznamu nedostane. Ak priečinok neexistuje, zoznam je prázdny.

### `load(name)`

Prečíta mapu (`LandMap`). `IllegalArgumentException` — nesprávne meno alebo obsah, `IOException` — súbor sa nedá prečítať.

### `save(name, map)`

Zapíše mapu do `meno.map`, podľa potreby vytvorí priečinok. Existujúci súbor sa prepíše: potvrdenie si pýta editor.

## Obmedzenia

- Zoznam sa vytvára čítaním všetkých súborov priečinka pri každom volaní. Pri niekoľkých desiatkach máp to nie je vidieť.
- Priečinok je zadaný relatívnou cestou: pri spustení `.jar` mimo koreňa projektu sa mapy budú hľadať a vytvárať v aktuálnom priečinku spustenia.
- Uložené mapy ležia v `src`, preto ich možno podľa potreby pridať do repozitára alebo vylúčiť cez `.gitignore`.
