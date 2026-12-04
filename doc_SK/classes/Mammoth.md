# Mammoth

## Účel

Mamut je v modeli „korisť“. Hýbe sa, reprodukuje sa a umiera na starobu, preplnenosť, degradáciu zeme a náhodné príčiny. Počet mamutov je hlavný sledovaný výsledok modelu.

## Miesto v architektúre

Potomok `Creature`. Vytvárajú ho `Population.spawnMammoths` a `hatch()`. Zabíja ho `Human.hunt` (lov) a on sám (`dieNaturally`). Parametre sa berú z kľúčov `mammoth.*`.

## Stav

| Konštanta | Kľúč | Predvolená hodnota | Význam |
|---|---|---|---|
| `ADULT_AGE` | `mammoth.adultAgeMonths` | 36 | Vek, od ktorého sa môže reprodukovať |
| `MAX_AGE` | `mammoth.maxAgeMonths` | 360 | Vek, po ktorom je možná smrť zo staroby |
| `OLD_AGE_DEATH` | `mammoth.oldAgeDeathChance` | 5 | Šanca smrti zo staroby, % za tik |
| `CROWD_DENSITY` | `mammoth.crowdDensity` | 0.5 | Prah hustoty |
| `CROWD_DEATH` | `mammoth.crowdDeathChance` | 5 | Šanca smrti z preplnenosti, % |
| `CLIMATE_DEATH` | `mammoth.climateDeathChance` | 5 | Šanca smrti na degradovanej zemi, % |
| `RANDOM_DEATH` | `mammoth.randomDeathChance` | 0.33 | Šanca náhodnej smrti, % |

Farba — hnedá.

## Metódy

### `step()`

1. `move(mammothSpeed)` — pohyb (pozri `Creature.move`).
2. `reproduce(ADULT_AGE, mammothBirthRate)` — možné narodenie mláďaťa.

Rýchlosť a šanca na narodenie sa čítajú z `Parameters` v okamihu ťahu.

### `dieNaturally()`

Štyri nezávislé kontroly v poradí; **prvá, ktorá zabere,** zabije mamuta a ukončí metódu, preto je príčina smrti jediná.

1. **Staroba:** `age > MAX_AGE` a `random-float(100) < OLD_AGE_DEATH`.
2. **Preplnenosť:** `density() > CROWD_DENSITY` a `random-float(100) < CROWD_DEATH`.
3. **Klíma:** bunka mamuta je `DEGRADED_LAND` a `random-float(100) < CLIMATE_DEATH`. Pred smrťou sa zvýši počítadlo `mammothsKilledByClimateChange`.
4. **Náhodná smrť:** `random-float(100) < RANDOM_DEATH`.

Lov sem nepatrí: ľudí-lovcov spracúva `Human.hunt` a počítadlo `mammothsKilledByHumans`.

### `hatch()`

Vráti nového `Mammoth` v tom istom bode, s rovnakým smerom a vekom 0.

### `getColor()`

Vráti hnedú farbu `(150, 75, 0)`.
