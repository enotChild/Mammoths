# Human

## Účel

Človek je v modeli „predátor“. Štartuje na západe mapy, loví mamuty, reprodukuje sa a umiera. Môže sa usadiť na mieste, ak je okolo veľa mamutov (je dosť potravy). Ľudia obmedzujú počet mamutov.

## Miesto v architektúre

Potomok `Creature`. Vytvárajú ho `Population.spawnHumans` a `hatch()`. Používa `World.getCreaturesInRadius` a `getCreaturesHere`, mení počítadlo v `Population`. Parametre — kľúče `human.*`.

## Stav

| Konštanta | Kľúč | Hodnota | Význam |
|---|---|---|---|
| `ADULT_AGE` | `human.adultAgeMonths` | 144 | Vek reprodukcie |
| `MAX_AGE` | `human.maxAgeMonths` | 600 | Vek, od ktorého môže prísť smrť zo staroby |
| `VISION` | `human.vision` | 5 | Polomer videnia mamutov |
| `OLD_AGE_DEATH` | `human.oldAgeDeathChance` | 5 | % za tik |
| `CROWD_DENSITY` | `human.crowdDensity` | 0.75 | Prah hustoty |
| `CROWD_DEATH` | `human.crowdDeathChance` | 5 | % za tik |
| `RANDOM_DEATH` | `human.randomDeathChance` | 0.33 | % za tik |
| `KILLED_BY_MAMMOTH` | `human.killedByMammothChance` | 3 | Šanca, že mamut zabije človeka v jednej bunke, % |

Pole `settled` — človek sa usadil. Farba — žltá.

## Metódy

### `step()`

1. Nájde mamutov v polomere `VISION` (`nearby`).
2. **Usadenie.** Ak sa ešte neusadil a `random(100) < nearby.size()`, usadí sa. Šanca v percentách sa rovná počtu viditeľných mamutov (10 mamutov — 10 %). Usadený ostáva takým navždy.
3. **Pohyb.** Ak sa neusadil: ak sú mamuty, otočí sa k najbližšiemu (`face(closest)`), potom `move(humanSpeed)`. Bez mamutov ide v pôvodnom smere (s blúdením).
4. **Lov** `hunt(oddsOfKilling)` sa vykoná vždy, aj u usadených.
5. Ak človek zahynul pri love, ťah sa končí. Inak — `reproduce(ADULT_AGE, humanBirthRate)`.

### `hunt(oddsOfKilling)` (private)

Vykoná sa, len ak sú v bunke mamuty. Hodí sa jedno číslo `r = random(100)`:

- `r < KILLED_BY_MAMMOTH` (3 %): mamut zabije človeka.
- inak `r < KILLED_BY_MAMMOTH + oddsOfKilling`: človek zabije **jedného náhodného** mamuta bunky, počítadlo `mammothsKilledByHumans` rastie.
- inak sa nestane nič.

Preto pri `oddsOfKilling = 12` sú šance: 3 % smrť človeka, 12 % zabitý mamut, 85 % nič.

### `closest(mammoths)` (private)

Vráti najbližšieho mamuta z neprázdneho zoznamu podľa `distanceTo`.

### `dieNaturally()`

Ako u mamuta, ale bez klimatickej smrti: staroba, preplnenosť, náhodná smrť; prvá, ktorá zabere, ukončí kontrolu.

### `hatch()`

Nový `Human` v tom istom bode, s rovnakým smerom, vek 0, `settled = false`.

### `isSettled()`, `getColor()`

Accessory.

## Príklad ťahu

Človek sa neusadil, v polomere 5 buniek sú 4 mamuty. S pravdepodobnosťou 4 % sa usadí. Ak nie, otočí sa k najbližšiemu a urobí krok 0.3. Ak je v novej bunke mamut, s 12 % jedného zabije.

## Obmedzenia

Usadení ľudia sa reprodukujú a lovia, ale nehýbu sa. Ľudia, ktorí zomreli v `hunt`, sa na prirodzenú smrť nekontrolujú: už sú mŕtvi.
