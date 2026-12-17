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
src/mammoths/world/                  World, Cell, TerrainType, MapLoader, LandMap, LandType, MapLibrary
src/mammoths/creatures/              Creature, Mammoth, Human
src/mammoths/util/                   Config, RandomUtil
src/mammoths/ui/                     Window, WorldPanel, PlotPanel, SpawnEditorDialog, SpawnPreviewPanel,
                                     MapEditorDialog, MapEditorPanel
src/mammoths/resources/              americas.png, mammoths.properties (статические переменные, тд)
src/mammoths/resources/maps/         карты из редактора, *.map
doc/                                 документация
```

## Классы

| Группа | Класс | Описание |
|---|---|---|
| Запуск | [Main](classes/Main.md) | Точка входа |
| Модель | [Simulation](classes/Simulation.md) | `setup()` и `go()`, выбранная карта и круг спавна |
| | [SpawnArea](classes/SpawnArea.md) | Круг появления людей (центр, радиус) |
| | [Parameters](classes/Parameters.md) | Значения слайдеров |
| | [Config](classes/Config.md) | Чтение `mammoths.properties` |
| | [RandomUtil](classes/RandomUtil.md) | Генератор случайных чисел |
| Мир | [World](classes/World.md) | Сетка клеток и поиск существ |
| | [Cell](classes/Cell.md) | Клетка |
| | [TerrainType](classes/TerrainType.md) | Типы местности |
| | [MapLoader](classes/MapLoader.md) | Загрузка карты из PNG или из файла `.map` |
| | [LandMap](classes/LandMap.md) | Маска суши, превращение контура в сушу, формат `.map` |
| | [LandType](classes/LandType.md) | Символы формата `.map` |
| | [MapLibrary](classes/MapLibrary.md) | Папка сохранённых карт, список валидных |
| | [Climate](classes/Climate.md) | Деградация суши |
| Существа | [Population](classes/Population.md) | Список существ, счётчики, порядок ходов |
| | [Creature](classes/Creature.md) | Базовый класс существа |
| | [Mammoth](classes/Mammoth.md) | Мамонт |
| | [Human](classes/Human.md) | Человек |
| Интерфейс | [Window](classes/Window.md) | Главное окно |
| | [WorldPanel](classes/WorldPanel.md) | Отрисовка мира |
| | [PlotPanel](classes/PlotPanel.md) | График |
| | [SpawnEditorDialog](classes/SpawnEditorDialog.md) | Окно настройки спавна людей |
| | [SpawnPreviewPanel](classes/SpawnPreviewPanel.md) | Карта с кругом спавна |
| | [MapEditorDialog](classes/MapEditorDialog.md) | Окно рисования, сохранения и открытия карт |
| | [MapEditorPanel](classes/MapEditorPanel.md) | Холст с сеткой для рисования контура |

## Зависимости классов

```
Main -> Window -> Simulation -> World -> Cell -> TerrainType
         |  |          |          ^
         |  |          |        MapLoader -> LandMap -> LandType
         |  |          +-> MapLibrary -> LandMap
         |  |          +-> SpawnArea
         |  |          +-> Population -> Creature <- Mammoth, Human
         |  |          +-> Climate
         |  |          +-> Parameters
         |  +-> SpawnEditorDialog -> SpawnPreviewPanel -> SpawnArea
         +----> MapEditorDialog -> MapEditorPanel, MapLibrary, LandMap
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

Ключи, связанные с картами и редакторами:

| Ключ | Значение по умолчанию | Смысл |
|---|---|---|
| `world.size` | 97 | Сторона поля в клетках; карты `.map` должны быть такого размера |
| `world.map` | `/mammoths/resources/americas.png` | Карта по умолчанию |
| `map.dir` | `src/mammoths/resources/maps` | Папка сохранённых карт (путь от папки запуска) |
| `human.startMaxX` | 10 | Область, из которой вычисляется круг спавна по умолчанию |
| `spawn.editor.cellSize` | 6 | Размер клетки в редакторе спавна, пиксели |
| `map.editor.cellSize` | 7 | Размер клетки в редакторе карт, пиксели |

## Редакторы

Оба редактора открываются кнопками на левой панели главного окна. Пока редактор открыт, симуляция остановлена. После сохранения новое поле создаётся сразу (`setup`).

### Редактор спавна (`spawn editor`)

Показывает поле и круг, в котором появляются люди.

- Центр задаётся кликом по карте или числами `x`, `y`. Центр должен быть на суше: на воду поставить нельзя.
- Радиус меняется числом `radius`.
- Люди появляются на клетках суши внутри круга; вода внутри круга пропускается.
- Круг по умолчанию вычисляется из прежнего правила «суша при `x <= 10`»: центр `(5, 88)`, радиус 8.
- `Save` применяет круг, `Cancel` отменяет.

Подробнее: [SpawnArea](classes/SpawnArea.md), [SpawnEditorDialog](classes/SpawnEditorDialog.md).

### Редактор карт (`map editor`)

Поле того же размера, что и мир, закрытое чёрной сеткой.

1. Левой кнопкой мыши обведите замкнутую линию: клик меняет клетку, перетаскивание рисует линию. Если штрих начат на закрашенной клетке, он стирает.
2. Введите имя карты (буквы, цифры, пробел, `_`, `-`, до 40 символов).
3. Нажмите `Save`. Программа проверяет, что линия замкнута: всё внутри неё и сама линия становятся сушей, остальное океаном. Если линия не замкнута, показывается предупреждение. Если карта с таким именем уже есть, спрашивается подтверждение перезаписи.
4. Сохранённая карта выбирается и применяется сразу.

Чтобы изменить сохранённую карту, выберите её в списке `saved maps` и нажмите `Open`: она появится как контур. Озёра внутри суши и острова меньше трёх клеток нарисовать нельзя; если они есть, при открытии будет предупреждение.

Подробнее: [MapEditorDialog](classes/MapEditorDialog.md), [MapEditorPanel](classes/MapEditorPanel.md), [LandMap](classes/LandMap.md).

### Список карт в главном окне

Выпадающий список `map` показывает `americas (default)` и все валидные карты из папки `map.dir`. Выбор карты сразу меняет поле. Выбранная карта не запоминается между запусками: при старте всегда загружается `americas`.

Карта считается валидной, если файл `имя.map` читается и имеет размер поля (97 × 97). Невалидные файлы в список не попадают. Подробнее: [MapLibrary](classes/MapLibrary.md).

## Формат файла `.map`

Текстовый файл, который пишет редактор и читает `MapLoader` (через `LandMap`).

```
# Mammoths map 97x97
# X = land, . = ocean, first line is the north
# DON`T EDIT BY HAND. ONLY FOR PROGRAM LandMap.java
.............XXXXXX.........
...........XXXXXXXXXX.......
# enot
```

- Строки на `#`  — комментарии; пустые строки пропускаются.
- Остальные строки — ровно 97 строк по 97 символов: `X` — суша, `.` — океан.
- Первая строка — северный ряд.

Файл можно положить в папку `map.dir` вручную: если он правильного размера, он появится в списке.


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
| Круг спавна (`SpawnArea`) | Круг, где при `setup` появляются люди; учитывается только суша внутри него |
| Контур | Линия, нарисованная в редакторе карт; всё, что она замыкает, становится сушей |
| Карта `.map` | Текстовый файл с маской суши и океана размера поля |

## Соглашения

- Направление (`heading`) как в NetLogo: 0 — север, 90 — восток, по часовой стрелке.
- Координата `y` мира растёт вверх, на экране вниз (преобразование в `WorldPanel`).
- Мир не замкнут: координаты клеток `0 .. size-1`.
- Клетка точки `(x, y)`: `floor(coordinate + 0.5)`.
