# Mammoths — техническая документация

Модель «охотники и мамонты» на карте Америки; Java-реализация модели NetLogo. Один тик равен одному месяцу.

## Сборка и запуск

- Требуется JDK 21 и Apache Ant.
- `ant jar` — сборка в `dist/Mammoths.jar`; `ant run` — запуск.
- Точка входа: `mammoths.Main`.

## Структура проекта

```
build.xml, manifest.mf, nbproject/   описание Ant-проекта
src/mammoths/                        Main
src/mammoths/simulation/             Simulation, Parameters, Population, Climate, SpawnArea
src/mammoths/world/                  World, Cell, TerrainType, MapLoader
src/mammoths/creatures/              Creature, Mammoth, Human
src/mammoths/util/                   Config, RandomUtil
src/mammoths/ui/                     Window, WorldPanel, PlotPanel, SpawnEditorDialog, SpawnPreviewPanel
src/mammoths/resources/              статические переменные, тд
doc/                                 документация
```

## Классы

| Группа | Класс | Описание |
|---|---|---|
| Запуск | [Main](classes/Main.md) | Точка входа |
| Модель | [Simulation](classes/Simulation.md) | `setup()` и `go()` |
| | [Parameters](classes/Parameters.md) | Значения слайдеров |
| | [Config](classes/Config.md) | Чтение `mammoths.properties` |
| | [RandomUtil](classes/RandomUtil.md) | Генератор случайных чисел |
| Мир | [World](classes/World.md) | Сетка клеток и поиск существ |
| | [Cell](classes/Cell.md) | Клетка |
| | [TerrainType](classes/TerrainType.md) | Типы местности |
| | [MapLoader](classes/MapLoader.md) | Загрузка карты из PNG |
| | [Climate](classes/Climate.md) | Деградация суши |
| Существа | [Population](classes/Population.md) | Список существ, счётчики, порядок ходов |
| | [Creature](classes/Creature.md) | Базовый класс существа |
| | [Mammoth](classes/Mammoth.md) | Мамонт |
| | [Human](classes/Human.md) | Человек |
| Интерфейс | [Window](classes/Window.md) | Главное окно |
| | [WorldPanel](classes/WorldPanel.md) | Отрисовка мира |
| | [PlotPanel](classes/PlotPanel.md) | График |
| | SpawnEditorDialog, SpawnPreviewPanel | Редактор места появления людей: карта, центр, радиус; применяется кнопкой Save |
| Model | SpawnArea | Круг появления людей (центр, радиус) |

## Зависимости классов

```
Main -> Window -> Simulation -> World -> Cell -> TerrainType
                       |          ^
                       |        MapLoader
                       +-> Population -> Creature <- Mammoth, Human
                       +-> Climate
                       +-> Parameters
Config и RandomUtil используются всеми классами модели.
```

## Один тик (`Simulation.go`)

1. `Climate.degradeLand()`
2. `Population.stepMammoths()`
3. `Population.stepHumans()`
4. `Population.dieNaturally()` (люди, затем мамонты)
5. `Population.ageAll()`
6. `Population.removeDead()`

В шагах 2–4 существа обрабатываются в случайном порядке по снимку списка; убитые пропускаются, родившиеся в этом тике не ходят.

## Конфигурация

Все константы модели хранятся в `src/mammoths/resources/mammoths.properties`: размер мира, значения и диапазоны слайдеров, правила движения, параметры видов, окна.


## Глоссарий

| Термин | Значение |
|---|---|
| Тик | Один шаг симуляции, равен одному месяцу модельного времени |
| Клетка (`Cell`) | Квадрат сетки мира; в NetLogo — patch |
| Существо (`Creature`) | Мамонт или человек; в NetLogo — turtle |
| Вид (breed) | Класс существа: `Mammoth` или `Human` |
| `heading` | Направление в градусах: 0 — север, 90 — восток, по часовой стрелке |
| Суша | Клетка типа `LAND` или `DEGRADED_LAND` |
| Плотность (`density`) | Число существ своего вида в своей и 8 соседних клетках, делённое на 9 |
| Шанс в % | Событие происходит, если `random(100)` (или `random-float 100`) меньше значения |
| Оседлость | Состояние человека, при котором он перестаёт двигаться |

## Соглашения

- Направление (`heading`) как в NetLogo: 0 — север, 90 — восток, по часовой стрелке.
- Координата `y` мира растёт вверх, на экране вниз (преобразование в `WorldPanel`).
- Мир не замкнут: координаты клеток `0 .. size-1`.
- Клетка точки `(x, y)`: `floor(coordinate + 0.5)`.
