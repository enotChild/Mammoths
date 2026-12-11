# Mammoths — technická dokumentácia

Model „lovci a mamuty“ na mape Ameriky; implementácia modelu NetLogo v Jave. Jeden tik zodpovedá jednému mesiacu.

## Build a spustenie

- Vyžaduje sa JDK 21 a Apache Ant.
- `ant jar` — build do `dist/Mammoths.jar`; `ant run` — spustenie.
- Vstupný bod: `mammoths.Main`.

## Štruktúra projektu

```
build.xml, manifest.mf, nbproject/   popis Ant projektu
src/mammoths/                        Main
src/mammoths/simulation/             Simulation, Parameters, Population, Climate, SpawnArea
src/mammoths/world/                  World, Cell, TerrainType, MapLoader
src/mammoths/creatures/              Creature, Mammoth, Human
src/mammoths/util/                   Config, RandomUtil
src/mammoths/ui/                     Window, WorldPanel, PlotPanel, SpawnEditorDialog, SpawnPreviewPanel
src/mammoths/resources/              statické premenné, atď.
doc/                                 dokumentácia (RU)
doc_SK/                              dokumentácia (SK)
```

## Triedy

| Skupina | Trieda | Popis |
|---|---|---|
| Štart | [Main](classes/Main.md) | Vstupný bod |
| Model | [Simulation](classes/Simulation.md) | `setup()` a `go()` |
| | [Parameters](classes/Parameters.md) | Hodnoty sliderov |
| | [Config](classes/Config.md) | Čítanie `mammoths.properties` |
| | [RandomUtil](classes/RandomUtil.md) | Generátor náhodných čísel |
| Svet | [World](classes/World.md) | Mriežka buniek a vyhľadávanie tvorov |
| | [Cell](classes/Cell.md) | Bunka |
| | [TerrainType](classes/TerrainType.md) | Typy terénu |
| | [MapLoader](classes/MapLoader.md) | Načítanie mapy z PNG |
| | [Climate](classes/Climate.md) | Degradácia pevniny |
| Tvory | [Population](classes/Population.md) | Zoznam tvorov, počítadlá, poradie ťahov |
| | [Creature](classes/Creature.md) | Základná trieda tvora |
| | [Mammoth](classes/Mammoth.md) | Mamut |
| | [Human](classes/Human.md) | Človek |
| Rozhranie | [Window](classes/Window.md) | Hlavné okno |
| | [WorldPanel](classes/WorldPanel.md) | Vykresľovanie sveta |
| | [PlotPanel](classes/PlotPanel.md) | Graf |
| | SpawnEditorDialog, SpawnPreviewPanel | Editor miesta objavenia ľudí: mapa, stred, polomer; použije sa tlačidlom Save |
| Model | SpawnArea | Kruh objavenia ľudí (stred, polomer) |

## Závislosti tried

```
Main -> Window -> Simulation -> World -> Cell -> TerrainType
                       |          ^
                       |        MapLoader
                       +-> Population -> Creature <- Mammoth, Human
                       +-> Climate
                       +-> Parameters
Config a RandomUtil používajú všetky triedy modelu.
```

## Jeden tik (`Simulation.go`)

1. `Climate.degradeLand()`
2. `Population.stepMammoths()`
3. `Population.stepHumans()`
4. `Population.dieNaturally()` (ľudia, potom mamuty)
5. `Population.ageAll()`
6. `Population.removeDead()`

V krokoch 2–4 sa tvory spracúvajú v náhodnom poradí podľa snapshotu zoznamu; zabité sa preskakujú, tvory narodené v tomto tiku nechodia.

## Konfigurácia

Všetky konštanty modelu sú v `src/mammoths/resources/mammoths.properties`: veľkosť sveta, hodnoty a rozsahy sliderov, pravidlá pohybu, parametre druhov, okna.

## Slovník pojmov

| Pojem | Význam |
|---|---|
| Tik | Jeden krok simulácie, rovná sa jednému mesiacu modelového času |
| Bunka (`Cell`) | Štvorec mriežky sveta; v NetLogo — patch |
| Tvor (`Creature`) | Mamut alebo človek; v NetLogo — turtle |
| Druh (breed) | Trieda tvora: `Mammoth` alebo `Human` |
| `heading` | Smer v stupňoch: 0 — sever, 90 — východ, v smere hodinových ručičiek |
| Pevnina | Bunka typu `LAND` alebo `DEGRADED_LAND` |
| Hustota (`density`) | Počet tvorov vlastného druhu vo vlastnej a 8 susedných bunkách, delený 9 |
| Šanca v % | Udalosť nastane, ak je `random(100)` (alebo `random-float 100`) menšie ako hodnota |
| Usadenie (settled) | Stav človeka, v ktorom sa prestane hýbať |

## Konvencie

- Smer (`heading`) ako v NetLogo: 0 — sever, 90 — východ, v smere hodinových ručičiek.
- Súradnica `y` sveta rastie nahor, na obrazovke nadol (prepočet je vo `WorldPanel`).
- Svet nie je zacyklený: súradnice buniek `0 .. size-1`.
- Bunka bodu `(x, y)`: `floor(coordinate + 0.5)`.
