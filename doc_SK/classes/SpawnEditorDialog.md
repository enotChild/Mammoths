# SpawnEditorDialog

## Účel

Okno nastavenia objavenia ľudí: zobrazuje pole a umožňuje meniť polomer a stred kruhu. Stred musí ležať na pevnine. Tlačidlo `Save` aplikuje kruh na hlavné pole.

## Miesto v architektúre

- Potomok `JDialog` (modálne). Otvára sa z `Window.openSpawnEditor()` tlačidlom `spawn editor`.
- Obsahuje `SpawnPreviewPanel`.
- Pracuje so `SpawnArea`, `World`, `Cell`.
- Výsledok odovzdáva cez `Consumer<SpawnArea>`, o simulácii nič nevie.

## Stav

| Pole | Význam |
|---|---|
| `world` | Svet (iba na čítanie) |
| `preview` | Panel s mapou |
| `xSpinner`, `ySpinner`, `radiusSpinner` | Polia stredu a polomeru |
| `infoLabel` | Počet buniek pevniny v kruhu |
| `area` | Aktuálny (ešte neuložený) kruh |
| `updating` | Príznak: polia aktualizuje program, obslužné funkcie nereagujú |

## Ako používať

1. Stred: kliknúť na mapu alebo zadať `x` a `y`.
2. Polomer: zmeniť hodnotu `radius`.
3. `Save` — prijať, `Cancel` — zatvoriť bez zmien.

## Metódy

### Konštruktor

Prijíma vlastníka, svet, počiatočný kruh a obslužnú funkciu uloženia. Vytvorí polia (hranice `x` a `y` sú rozmery poľa), pripojí obslužné funkcie, zostaví rozloženie (mapa v strede, panel nástrojov vpravo hore) a zavolá `refresh()`.

`Save` zavolá obslužnú funkciu s aktuálnym `area` a zatvorí okno. Vo `Window` obslužná funkcia uloží kruh do `Simulation` a zavolá `setup`.

### `onCenterTyped()`, `setCenter(x, y)` (private)

Stred možno zadať vstupom alebo klikom, ďalej je cesta jedna — `setCenter`:

- bunka mimo poľa alebo oceán: správa „stred vo vode“, `refresh()` vráti predchádzajúce hodnoty;
- pevnina: `area = area.withCenter(x, y)` a `refresh()`.

### `refresh()` (private)

Uvedie všetko do súladu s aktuálnym `area`: hodnoty polí, popis s počtom buniek pevniny (`SpawnArea.landCells`) a obrázok.

## Poznámky

- Príznak `updating` je potrebný, lebo `setValue` poľa volá jeho obslužnú funkciu zmeny; bez príznaku by sa `refresh()` spúšťal sám.
- Upozornenie pri zadaní vody sa vyvolá z obslužnej funkcie poľa, preto pri zadávaní čísla po číslicach sa môže objaviť na medzihodnote (pri zadaní „12“ najprv „1“).
- Parameter vlastníka má typ `java.awt.Window` (nie `mammoths.ui.Window`): názov triedy z rovnakého balíka je prekrytý importom.
- Kruh sa aplikuje iba pri `Save`: medzihodnoty na simuláciu nepôsobia.
