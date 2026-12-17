# Config

## Účel

Jednotný prístupový bod k nastaveniam zo súboru `mammoths.properties`. Umožňuje meniť pravidlá modelu (šance, prahy, rozmery) bez úpravy kódu.

## Miesto v architektúre

Utility trieda (`final`, všetky metódy statické, konštruktor súkromný). Používa ju takmer každá trieda na inicializáciu konštánt v tvare `private static final ... = Config.getInt("...")`.

## Stav

| Pole | Význam |
|---|---|
| `FILE` | Cesta k resource `/mammoths/resources/mammoths.properties` |
| `PROPS` | Načítané vlastnosti; čítajú sa raz pri prvom prístupe k triede |

Zmeny súboru počas behu programu sa nezachytia.

## Metódy

### `getString(key)`

Vráti hodnotu kľúča bez medzier na okrajoch. Ak kľúč chýba, vyhodí `IllegalStateException("Missing property: ...")`. Ostatné metódy sú postavené na tejto.

### `getInt(key)`, `getDouble(key)`

Rozparsujú hodnotu ako číslo (`Integer.parseInt`, `Double.parseDouble`). Pri nesprávnom formáte vyhodia `NumberFormatException`.

### `getDoubles(key)`

Rozparsuje zoznam čísel oddelených čiarkou (`"0,1,0.05"` dá `{0.0, 1.0, 0.05}`). Potrebné pre rozsahy sliderov `min,max,step`. Medzery okolo prvkov sú povolené.

### `load()` (private)

Číta súbor z classpath. Ak resource nie je nájdený alebo nastane I/O chyba, vyhodí `IllegalStateException`.

## Obmedzenia

Kvôli statickej inicializácii sa chyba v súbore prejaví pri prvom prístupe ku `Config`, teda pri štarte. Kontrola prípustnosti hodnôt neexistuje: napríklad `move.wiggle=-5` sa prijme.
