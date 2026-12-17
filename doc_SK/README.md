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
src/mammoths/world/                  World, Cell, TerrainType, MapLoader, LandMap, LandType, MapLibrary
src/mammoths/creatures/              Creature, Mammoth, Human
src/mammoths/util/                   Config, RandomUtil
src/mammoths/ui/                     Window, WorldPanel, PlotPanel, SpawnEditorDialog, SpawnPreviewPanel,
                                     MapEditorDialog, MapEditorPanel
src/mammoths/resources/              americas.png, mammoths.properties (statické premenné, atď.)
src/mammoths/resources/maps/         mapy z editora, *.map
doc/                                 dokumentácia (RU)
doc_SK/                              dokumentácia (SK)
```

## Triedy

| Skupina | Trieda | Popis |
|---|---|---|
| Štart | [Main](classes/Main.md) | Vstupný bod |
| Model | [Simulation](classes/Simulation.md) | `setup()` a `go()`, vybraná mapa a kruh objavenia |
| | [SpawnArea](classes/SpawnArea.md) | Kruh objavenia ľudí (stred, polomer) |
| | [Parameters](classes/Parameters.md) | Hodnoty sliderov |
| | [Config](classes/Config.md) | Čítanie `mammoths.properties` |
| | [RandomUtil](classes/RandomUtil.md) | Generátor náhodných čísel |
| Svet | [World](classes/World.md) | Mriežka buniek a vyhľadávanie tvorov |
| | [Cell](classes/Cell.md) | Bunka |
| | [TerrainType](classes/TerrainType.md) | Typy terénu |
| | [MapLoader](classes/MapLoader.md) | Načítanie mapy z PNG alebo zo súboru `.map` |
| | [LandMap](classes/LandMap.md) | Maska pevniny, premena obrysu na pevninu, formát `.map` |
| | [LandType](classes/LandType.md) | Symboly formátu `.map` |
| | [MapLibrary](classes/MapLibrary.md) | Priečinok uložených máp, zoznam platných |
| | [Climate](classes/Climate.md) | Degradácia pevniny |
| Tvory | [Population](classes/Population.md) | Zoznam tvorov, počítadlá, poradie ťahov |
| | [Creature](classes/Creature.md) | Základná trieda tvora |
| | [Mammoth](classes/Mammoth.md) | Mamut |
| | [Human](classes/Human.md) | Človek |
| Rozhranie | [Window](classes/Window.md) | Hlavné okno |
| | [WorldPanel](classes/WorldPanel.md) | Vykresľovanie sveta |
| | [PlotPanel](classes/PlotPanel.md) | Graf |
| | [SpawnEditorDialog](classes/SpawnEditorDialog.md) | Okno nastavenia objavenia ľudí |
| | [SpawnPreviewPanel](classes/SpawnPreviewPanel.md) | Mapa s kruhom objavenia |
| | [MapEditorDialog](classes/MapEditorDialog.md) | Okno kreslenia, ukladania a otvárania máp |
| | [MapEditorPanel](classes/MapEditorPanel.md) | Plátno s mriežkou na kreslenie obrysu |

## Závislosti tried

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

Kľúče súvisiace s mapami a editormi:

| Kľúč | Predvolená hodnota | Význam |
|---|---|---|
| `world.size` | 97 | Strana poľa v bunkách; mapy `.map` musia mať takú veľkosť |
| `world.map` | `/mammoths/resources/americas.png` | Predvolená mapa |
| `map.dir` | `src/mammoths/resources/maps` | Priečinok uložených máp (cesta od priečinka spustenia) |
| `human.startMaxX` | 10 | Oblasť, z ktorej sa vypočíta predvolený kruh objavenia |
| `spawn.editor.cellSize` | 6 | Veľkosť bunky v editore objavenia, pixely |
| `map.editor.cellSize` | 7 | Veľkosť bunky v editore máp, pixely |

## Editory

Oba editory sa otvárajú tlačidlami na ľavom paneli hlavného okna. Kým je editor otvorený, simulácia je zastavená. Po uložení sa nové pole vytvorí hneď (`setup`).

### Editor objavenia (`spawn editor`)

Zobrazuje pole a kruh, v ktorom sa objavujú ľudia.

- Stred sa zadáva kliknutím na mapu alebo číslami `x`, `y`. Stred musí byť na pevnine: na vodu sa umiestniť nedá.
- Polomer sa mení číslom `radius`.
- Ľudia sa objavujú na bunkách pevniny vnútri kruhu; voda vnútri kruhu sa preskakuje.
- Predvolený kruh sa vypočíta z predchádzajúceho pravidla „pevnina pri `x <= 10`“: stred `(5, 88)`, polomer 8.
- `Save` kruh aplikuje, `Cancel` zruší.

Podrobnejšie: [SpawnArea](classes/SpawnArea.md), [SpawnEditorDialog](classes/SpawnEditorDialog.md).

### Editor máp (`map editor`)

Pole rovnakej veľkosti ako svet, zakryté čiernou mriežkou.

1. Ľavým tlačidlom myši obkreslite uzavretú čiaru: kliknutie mení bunku, ťahanie kreslí čiaru. Ak ťah začal na zafarbenej bunke, maže.
2. Zadajte meno mapy (písmená, číslice, medzera, `_`, `-`, najviac 40 znakov).
3. Stlačte `Save`. Program skontroluje, či je čiara uzavretá: všetko vnútri nej a samotná čiara sa stanú pevninou, ostatné oceánom. Ak čiara nie je uzavretá, zobrazí sa upozornenie. Ak mapa s takým menom už existuje, pýta sa potvrdenie prepísania.
4. Uložená mapa sa vyberie a aplikuje hneď.

Ak chcete zmeniť uloženú mapu, vyberte ju v zozname `saved maps` a stlačte `Open`: zobrazí sa ako obrys. Jazerá vnútri pevniny a ostrovy menšie ako tri bunky nakresliť nemožno; ak existujú, pri otvorení sa zobrazí upozornenie.

Podrobnejšie: [MapEditorDialog](classes/MapEditorDialog.md), [MapEditorPanel](classes/MapEditorPanel.md), [LandMap](classes/LandMap.md).

### Zoznam máp v hlavnom okne

Rozbaľovací zoznam `map` zobrazuje `americas (default)` a všetky platné mapy z priečinka `map.dir`. Výber mapy hneď zmení pole. Vybraná mapa sa medzi spusteniami neukladá: pri štarte sa vždy načíta `americas`.

Mapa sa považuje za platnú, ak sa súbor `meno.map` dá prečítať a má veľkosť poľa (97 × 97). Neplatné súbory sa do zoznamu nedostanú. Podrobnejšie: [MapLibrary](classes/MapLibrary.md).

## Formát súboru `.map`

Textový súbor, ktorý zapisuje editor a číta `MapLoader` (cez `LandMap`).

```
# Mammoths map 97x97
# X = land, . = ocean, first line is the north
# DON`T EDIT BY HAND. ONLY FOR PROGRAM LandMap.java
.............XXXXXX.........
...........XXXXXXXXXX.......
# enot
```

- Riadky začínajúce `#` sú komentáre; prázdne riadky sa preskakujú.
- Ostatné riadky — presne 97 riadkov po 97 znakov: `X` — pevnina, `.` — oceán.
- Prvý riadok je severný rad.

Súbor možno do priečinka `map.dir` vložiť ručne: ak má správnu veľkosť, objaví sa v zozname.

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
| Kruh objavenia (`SpawnArea`) | Kruh, v ktorom sa pri `setup` objavujú ľudia; počíta sa iba pevnina vnútri |
| Obrys | Čiara nakreslená v editore máp; všetko, čo uzatvára, sa stane pevninou |
| Mapa `.map` | Textový súbor s maskou pevniny a oceánu veľkosti poľa |

## Konvencie

- Smer (`heading`) ako v NetLogo: 0 — sever, 90 — východ, v smere hodinových ručičiek.
- Súradnica `y` sveta rastie nahor, na obrazovke nadol (prepočet je vo `WorldPanel`).
- Svet nie je zacyklený: súradnice buniek `0 .. size-1`.
- Bunka bodu `(x, y)`: `floor(coordinate + 0.5)`.
- P.S 
- doc_SK/classes translated by claude and deepl