# Mammoth

## Назначение

Мамонт — «добыча» в модели. Двигается, размножается и умирает от старости, тесноты, деградации земли и случайных причин. Численность мамонтов — главный наблюдаемый результат модели.

## Место в архитектуре

Наследник `Creature`. Создаётся `Population.spawnMammoths` и `hatch()`. Его убивают `Human.hunt` (охота) и он сам (`dieNaturally`). Параметры берутся из ключей `mammoth.*`.

## Состояние

| Константа | Ключ | Значение по умолчанию | Смысл |
|---|---|---|---|
| `ADULT_AGE` | `mammoth.adultAgeMonths` | 36 | Возраст, с которого можно размножаться |
| `MAX_AGE` | `mammoth.maxAgeMonths` | 360 | Возраст, после которого возможна смерть от старости |
| `OLD_AGE_DEATH` | `mammoth.oldAgeDeathChance` | 5 | Шанс смерти от старости, % за тик |
| `CROWD_DENSITY` | `mammoth.crowdDensity` | 0.5 | Порог плотности |
| `CROWD_DEATH` | `mammoth.crowdDeathChance` | 5 | Шанс смерти от тесноты, % |
| `CLIMATE_DEATH` | `mammoth.climateDeathChance` | 5 | Шанс смерти на деградированной земле, % |
| `RANDOM_DEATH` | `mammoth.randomDeathChance` | 0.33 | Шанс случайной смерти, % |

Цвет — коричневый.

## Методы

### `step()`

1. `move(mammothSpeed)` — движение (см. `Creature.move`).
2. `reproduce(ADULT_AGE, mammothBirthRate)` — возможное рождение детёныша.

Скорость и шанс рождения читаются из `Parameters` в момент хода.

### `dieNaturally()`

Четыре независимые проверки по порядку; **первая сработавшая** убивает мамонта и завершает метод, поэтому причина смерти единственная.

1. **Старость:** `age > MAX_AGE` и `random-float(100) < OLD_AGE_DEATH`.
2. **Теснота:** `density() > CROWD_DENSITY` и `random-float(100) < CROWD_DEATH`.
3. **Климат:** клетка мамонта `DEGRADED_LAND` и `random-float(100) < CLIMATE_DEATH`. Перед смертью увеличивается счётчик `mammothsKilledByClimateChange`.
4. **Случайная смерть:** `random-float(100) < RANDOM_DEATH`.

Охота не входит сюда: людей-охотников обрабатывает `Human.hunt` и счётчик `mammothsKilledByHumans`.

### `hatch()`

Возвращает нового `Mammoth` в той же точке, с тем же направлением и возрастом 0.

### `getColor()`

Возвращает коричневый цвет `(150, 75, 0)`.
