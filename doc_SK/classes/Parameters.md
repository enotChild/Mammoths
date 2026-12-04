# Parameters

## Účel

Drží hodnoty parametrov, ktoré používateľ mení sliderami. Oddeľuje meniteľné parametre od nemenných konštánt (tie sú v `Config`), takže tvory a klíma čítajú aktuálnu hodnotu pri každom prístupe.

## Miesto v architektúre

- Vytvára sa raz v `Simulation`.
- `Window` do nej zapisuje hodnoty pri pohybe sliderov.
- `Population`, `Climate`, `Mammoth` a `Human` z nej hodnoty čítajú.

## Stav

Počiatočné hodnoty sa berú z kľúčov `default.*` v `mammoths.properties`.

| Pole | Typ | Uplatňuje sa | Význam |
|---|---|---|---|
| `numberOfHumans` | int | pri `setup()` | Počiatočný počet ľudí |
| `numberOfMammoths` | int | pri `setup()` | Počiatočný počet mamutov |
| `humanSpeed` | double | každý ťah | Dĺžka kroku človeka za tik |
| `mammothSpeed` | double | každý ťah | Dĺžka kroku mamuta za tik |
| `humanBirthRate` | double | každý ťah | Šanca na narodenie človeka, % za tik |
| `mammothBirthRate` | double | každý ťah | Šanca na narodenie mamuta, % za tik |
| `oddsOfKilling` | double | každý ťah | Šanca, že človek v bunke zabije mamuta, % |
| `climateChangeDecayChance` | double | každý tik | Šanca degradácie bunky pevniny, % |

Prípustné rozsahy (`slider.*`) sa tu nekontrolujú, určuje ich len rozhranie.

## Metódy

Pre každé pole existuje `getX()` a `setX(value)`. Sú to jednoduché accessory bez kontrol a vedľajších účinkov. Zmeny počtu ľudí a mamutov sú vidieť až po ďalšom `setup()`.
