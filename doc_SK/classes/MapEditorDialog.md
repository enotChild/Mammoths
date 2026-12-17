# MapEditorDialog

## Účel

Okno na kreslenie máp. Používateľ nakreslí uzavretú čiaru, dá mape meno a uloží ju. Možno tiež otvoriť uloženú mapu a upraviť ju.

## Miesto v architektúre

- Potomok `JDialog` (modálne). Otvára sa z `Window.openMapEditor()` tlačidlom `map editor`.
- Obsahuje `MapEditorPanel` (plátno).
- Pracuje s `MapLibrary` (zoznam, kontrola mena, zápis) a `LandMap` (premena kresby na pevninu).
- Výsledok odovzdáva cez `Consumer<String>`: meno uloženej mapy. `Window` túto mapu vyberie a vykoná `setup`.

## Stav

| Pole | Význam |
|---|---|
| `library` | Priečinok máp |
| `canvas` | Plátno |
| `nameField` | Meno mapy |
| `savedMaps` | Rozbaľovací zoznam uložených máp |

## Rozhranie

Vpravo od plátna zhora nadol: pomôcka, pole `map name`, zoznam `saved maps` s tlačidlom `Open`, tlačidlá `Save`, `Clear`, `Cancel`.

## Metódy

### `save()` (private)

Vracia meno, pod ktorým sa mapa uložila, alebo `null`, ak sa ukladanie nekonalo (okno ostáva otvorené, používateľ môže opraviť).

1. Skontroluje meno (`MapLibrary.isValidName`). Ak je nesprávne, upozornenie.
2. Vytvorí pevninu (`LandMap.fromOutline`). Ak čiara nie je uzavretá, upozornenie.
3. Ak mapa s takým menom existuje, požiada o potvrdenie prepísania. Odmietnutie nechá okno otvorené.
4. Zapíše súbor (`MapLibrary.save`). Chybu zápisu ukáže používateľovi.

Takto možno mapu uložiť pod rovnakým menom, aké má otvorená.

### `open()` (private)

1. Vezme vybrané meno zo zoznamu (ak nie sú mapy, oznámi to).
2. Načíta mapu (`MapLibrary.load`) a vytvorí jej obrys (`LandMap.outline`).
3. Skontroluje, či obrys dáva tú istú mapu (`sameLandAs`). Ak nie (jazerá alebo ostrovy menšie ako tri bunky), upozorní, že pri opätovnom uložení zaniknú, a pýta si súhlas.
4. Nakreslí obrys na plátno a doplní meno do poľa.

Ostatné zmeny na plátne sa pri otvorení nahradia.

### `reloadList()` (private)

Naplní rozbaľovací zoznam menami z `MapLibrary.listValid()`. Volá sa pri vytvorení okna.

## Poznámky

- Otvorená mapa sa zobrazí ako obrys, nie ako vyplnená pevnina: editor tak pracuje s jednou reprezentáciou (čiara) pri ukladaní aj otváraní.
- Zoznam sa obnovuje iba pri otvorení okna; počas práce sa do neho nové súbory z priečinka nepridávajú.
- Mapa sa zapisuje iba cez `Save` a hneď potom ju hlavné okno vyberie a spustí `setup`. Uložiť mapu bez zmeny poľa hlavného okna nemožno; inú mapu možno neskôr vybrať v zozname `map`.
