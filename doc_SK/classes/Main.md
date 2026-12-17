# Main

## Účel

Vstupný bod aplikácie. Trieda nič nepočíta: vytvorí model a okno a odovzdá riadenie vláknu Swingu.

## Miesto v architektúre

Vytvára `Simulation` a `Window`. Nikto ju nevolá okrem JVM (`main.class=mammoths.Main` v `nbproject/project.properties`).

## Metódy

### `static void main(String[] args)`

**Čo robí.** Cez `SwingUtilities.invokeLater` zaradí do fronty vlákna na spracovanie udalostí Swingu (EDT) vytvorenie `new Window(new Simulation())` a zobrazenie okna.

**Načo `invokeLater`.** Komponenty Swingu sa majú vytvárať a meniť iba v EDT. Takto sa okno vytvorí v správnom vlákne.

**Vedľajšie účinky.** `new Simulation()` hneď vykoná `setup()`, teda načíta mapu a rozmiestni tvory ešte pred zobrazením okna.

**Parametre.** `args` sa nepoužívajú.

## Obmedzenia

Trieda je `final` so súkromným konštruktorom, inštanciu vytvoriť nejde.
