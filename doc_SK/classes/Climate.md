# Climate

## Účel

Realizuje klimatickú zmenu: pevnina sa postupne stáva nevhodnou pre mamuty. Je to jeden z dvoch faktorov (spolu s lovom), ktoré obmedzujú počet mamutov.

## Miesto v architektúre

Vytvára sa v `Simulation.setup()`, volá sa v `Simulation.go()` ako prvý krok tiku. Číta `Parameters.climateChangeDecayChance`, mení bunky `World`. Efekt degradácie uplatňuje `Mammoth.dieNaturally`.

## Stav

`world`, `parameters` — referencie na svet a parametre.

## Metódy

### `degradeLand()`

**Čo robí.** Prechádza všetky bunky. Každá bunka typu `LAND` sa s pravdepodobnosťou `climateChangeDecayChance` % zmení na `DEGRADED_LAND`.

**Príklad.** Pri hodnote 0.003 (predvolená) a približne 3000 bunkách pevniny v mriežke 97×97 degraduje za tik v priemere 0.003 % z nich, čiže zlomok bunky. Za 100 rokov (1200 tikov) je pravdepodobnosť degradácie jednej bunky okolo `1 - (1-0.00003)^1200 ≈ 3.5 %`.

**Zvláštnosti.**

- Bunky `DEGRADED_LAND` a oceán sa nedotknú.
- Spätný prechod neexistuje: degradácia je nevratná do ďalšieho `setup()`.
- Hodnota sa číta z `Parameters` v každom tiku, takže slider pôsobí okamžite.
