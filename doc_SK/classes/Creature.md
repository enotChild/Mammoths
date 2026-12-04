# Creature

## Účel

Spoločný základ všetkých živých tvorov modelu. Obsahuje to, čo majú človek a mamut rovnaké: polohu, smer, vek, pohyb, reprodukciu, výpočet hustoty a smrť. Druhy sa líšia iba pravidlami ťahu a smrti, ktoré implementujú potomkovia.

## Miesto v architektúre

- Abstraktná trieda; potomkovia — `Mammoth` a `Human`.
- Vytvára sa cez `Population.add`; cez ňu sa rodia aj nové tvory.
- Používa `World` (pevnina, bunky) a `Population` (narodenie).
- Číta ju `WorldPanel` (poloha, veľkosť, farba).

## Stav

| Pole | Typ | Význam |
|---|---|---|
| `x`, `y` | double | Presné súradnice |
| `heading` | double | Smer v stupňoch `[0, 360)` (0 — sever, 90 — východ) |
| `age` | int | Vek v mesiacoch |
| `alive` | boolean | Príznak života |
| `population`, `world` | | Referencie na kontext |
| `SIZE` | `creature.size` | Veľkosť pri vykresľovaní (v bunkách) |
| `WIGGLE` | `move.wiggle` | Maximálna náhodná odchýlka smeru, stupne |
| `TURN` | `move.turnAwayFromOcean` | Krok otočenia od oceánu, stupne |
| `MAX_TURNS` | `move.maxTurns` | Maximum otočení pri hľadaní pevniny |

## Čo musí definovať potomok

| Metóda | Čo má robiť |
|---|---|
| `step()` | Všetko, čo druh robí za tik (pohyb, lov, reprodukcia) |
| `dieNaturally()` | Kontroly smrti zo staroby, preplnenosti atď. |
| `hatch()` | Vytvoriť nového tvora rovnakého druhu v tomto bode s vekom 0 |
| `getColor()` | Farba na vykreslenie |

## Metódy

### `move(dist)`

Pohyb o vzdialenosť `dist` s blúdením a obchádzaním oceánu.

1. **Blúdenie.** `heading += random(WIGGLE) - random(WIGGLE)`. Rozdiel dvoch rovnomerných veličín dáva odchýlku od `-WIGGLE` do `+WIGGLE` s najväčšou pravdepodobnosťou okolo nuly, teda tvor v priemere ide rovno.
2. **Voľba smeru otáčania.** Náhodne `-TURN` alebo `+TURN`, raz na celé volanie.
3. **Hľadanie pevniny.** Až `MAX_TURNS`-krát: ak vpredu vo vzdialenosti `dist` nie je pevnina (`isLandAhead`), `heading += turn`. Pri predvolených hodnotách (10° a 72-krát) môže tvor obísť celý kruh dvakrát.
4. **Krok.** Ak je po otočeniach vpredu pevnina, `forward(dist)`. Inak tvor ostane na mieste.

### `isLandAhead(dist)` (private)

Vypočíta bod `(x + dist·sin(heading), y + dist·cos(heading))` a opýta sa `World.isLandAt`. Sínus pre `x` a kosínus pre `y`, lebo 0° je sever, nie východ.

### `forward(dist)` (private)

Odstráni tvora z bunky, posunie súradnice, umiestni do novej bunky. Poradie je dôležité: bunka sa určuje podľa aktuálnych súradníc.

### `reproduce(minAge, birthRate)`

Ak `age >= minAge` a `random(100) < birthRate`, vytvorí `hatch()` a pridá ho do `Population`. Teda šanca na narodenie je `birthRate` % za tik pre každého dospelého tvora.

### `density()`

Spočíta tvory **tej istej triedy** v bunke tvora a v 8 susedných, vydelí 9. Zahŕňa aj samotného tvora. Hodnota `1.0` znamená, že na každej z deviatich buniek je v priemere jeden tvor. Ak je hodnota nad prahom (`crowdDensity`), rastie šanca smrti.

### `face(other)`

Natočí tvora k inému: `heading = atan2(dx, dy)` v stupňoch, normalizované do `[0, 360)`. Ak sú súradnice rovnaké, smer sa nemení (v NetLogo sa v tomto prípade tiež nemení).

### `distanceTo(other)`

Euklidovská vzdialenosť medzi presnými súradnicami.

### `die()`

Nastaví `alive = false` a hneď odstráni tvora z bunky, takže sa prestane zohľadňovať pri love a hustote. Opakované volanie nerobí nič. Zo zoznamu `Population` tvor zmizne neskôr, v `removeDead()`.

### `ageOneMonth()`

`age++`.

### `normalize(angle)` (private static)

Privedie uhol do `[0, 360)`.

## Obmedzenia

- Ak v okolí nie je pevnina v rámci otočení, tvor sa nehýbe.
- Hustota sa počíta podľa triedy, nie podľa `instanceof`; pri nových druhoch je to treba zohľadniť.
