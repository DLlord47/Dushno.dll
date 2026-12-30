# Dushno.dll — инвентаризация источников (этап 0)

Дата: 2026-12-20. Статус: собрано; по спорным пунктам нужно решение пользователя (см. §6).

Обозначения: **взять** — копируем с минимальной адаптацией (имя/цвет/требования); **переделать** — берём спрайт/идею/логику, требования и характеристики меняем; **референс** — код недоступен или не подходит, используем только как образец.

---

## 1. Ванильные карты Серпуло

### 1.1 Где лежат

- `D:\SteamLibrary\steamapps\common\Mindustry\jre\desktop.jar` (игра v160.8):
  - `maps/serpulo/*.msav` — **32 именованные карты** секторов;
  - `maps/serpulo/hidden/*.msav` — **46 карт** с числовыми id (скрытые/секретные карты);
  - `maps/default/*` (19) и `maps/erekir/*` (17) — не наши, Эрекир не трогаем.
- Извлечено в `D:\homework\_vanilla_maps\maps\serpulo\` (32) и `D:\homework\_vanilla_maps\maps\serpulo\hidden\` (46).
- `D:\SteamLibrary\steamapps\common\Mindustry\zipdata.zip` — **пользовательские данные** (70 сейвов `sector-serpulo-*.msav`, старые моды, чертежи, личные карты), это **не** ванильные карты.
- `D:\минда карты\` — 9 пользовательских `.msav` (см. §1.4).
- Написан парсер `.msav` (v11/v13): `C:\Users\dlord\AppData\Local\Temp\opencode\msav\MsavOre.java`. Полный отчёт по рудам всех 78 карт: `C:\Users\dlord\AppData\Local\Temp\opencode\msav\serpulo_ores.txt`.
- «Торий = N» ниже — число тайлов руды `ore-thorium` в слое руды карты (мера запаса).

### 1.2 Как пресеты связаны с картами

- `new SectorPreset(name, planet, id)` → `FileMapGenerator(name)` → файл `maps/serpulo/<name>.msav`: **имя пресета = имя файла карты** (проверено по `SectorPreset.java` v160.8).
- В `desktop.jar` v160.8 класс `mindustry.content.SectorPresets` содержит **29 пресетов Серпуло**; им соответствуют 29 из 32 именованных карт.
- **3 именованные карты не привязаны ни к одному пресету:**
  - `cruxscape.msav` — 414×414, тория 688, локализованного имени в bundle нет (похоже на секрет/наследие);
  - `fallenVessel.msav` — 597×597, тория 551, `sector.fallenVessel.name = Fallen Vessel`;
  - `geothermalStronghold.msav` — 470×470, тория 219, `sector.geothermalStronghold.name = Geothermal Stronghold`.

### 1.3 Именованные карты (32): руды и пресеты

Сортировка по убыванию тория. `diff`/`cw` — сложность и `captureWave` пресета (для карт без пресета — «—»).

| Карта (= имя пресета) | Название в игре | Размер | Торий | diff / cw | Прочие руды (тайлы) |
|---|---|---|---|---|---|
| `cruxscape` | *(нет пресета)* | 414×414 | 688 | — | coal 1011, copper 1007, lead 1469, titanium 942 |
| `fallenVessel` | *(нет пресета)* Fallen Vessel | 597×597 | 551 | — | coal 946, copper 749, lead 1269, scrap 2742, titanium 693 |
| `planetaryTerminal` | Planetary Launch Terminal | 512×512 | 409 | 10 / — | coal 699, copper 551, lead 798, scrap 213, titanium 470 |
| `littoralShipyard` | Littoral Shipyard | 600×600 | 332 | 9 / — | coal 529, copper 467, lead 1589, scrap 241, titanium 563 |
| `nuclearComplex` | Nuclear Production Complex | 250×250 | 307 | 7 / 50 | coal 180, copper 283, lead 522, scrap 571, titanium 181 |
| `testingGrounds` | Testing Grounds | 300×300 | 293 | 7 / 33 | coal 256, copper 467, lead 552, scrap 1146, titanium 256 |
| `weatheredChannels` | Weathered Channels | 500×500 | 264 | 9 / 40 | coal 1181, copper 600, lead 662, scrap 304, titanium 417 |
| `geothermalStronghold` | *(нет пресета)* Geothermal Stronghold | 470×470 | 219 | — | coal 740, copper 746, lead 1033, scrap 334, titanium 395 |
| `mycelialBastion` | Mycelial Bastion | 300×300 | 178 | 8 / — | coal 350, copper 486, lead 683, scrap 67, titanium 252 |
| `extractionOutpost` | Extraction Outpost | 360×400 | 165 | 5 / — | coal 432, copper 542, lead 1323, titanium 104 |
| `coastline` | Humid Coastline | 432×432 | 158 | 5 / 30 | coal 294, copper 759, lead 866, titanium 194 |
| `impact0078` | Impact 0078 | 300×300 | 151 | 7 / 45 | coal 343, copper 787, lead 713, scrap 420, titanium 351 |
| `sunkenPier` | Sunken Pier | 450×450 | 141 | 8 / 50 | coal 41, copper 217, lead 249, titanium 217 |
| `overgrowth` | Overgrowth | 344×344 | 129 | 5 / — | coal 549, copper 399, lead 272, scrap 541, titanium 186 |
| `atolls` | Atolls | 432×432 | 112 | 7 / — | coal 461, copper 443, lead 545, titanium 212 |
| `navalFortress` | Naval Fortress | 400×400 | 86 | 8 / — | coal 509, copper 639, lead 783, titanium 333 |
| `desolateRift` | Desolate Rift | 110×400 | 73 | 8 / 18 | coal 203, copper 316, lead 246, scrap 175, titanium 439 |
| `tarFields` | Tar Fields | 260×260 | 42 | 5 / 40 | coal 140, copper 321, lead 190, scrap 230, titanium 153 |

**Без тория (14):** `biomassFacility` (coal/copper/lead/scrap), `crateredBattleground` (coal/copper/lead/scrap), `facility32m` (+titanium), `frontier` (coal/copper/lead/titanium), `frozenForest` (coal/copper/lead), `fungalPass` (coal/copper/lead), `groundZero` (copper/lead/scrap), `infestedCanyons` (+titanium), `perilousHarbor` (+titanium), `ruinousShores` (+scrap), `saltFlats` (+titanium), `stainedMountains` (+titanium), `taintedWoods` (+titanium), `windsweptIslands` (+titanium/scrap). Ни на одной из 32 именованных карт нет руд, отличных от ванильных (coal/copper/lead/scrap/titanium/thorium).

### 1.4 Скрытые карты (`hidden`, 46)

| id | Размер | Торий | id | Размер | Торий | id | Размер | Торий |
|---|---|---|---|---|---|---|---|---|
| 24 | 440×440 | 3928 | 133 | 418×418 | 2223 | 265 | 414×414 | 1753 |
| 263 «Polar Dome V1.4.5» | 480×480 | 1420 | 111 | 600×600 | 1166 | 27 | 600×600 | 1092 |
| 246 | 432×432 | 1088 | 254 | 430×430 | 1046 | 259 | 414×414 | 886 |
| 162 | 415×440 | 801 | 92 | 450×450 | 679 | 247 | 512×512 | 670 |
| 76 | 430×430 | 610 | 55 | 400×500 | 605 | 207 | 434×434 | 575 |
| 176 | 440×440 | 527 | 242 | 600×600 | 525 | 30 | 432×432 | 503 |
| 244 | 520×520 | 484 | 230 | 450×550 | 467 | 66 | 430×430 | 437 |
| 243 | 600×600 | 435 | 67 | 470×470 | 405 | 161 | 414×414 | 370 |
| 20 | 413×413 | 354 | 13 | 430×430 | 342 | 225 | 414×414 | 339 |
| 69 | 300×300 | 330 | 127 | 418×418 | 273 | 180 | 440×440 | 254 |
| 191 | 390×390 | 225 | 240 | 300×300 | 210 | 47 | 440×440 | 180 |
| 16 | 432×432 | 178 | 248 | 375×375 | 156 | 19 | 414×414 | 145 |
| 0 | 350×350 | 113 | 197 | 414×414 | 108 | 116 | 414×414 | 107 |
| 192 | 464×464 | 101 | 185 | 370×370 | 42 | 6 | 420×420 | 28 |
| 245 | 350×600 | 1 | 94 | 320×320 | 0 | 202 | 275×275 | 0 |
| 200 | 440×440 | 0 |  |  |  |  |  |  |

У 43 из 46 скрытых карт есть торий; суммарно это основной «банк» карт для переделки под уран/вольфрам.

### 1.5 «Минда карты» (`D:\минда карты`, 9 файлов)

| Файл | Что это |
|---|---|
| `111.msav` | версия hidden\111 (600×600) |
| `243.msav` | **совпадает с hidden\243.msav по MD5** |
| `244 (1).msav` | версия hidden\244 |
| `246 -Riverbed Frontier- ... (1).msav` | версия hidden\246 |
| `27 Rush Hour (1.1).msav` | версия hidden\27 |
| `Polar Dome V1.4.5.msav` | версия hidden\263 «Polar Dome V1.4.5» |
| `BB6 (1).msav` | отдельная карта, ванильного аналога не нашли |
| `Orbital_Crux_Tower_Terminal_216.msav` | отдельная карта, ванильного аналога не нашли |
| `(5.0)Little_ ?? MEGA Base.msav` | отдельная карта, ванильного аналога не нашли |

Вывод: «минда карты» — это в основном те же скрытые ванильные карты (частично другие версии), плюс 3 своих. Для кампании их можно использовать как «сложные сектора на ванильном контенте»; при переделке под уран/вольфрам правим слой руды.

### 1.6 Что это значит для переделки под уран

- Кандидаты «первые сюжетные сектора с торием» (по сложности пресета):
  - **diff 5:** `extractionOutpost` (165), `coastline` (158), `tarFields` (42), `overgrowth` (129);
  - **diff 7–8:** `impact0078` (151), `atolls` (112), `navalFortress` (86), `mycelialBastion` (178), `desolateRift` (73), `sunkenPier` (141);
  - **поздние:** `nuclearComplex` (307), `weatheredChannels` (264), `littoralShipyard` (332), `planetaryTerminal` (409);
  - без пресета: `fallenVessel` (551), `geothermalStronghold` (219), `cruxscape` (688).
- Новые руды на существующих картах сами не появятся: правим `.msav` (слой `ore` по индексам content-заголовка; рабочий парсер уже есть) либо догенерируем при загрузке сектора. Для скрытых карт и «минда карт» — то же самое.
- На картах нет вольфрама/урана — слой руды придётся дописывать (замена части тайлов тория/титана или добавление новых).

---

## 2. Готовые элементы из `ref_mods`

### 2.1 Юниты

#### Exogenesis (`AureusStratus-ExoGenesis-f173a5b`, JSON) — основной донор T6/T7

14 юнитов, 7 веток от ванильных T5; у всех 14 есть спрайты в `sprites/units/vanilla/<name>*.png`. Формат — чистый JSON (легко копировать и править).

| Ветка (родитель T5) | T6 (hp / броня / скорость / hitSize) | T7 | Примечание |
|---|---|---|---|
| Авиация (`eclipse`) | `twilight` (64 600 / 30 / 0.48 / 80) | `nadir` (174 000 / 60 / 0.45 / 90) | |
| Наземные, мех (`reign`) | `anvil` (78 600 / 35 / 0.30 / 40) | `fornax` (180 000 / 65 / 0.31 / 60) | |
| Пауки (`toxopid`) | `toxicity` (83 900 / 32 / 0.48 / 47) | `xenoct` (210 000 / 62 / 0.44 / 70) | |
| Поддержка/ховер (`oct`) | `hex` (80 000 / 17 / 0.84 / 85) | `colossus` (287 000 / 27 / 0.8 / 88) | |
| Флот (`navanax`) | `mariana` — **в игре «Glaucus»** (67 200 / 25 / 0.58 / 64) | `magnapinna` (137 200 / 37 / 0.50 / 77) | родитель T7 — `mariana` |
| Флот (`omura`) | `orca` (68 200 / 30 / 0.58 / 64) | `balaenoptera` (158 200 / 50 / 0.56 / 94) | |
| Пауки/поддержка (`corvus`) | `stella` (62 500 / 17 / 0.24 / 46) | `virgo` (97 000 / 35 / 0.20 / 56) | |

- Реконструкторы (`content/blocks/unit/`):
  - `advancer-reconstructor.json` — T5→T6: `eclipse→twilight`, `reign→anvil`, `toxopid→toxicity`, `oct→hex`, `omura→orca`, `navanax→mariana`, `corvus→stella`;
  - `placeholder-reconstructor.json` («Complexer Recontructor», 14×14, constructTime 8000, power 38, liquidCapacity 380) — T6→T7: `twilight→nadir`, `anvil→fornax`, `mariana→magnapinna`, `toxicity→xenoct`, `hex→colossus`, `orca→balaenoptera`, `stella→virgo`. Требования: silicon/2800, surge-alloy/2700, phase-fabric/1560, **voltirium-alloy/1000**, thorium/4000, graphite/3800, plastanium/3100, titanium/2980.
- Исследования в моде: T6 — graphite/1220, surge-alloy/1000, plastanium/940, phase-fabric/850, copper/1240, lead/1240, silicon/1300; T7 — graphite/1220, surge-alloy/1200, plastanium/940, phase-fabric/1000, **voltirium-alloy/1000**, copper/1540, lead/1540, silicon/1800.
- Материалы Exogenesis (25 предметов, 6 жидкостей) — см. §3.
- **Что делаем:** берём JSON и спрайты, меняем `research`/требования под наше дерево (voltirium-alloy и пр. → наши сверхпроводник/вольфрам/плутоний), при необходимости правим статы. Это закрывает T6 и T7 для всех 7 ванильных «пятёрок» (6 веток + вторая флотская).

#### MindusTrinity (`Arth0x-Mindustrinity-d796744`, JSON + hjson) — альтернативный T6

| Юнит | Тип | Родитель | hp | Броня | Скорость | hitSize | Дальность | Особенности |
|---|---|---|---|---|---|---|---|---|
| `leviathan` | naval | `omura` | 65 000 | 30 | 0.6 | 64 | 350 | |
| `impaler` | legs | `corvus` | 20 000 | 3 | 0.3 | 45 | 80 | |
| `atlas` | payload | `oct` | 50 000 | 45 | 0.75 | 75 | 180 | buildSpeed 15, payloadCapacity 5000, UnitSpawnAbility, EnergyField, RepairField, ShieldArc |
| `scylla` | legs | `toxopid` | 30 000 | 8 | 0.5 | 45 | 220 | |

- Файлы: `content/units/T6/{leviathan,impaler,atlas,scylla}.json`, спрайты `sprites/units/T6/<name>/*.png`.
- Производство: `content/blocks/unit/omega-reconstructor.json` (Reconstructor 11×11, power 75, constructTime 20000; silicon/5000, titanium/5000, infused-aether/1500, infused-iridium/1500, infused-vulcanite/1500 + cryoaether 4/с): `toxopid→scylla`, `reign→goliath`, `eclipse→smaug`, `oct→atlas`, `corvus→impaler`, `omura→leviathan`. (В моде есть и `goliath`, `smaug` — тоже T6.)
- **Что делаем:** пересекаются с Exogenesis по родителям (omura, corvus, oct, toxopid). Варианты: (а) не брать (Exogenesis уже даёт T6/T7 на те же ветки), (б) взять как T6, а Exogenesis-юниты этих веток сдвинуть на T7/T8, (в) взять как отдельные юниты T6–T8 для второй флотской/паучьей ветки. Требования `infused-aether/iridium/vulcanite` и жидкости `cryoaether` заменяем на наши.

#### Vanilla Expansion (`martian238vanilla-expansion-mod`, JSON + Java-классы)

| Юнит | Тип | Родитель | hp | Броня | Скорость | hitSize | Примечание |
|---|---|---|---|---|---|---|---|
| `strengthened/ray` | мех | `firelock` (юнит VE) | 47 000 | 32 | 0.5 | 48 | родитель не ванильный → меняем |
| `strengthened/corona` | летающий | `magnetic` (юнит VE) | 45 000 | 26 | 1.4 | 90 | + `corona-spawn.json` (спавн-снаряд) |
| `core-units/omega` | core-unit (payload) | — | 620 | 10 | 4.3 | 16 | строитель-ядро; ShieldArc, BuildWeapon, кастомные парты/абилки VE |
| `core-units/omicron` | core-unit | — | 1 900 | 10 | 7.0 | 24 | кастомные `WarpAbility`, `DarkSlashBulletType` и др. |
| `core-units/delta` | core-unit | — | 460 | 7 | 3.9 | 15 | |
| `core-units/lambda` | core-unit | — | 250 | 1 | 3.5 | 11 | |

- `ray`/`corona` используют классы `VanillaExpansion.expand.parts.HyperbolaLightPart`, `...abilities.ConditionalImmuneAbility`, `...bullets.DarkSlashBulletType` и т.п. (в папке мода только скомпилированные классы). **Что делаем:** либо тащим нужные классы VE, либо заменяем кастомные парты/пули на ванильные аналоги; родителей меняем на ванильных/наших.
- `core-units` (omega/omicron/delta/lambda) — это юниты-ядра (апгрейд `alpha`/`beta`/`gamma`), а не боевые T6. Ценность: идея/спрайты для прокачки ядра.
- Спрайты: `sprites/units/core-units/{omega,omicron,delta,lambda}*.png`, `sprites/units/strengthened/{ray,corona}*.png`.

#### Юниты-ядра (строители) из других модов

| Юнит | Мод | Формат | Статы | Примечание |
|---|---|---|---|---|
| `lambda` | Sapphirium (`3Snake3-Sapphirium-0125684`) | hjson (`content/units/serpulo/core/lambda.hjson`) | hp 320, speed 4.15, hitSize 15, mineTier 3, mineSpeed 9.5, buildSpeed 1.3, itemCapacity 90, BuilderAI | летающий core-unit; спрайты `sprites/units/serpulo/core/lambda*.png` |
| `delta` | Serpulo+ (`traincrisis-SerpuloPlus-0ff5998`) | hjson (`content/units/delta.hjson`) | hp 320, armor 0, speed 4.31, hitSize 12.5, mineTier 3, mineSpeed 10, buildSpeed 1.5, itemCapacity 100, lowAltitude; LaserBoltBulletType (22, homing) | спрайты `sprites/units/delta*.png` |

Вывод: три независимых «лямбды» (VE/Sapphirium) и «дельты» (VE/Serpulo+/старый мод) — по сути один и тот же класс юнитов-ядер. Проще всего брать Sapphirium `lambda` и Serpulo+ `delta` (hjson без кастомного кода).

#### T8

Ни в одном из `ref_mods` и в старом моде готовых T8 нет (Exogenesis заканчивается T7, MindusTrinity — T6, VE — T6-уровень). **T8 придётся делать самим** (статы/оружие — по образцу T7 Exogenesis, новые имена/спрайты либо перекраска/компоновка из имеющихся спрайтов).

### 2.2 Турели

#### Старый мод `D:\mindustry mod` (`assets/content/blocks/turrets/` + `sprites/blocks/turrets/`)

| Туррель | Тип | Размер | hp | Дальность | Перезарядка | Боеприпасы | Требования (старые) |
|---|---|---|---|---|---|---|---|
| `dread` | itemTurret | 8×8 | 8660 | 320 | 10 | thorium, metaglass, surge-alloy | silicon/1700, thorium/2400, titanium/2500, surge-alloy/3000 |
| `fear` | ItemTurret | 8×8 | 8660 | 1000 | 500 | surge-alloy, composite-matter | titanium/1750, thorium/2400, plastanium/2650, copper/4950, composite-matter/3000, silicon/2000 |
| `phantom` | itemTurret | 5×5 | 1900 | 300 | 6.5 | thorium, surge-alloy | thorium/350, silicon/790, titanium/600, plastanium/300, surge-alloy/700 |
| `augur` | ItemTurret | 5×5 | 850 | 760 | 400 | surge-alloy, composite-matter | titanium/750, thorium/460, plastanium/650, copper/950, surge-alloy/430, composite-matter/430, silicon/1000 |
| `breakthrough` | LaserTurret | 5×5 | 1900 | 285 | 130 | — (энергия) | titanium/600, surge-alloy/700, copper/1000, silicon/700 |
| `uprise` | LaserTurret | 8×8 | 8660 | 345 | 170 | — (энергия) | titanium/1600, surge-alloy/3000, copper/2300, silicon/1700 |

- Спрайты: `sprites/blocks/turrets/<name>.png` (+ `-heat` у dread, phantom, augur, breakthrough, uprise), `sprites/blocks/turrets/bases/` (7), `bullets/` (95).
- `dread`/`fear`/`phantom`/`augur` используют `item-20-composite-matter` (предмет старого мода, `assets/content/items/item-20-composite-matter.json`; в `CMItems.java` его нет — вероятно, отдельный JSON). При переносе `composite-matter` либо переносим как наш материал, либо заменяем на наш сплав.
- Дополнительно в старом моде есть турели: `anado`, `deuse`, `piercer`, `enforcer`, `renoit` (LiquidTurret), `cavern`, `hexagon`, `underglow` (PowerTurret), `w-attractor` (TractorBeamTurret), `w-sever` (PointDefenseTurret), `weld` (ItemTurret), `turret/foreshadow` (RailBulletType — пуля/рельса, не туррель). Спрайты в `sprites/blocks/defence/`.
- **Что делаем:** берём спрайты и JSON, переводим на наши материалы (уран/вольфрам/сплавы/сверхпроводник), чистим `composite-matter`, правим характеристики под линию «Испепелитель / Спектр / Знамение».

### 2.3 Блоки из `ref_mods`

| Элемент | Мод-источник | Файлы | Характеристики в моде | Что делаем |
|---|---|---|---|---|
| Rail Bridge / Extend Bridge | newhorizon | спрайты `sprites/blocks/distribution/bridges/logistics*-bridge*.png`, нитки `sprites/node/logistics-*.png`; `bundles/bundle.properties:349`. В локальной сборке код — `.class`/`classes.dex`, но **исходник есть на GitHub** (`Yuria-Shikibe/NewHorizonMod`, v2.3.0): `src/newhorizon/expand/block/distribution/item/logistics/AdaptItemBridge.java` | `AdaptItemBridge extends ItemBridge`: `allowDiagonal = true`, `range = 6`, `transportTime = 2`, `maxLinks = 3`; `positionsValid` — расстояние в любом направлении; `changePlacementPath` — через `Mathf.dst <= range`; свой `draw` с `-top` спрайтом | **берём класс, а не только спрайты:** связь в любом направлении + до 3 входящих (`dushno.world.blocks.distribution.AdaptItemBridge`, блок `adapt-bridge`). Отдельно берём `StackBridge` из старого мода (`Combination.world.blocks.distribution.StackBridge`: `transportDelay = 2`, `maxStackSize = 10`, `itemCapacity = 50`, передача стопками, выгрузка в `StackConveyor`) — **классы не объединяются** (`dushno.world.blocks.distribution.StackBridge`, блок `stack-bridge`). В старом моде также есть `starium-bridge`, `surge-rail-bridge`, `plastanium-bridge` (StackBridge), `thorium-bridge` (CustomItemBridge) |
| Mini MD | MindusTrinity | `content/blocks/distribution/mini-md.json`, `sprites/blocks/distribution/mmd/mini-md{,-base}.png` | MassDriver 1×1, range 120, itemCapacity 55, reload 40, power 0.55; требования iron/12, plastanium/12, steel/25; research aether-distributor | берём JSON+спрайт; требования → наши (напр. алюминий/сплав/метастекло), research → наш |
| Mass Launcher | Vanilla Expansion | `content/blocks/distribution/mass-launcher.json` | MassDriver 2×2, itemCapacity 90, reload 120, range 320, power 1; требования lead/60, silicon/55, silicide/30 | берём JSON; `silicide` → наш материал |
| Plasma Reactor | TIRPIS Uranium | `content/blocks/power/plasma-reactor.hjson` + `sprites/blocks/power/plasma-reactor/*` | ConsumeGenerator 5×5, health 1500, power 160; вход: cryofluid 1.5, uranium 3, blast-compound 1, surge-alloy 2; выход: liquid-plasma 1; требования surge-alloy/500, graphite/1000, silicon/550, lead/900, uranium/540, phase-fabric/230; parent impactReactor | берём hjson+спрайты; рецепт/требования подгоняем под наше дерево (уран, сверхпроводник и т.п.) |
| Plasma Turbine | TIRPIS Uranium | `content/blocks/power/plasma-turbine.hjson` + спрайты | ConsumeGenerator 3×3, health 700, power 80; сжигает liquid-plasma 3.4; требования surge-alloy/250, graphite/200, copper/600, silicon/400, uranium/50, phase-fabric/120; parent plasma-reactor | берём |
| Uranium Reactor («Radioactive reactor») | TIRPIS Uranium | `content/blocks/power/uranium-reactor.hjson` + спрайты | ConsumeGenerator 4×4, power 46; radioactive item + graphite 2 + water 0.5; itemDuration 360; выдаёт uranium-water 0.5; взрывается; требования uranium/40, silicon/100, metaglass/80, graphite/200 | берём как ранний урановый реактор; «radioactive item» → наш уран/топливо |
| Large Payload Conveyor | TIRPIS Uranium | `content/blocks/units/payload/large-payload-conveyor.hjson` + спрайты | PayloadConveyor 5×5, health 850, payloadLimit 5.5; требования copper/70, graphite/70, uranium/30, plastanium/40 | берём |
| Large Payload Router | TIRPIS Uranium | `content/blocks/units/payload/large-payload-router.hjson` + спрайты | PayloadRouter 5×5, health 1000, payloadLimit 5.5; требования copper/70, graphite/100, uranium/30, plastanium/60 | берём |

Из TIRPIS также доступны (не запрашивались явно, но есть в том же моде): `enrichmenter`, `kinetic-enrichmenter` («Surge enrichmenter»), `uranium-reducer`, `water-irradiator`, `payload-railgun`, drop-pod'ы, турели `storm`, `radiant`, `piercer`, `wave`, `tsunami`, `perses`, `retainer`, `omega`, `foreshadow`, реконструкторы `additive/multiplicative/exponential/tetrative` — всё hjson + спрайты (90 спрайтов блоков). Может пригодиться для урановой ветки (обогащение и т.п.).

### 2.4 Старый мод `D:\mindustry mod` (Combination, v2.1.15-test, minGameVersion 156) — общий состав

Всего **155 блоков** (71 JSON + 84 Java), 20+ юнитов, 6 предметов, 5 жидкостей, 7 статусов.

- **Распределение (JSON):** distribution 27 (конвейеры, мосты, сортировщики/разветвители на тории/сплаве, `quant-conveyor` ItemBridge, `compact-driver`), liquid 11 (трубы/насосы/мосты), power 6 (`alpha-network` PowerNode, `phase-loom`, батареи на 10/15, `composite-reactor` ImpactReactor, `solar-farm`), production 7 (`blast-centrifuge`, `pyratite-centrifuge`, `surge-crucible`, `slag-extractor`, `composite-coalescer`, `dismantler`, `overclocked-drill`), turrets 9 (+turret/foreshadow), effect 4 (ForceProjector `iron-dome`, MendProjector `repair-station`, хранилища на 5/10), unit 2 (`absolute-reconstructor`, `advancer-reconstructor`), walls 2, storage 1 (`divinity-core` CoreBlock), defence 1.
- **Java-блоки (84):** конвейеры/мосты (`starium-alloy-conveyor`, `surge-alloy-rail`, `tungsten-conveyor` — StackConveyor; `plastanium-bridge`, `starium-bridge`, `surge-rail-bridge` — StackBridge; `titanium-bridge` BufferedItemBridge, `thorium-bridge` CustomItemBridge; `titanium/starium-bridge-conduit`); буры (`electric-drill`, `pressurized-drill`, `hammer-drill`, `huge-plasma-bore`); фабрики (`graphite-compressor`, `silicon-fabricator`, `metaglass-fabricator`, `plastanium-condenser`, `cryofluid-stirrer`, `cryofluid-plant`, `oil-crystallizer`, `scrapper`, `mixing-foundry`, `molecular-reassembler`, `starium-refiner`, `peridotium-enricher`, `lumium-smelter`, `oxygen-liquefier`, `oil-purifier`, `oil-refiner`, `thermite-mixer`); энергетика (`steam-turbine`, `peridotium-generator`, `peridotium-reactor` NuclearReactor, `lumium-reactor` VariableImpactReactor, `reinforced-solar-panel`, `sector-mender`, `sector-overdrive`); стены (`graphite-wall`, `large-graphite-wall`, `starium-wall`, `large-starium-wall`); турели (`anado`, `deuse`, `piercer`, `enforcer`, `renoit`, `cavern`, `hexagon`, `underglow`); юниты/заводы (`industrial-ground-factory`, `industrial-air-factory`, `starrune-reconstructor`, `eranite-reconstructor`, `ultra-reconstructor`, `terra-reconstructor`); ядра (`core-frag`, `core-quadrant`, `crate`); особые (`micro-unloader`, `layered-unloader`, `grass-water`, `liquid-reurium`, `flowers`).
- **Юниты (CMUnits.java, обычные UnitType):** agrid (hp 160), xerad (370), escapade (770), natorin (6600), terrand (17200), requer (210), convoy (620), centurion (225, speed 1.9, mineTier 3), alturion (650, 1.7, mineTier 4), pygmy (170), schaus (260), ageronia (560), luma (210), vera (280), kora (470), astra (5300, speed 3.35), creo (110), piece (80), delta (390, speed 3.7, mineTier 3), starnight (30000, speed 0.6) + `delta-missile` (MissileUnitType).
- **Юниты (UnityUnitType, свои классы):** citadel, empire, cygnus, sagittarius, araneidae, theraphosidae, mantle, aphelion, sedec, trigintaduo, fin, blue, philinopsis, chelidonura, amphibi, craber.
- **Материалы:** предметы `starium`, `peridotium`, `starium-alloy`, `enriched-peridotium`, `lumium`, `thermite-compound` (+ `item-20-composite-matter` в ассетах); жидкости `liquid-oxygen` (кислород! coolant, temperature 0.1, explosiveness 1.2), `steam`, `light-oil`, `heavy-oil`, `reurium`; статусы: acidic, militarian-buff, nuclear-toxicity, octane-blast, octane-charged, surge-charge, unleash.
- В `assets/content/units/` старого мода лежат также JSON Exogenesis-юнитов (`anvil`, `balaenoptera`, `colossus`, `fornax`, `hex`, `magnapinna`, `mariana`, `nadir`, `orca`, `stella`, `toxicity`, `twilight`, `virgo`, `xenoct`) и `lambda.hjson` — т.е. старый мод их уже заимствовал; при переносе в `Dushno.dll` берём оригиналы из Exogenesis/Sapphirium.
- **Что делаем:** это основной донор производственных и логистических блоков (как и договаривались). Переносим поэтапно, адаптируя рецепты/требования под новое дерево; Java-классы (`UnityUnitType`, `CustomItemBridge`, `StackBridge`, `SectorMendProjector` и пр.) переносим только по мере необходимости. Старый мод писался под v157.1 — API сверить с v160.8.

---

## 3. Материалы модов-источников (решение: брать целиком / только текстуры / не брать)

### 3.1 Что уже есть в модах

| Мод | Предметы | Жидкости | Спрайты | Замечания |
|---|---|---|---|---|
| **TIRPIS Uranium** | `uranium`, `depleted-uranium` | `liquid-plasma`, `uranium-water` | предметы: `sprites/items/uranium.png`, `depleted-uranium.png`, `sprites/items/liquids/{liquid-plasma,uranium-water}.png` | **прямое попадание** в нашу ветку урана; есть hjson-блоки (реакторы, обогащение) |
| **MindusTrinity** | `iron`, `steel`, `infused-aether`, `infused-iridium`, `infused-vulcanite`, `dragonstone`, `elementium`, `sulfur`, **`wolframite`** | `acid`, `aether`, `cryoaether`, `iridium`, `vulcanite` | есть спрайты (в `sprites/items/`) | `wolframite` — готовая руда вольфрама (проверить спрайт), остальное — своя ветка мода |
| **Vanilla Expansion** | 60 JSON (включая ванильные-дубли): `aluminium`, `dense-alloy`, `capacitor`, `fusion-fuel`, `silicide`, `fibralt`, `quartz`, `chromium`, `cobalt`, `catalyzon`, `nitroalkoss`, `sodium`, `salt`, `plant-matter`, `warp-nucleus`, `carbon-shale-cobble`, `ferric-shale-cobble`, `shale-cobble` (циклант); `tungsten` в `erekir/` — это ванильный вольфрам Эрекира (override), **не новый предмет**; `ferrum`, `silver`, `tantalum`, `astro-plate`, `phecteel`, `red-soil`, `reflector-matter`, `acid-pod` (маресс); и др. | `acid`, `chlorine`, `cyanogen`, `hydrogen`, `nitrogen`, `ozone`, `lava`, `neoplasm`, `oil`, `slag`, `water`, `cryofluid`, `arkycite` (частично ваниль/Эрекир) + `dysharmony-fluid`, `melon-water*`, `melonine`, `resonant-fluid` | `sprites/items/aluminium.png`, `capacitor.png`, `chromium.png`, `cobalt.png`, `dense-alloy.png`, `fibralt.png`, `fusion-fuel.png`, `quartz.png`, `silicide.png` и др. (39 спрайтов) | **ядерные топлива только в коде и bundle, без JSON/спрайтов:** `plutonium238-beryllium-source` (Pu-238/Be источник нейтронов), `heu235-uranium-fuel` (ТВЭЛ HEU-235), `dgamma-source` (Digamma fuel rod), `fusion-fuel` (JSON+спрайт есть). Мод на 8100 class/dex-файлов — кастомный код |
| **Exogenesis** | 25: `voltirium-alloy`, `stellar-steel`, `osmium`, `jupiteium`, `azuid-azide`, `xytranite`, `terrilium`, `volcanite`, `xanium`, `dytrix`, `urbium`, `siradamite`, `oltuxium`, `rutuxium`, `valvanite`, `genvunite`, `astrolite`, `siratla-diamond`, `alpha-yellow`, `omega-blue`, `gamma-green`, `primal-red`, `blue-titan-alloy`, `calamity-energy-cell`, `annihilation-crystal` | `acid`, `axinian`, `cold-plasma`, `liquid-radoactive-water`, `osmilium-liquid`, `pyroplasma` | есть `sprites/items/` | своя развитая ветка; `voltirium-alloy` — ключевой материал T7 Exogenesis |
| **Sapphirium** | 20: `charged-lead`, `charged-stick`, `charged-ingot`, `charged-cylinder`, `dense-alloy`, `diamond`, `emerald`, `globium`, `ice-cube`, `ledonite-cube`, `cryo-cube`, `stone`, `surge-stone`, `tinorium`, `creostone`, `carved-alloy` (+ `ruby`, `topaz`, `sapphire`, `amethyst`) | `creotite`, `ledonite-liquid`, `surge-mass`, `argon`, `creotine` | есть | своя ветка (кристаллы/заряженные металлы) |
| **Serpulo+** | 13: `cryogenic-alloy`, `magmatite`, `neoplastic-alloy`, `ultimatter-alloy` + капсулы (`water/lava/slag/oil/cryofluid/lubricant/neoplasm/quantofluid-capsule`) | `lava`, `lubricant`, `neoplasm`, `quantofluid`, `steam` | есть | своя ветка |
| **Старый мод (CM)** | `starium`, `peridotium`, `starium-alloy`, `enriched-peridotium`, `lumium`, `thermite-compound`, `composite-matter` | `liquid-oxygen`, `steam`, `light-oil`, `heavy-oil`, `reurium` | `sprites/items` (9), `sprites/liquids` (6) | `liquid-oxygen` — готовый кислород; `steam` — пар |

### 3.2 Чего в источниках НЕТ (делаем сами)

По плану прогрессии нужны, но доноров в `ref_mods`/старом моде не нашлось:
- **литий** (ни предмета, ни спрайта — только идея «из шлака + воды»);
- **гелий** (газ/жидкость);
- **сверхпроводник** (как материал);
- **углепластик / углеродное волокно** (есть только `fibralt` у VE — не то; `carbon-shale-cobble` — руда);
- **алюминиевый сплав** (есть `aluminium` и `dense-alloy`, сплава нет);
- ~~**кинетический сплав**~~ — не нужен: это ванильный `surge-alloy` (уточнено позже);
- **ториевое топливо** (ТВЭЛ/топливная сборка);
- **продвинутый проводник** (есть `charged-ingot/cylinder/stick/lead` у Sapphirium — можно взять как основу идеи/спрайты);
- **вольфрам как наш предмет** (есть `wolframite` у MindusTrinity и ванильный спрайт `tungsten` Эрекира);
- **урановая руда / вольфрамит как отдельные руды** — см. открытый вопрос §6.

### 3.3 Предложение по материалам

- **Брать целиком (предмет + спрайт + рецепты/блоки):** уран и обеднённый уран, `liquid-plasma`, `uranium-water` (TIRPIS); `aluminium` (VE); кислород — `liquid-oxygen` (старый мод).
- **Брать точечно:** `dense-alloy` / `silicide` / `capacitor` / `fusion-fuel` (VE), `wolframite` (MindusTrinity), `charged-*` (Sapphirium) — если решим использовать их как основу для наших сплавов/проводников.
- **Не тащить целиком** наборы Exogenesis (25), Sapphirium (20), Serpulo+ (13), VE (60) и старые `starium/peridotium/lumium` — они тянут за собой свои цепочки блоков и не вписываются в наше дерево; брать из них только конкретные позиции по мере надобности.
- **Своё (сейчас — похожие спрайты-заменители):** литий, гелий, сверхпроводник, углепластик, алюминиевый сплав, ториевое топливо, продвинутый проводник (кинетический сплав не нужен — это ванильный `surge-alloy`).

---

## 4. Сводная таблица «элемент → источник → что делаем»

| Элемент | Источник | Файлы | Действие |
|---|---|---|---|
| Rail Bridge, Extend Bridge | newhorizon | спрайты `sprites/blocks/distribution/bridges/logistics*-bridge*.png`; исходник `AdaptItemBridge.java` на GitHub | **берём класс** (связь в любом направлении, до 3 входящих) → `dushno.world.blocks.distribution.AdaptItemBridge`; отдельно `StackBridge` из старого мода → `dushno.world.blocks.distribution.StackBridge` (не объединять) |
| Mini MD (MassDriver 1×1) | MindusTrinity | `content/blocks/distribution/mini-md.json` + `sprites/blocks/distribution/mmd/*` | переделать требования/research |
| Mass Launcher (MassDriver 2×2) | Vanilla Expansion | `content/blocks/distribution/mass-launcher.json` | переделать требования (`silicide` → наш материал) |
| Plasma Reactor / Turbine, Uranium Reactor | TIRPIS Uranium | `content/blocks/power/*.hjson` + спрайты | взять, рецепты/требования под наше дерево |
| Large Payload Conveyor / Router | TIRPIS Uranium | `content/blocks/units/payload/*.hjson` + спрайты | взять |
| T6/T7 юниты (14, 7 веток) | Exogenesis | `content/units/vanilla/*.json`, `content/blocks/unit/{advancer,placeholder}-reconstructor.json`, `sprites/units/vanilla/*` | взять JSON+спрайты, переделать рецепты/требования (voltirium-alloy и пр.) |
| T6 юниты (4) | MindusTrinity | `content/units/T6/*.json`, `content/blocks/unit/omega-reconstructor.json`, `sprites/units/T6/*` | решить: брать/не брать (пересечение с Exogenesis); переделать infused-* и cryoaether |
| Ray, Corona | Vanilla Expansion | `content/units/strengthened/{ray,corona}.json` + спрайты + классы VE | переделать: родители, кастомные парты/абилки/пули |
| Omega, Omicron, Delta, Lambda (ядра) | Vanilla Expansion | `content/units/core-units/*.json` + спрайты + классы VE | кандидаты в юниты-ядра; нужен код VE или замена на ванильные парты |
| Lambda (ядро) | Sapphirium | `content/units/serpulo/core/lambda.hjson` + спрайты | взять (hjson, без кастомного кода) |
| Delta (ядро) | Serpulo+ | `content/units/delta.hjson` + спрайты | взять (hjson) |
| T8 юниты | — | — | делать самим (нет доноров) |
| Турели `dread`, `fear`, `phantom`, `augur`, `breakthrough`, `uprise` (+ прочие) | старый мод | `assets/content/blocks/turrets/*.json`, `sprites/blocks/turrets/*` | взять, переделать требования/боеприпасы (`composite-matter` → наш материал) |
| Производство/логистика/энергетика/стены/ядра | старый мод | 71 JSON + 84 Java-блока, `sprites/blocks/*` | основной донор; переносить поэтапно, рецепты под новое дерево |
| Уран, обеднённый уран, liquid-plasma, uranium-water | TIRPIS Uranium | `content/items/*`, `content/liquids/*`, `sprites/items/*` | взять целиком |
| Алюминий | Vanilla Expansion | `content/items/cyclant/aluminium.json`, `sprites/items/aluminium.png` | взять (цвет/планеты поправить) |
| Вольфрам/вольфрамит | MindusTrinity (`wolframite`), VE (`tungsten` — ваниль Эрекира) | `content/items/wolframite.json`, спрайт ванильного `tungsten` | решить: `wolframite` как руда или сразу предмет «вольфрам»; спрайт — на выбор |
| Кислород | старый мод | `CMLiquids.java` (`liquid-oxygen`), `sprites/liquids` | взять жидкость |
| Литий, гелий, сверхпроводник, углепластик, алюминиевый сплав, ториевое топливо, продвинутый проводник | — | — | спрайты-заменители (этап 1 — сделано); кинетический сплав не нужен — это ванильный `surge-alloy` |
| Прочие материалы ref_mods (Exogenesis, VE, Sapphirium, Serpulo+, CM) | — | см. §3.1 | по умолчанию не тащить целиком; точечно по мере надобности |

---

## 5. Технические заметки

- Проверка кода: `javac --release 8` с `C:\Users\dlord\AppData\Local\Temp\opencode\mdeps\{arc-core,core}-v160.8.jar` (Gradle wrapper 7.4.2 не работает с локальной Java 21, нужен JDK 17).
- PowerShell 5: `Set-Content -Encoding UTF8` пишет BOM (ломает `javac`); писать через `[System.IO.File]::WriteAllText(..., New-Object System.Text.UTF8Encoding($false))`.
- Парсер `.msav`: `C:\Users\dlord\AppData\Local\Temp\opencode\msav\MsavOre.java` (v11/v13, регионы meta/patches/content/map; руда — слой `ore` по индексам content-заголовка).
- Старый мод написан под v157.1 (`build.gradle`), API сверить с v160.8.

---

## 6. Вопросы: ответы и что осталось

Ответы пользователя (все внесены в `docs/design.md` и учтены в этапе 1):

1. **Торий:** ториевого топлива не добавляем. Большую часть ванильных применений тория заменяем на уран; за торием — оставшиеся старые применения + новые.
2. **Уран/вольфрам:** урановая руда → сырьё (U-238) → U-235 и плутоний; вольфрамовая руда сразу даёт вольфрам.
3. **Юниты:** готовых юнитов из названных модов хватает на все ветки до T8, кроме ветки водных саппортов — там только до T7. T8 — из Exogenesis; T6–T7 — оттуда же либо из MindusTrinity / Vanilla Expansion. Порядок и раскладка по веткам — позже. Ядра (блоки) — свои, из старого мода; юниты-ядра — из названных модов.
4. **Вольфрам в прогрессии:** T8 (подтверждено): поздние сплавы, кинетика, броня, буры.
5. **Материалы:** наборы целиком не тащим, берём точечно и позже по необходимости. Для ресурсов без донора берём максимально похожие спрайты (пример: спрайт Steel для углепластика). «Кинетический сплав» — это ванильный **Surge alloy** (`Items.surgeAlloy`), уточнено позже; свой предмет не нужен.
6. **Карты:** пока рано — сначала контент, интеграция в кампанию потом.

Осталось открытым:

1. **Порядок и раскладка юнитов T6–T8 по веткам** (6 веток; водные саппорты только до T7) — пользователь назовёт позже; характеристики правим по результатам тестов.
2. **Карты и кампания:** какие сектора переделываем под уран в первую очередь, что с 3 картами без пресетов и скрытыми картами — после набора контента.

Уточнение: **кинетический сплав = ванильный Surge alloy** (`Items.surgeAlloy`). Свой предмет `kinetic-alloy` и блок `kinetic-crucible` убраны; в T8 используем ванильный `surge-alloy` (если понадобится альтернативный рецепт через вольфрам — решим на этапе правки рецептов).

---

## 7. Этап 1 — что сделано (2026-12-20)

Проверка: `javac --release 8` — без ошибок; headless-сервер `server-release.jar` v160.8 с тестовым jar мода: `1 mods loaded`, все стадии `Dushno.loadContent()` прошли, ошибок контента нет. В клиенте/атласе отображение спрайтов и локализация ещё не проверялись.

### 7.1 Имена

В v160.8 `MappableContent` трансформирует имя в `<mod.name>-<name>`; `mod.name = "dushno"`. Внутренние имена всего контента — `dushno-<name>`; ключи бандлов и имена спрайтов им соответствуют.

### 7.2 Предметы (`DushnoItems`, у всех `shownPlanets.add(Planets.serpulo)`)

| Предмет | Спрайт-донор | Заметки |
|---|---|---|
| `aluminium` | VE `aluminium.png` | из металлолома |
| `aluminium-alloy` | VE `dense-alloy.png` | Al + Cu |
| `lithium` | Exogenesis `osmium.png` | из шлака + воды |
| `uranium-238` | TIRPIS `depleted-uranium.png` | сырьё, дроп руды `ore-uranium` |
| `uranium-235` | TIRPIS `uranium.png` | обогащение U-238 |
| `plutonium` | старый мод `enriched-peridotium.png` | бридер из U-238 |
| `carbon-fiber` | MindusTrinity `steel.png` | углепластик; заменитель |
| `advanced-conductor` | Sapphirium `charged-ingot.png` | продвинутый проводник |
| `superconductor` | Exogenesis `astrolite.png` | + гелий |

- **Кинетический сплав = ванильный Surge alloy** (`Items.surgeAlloy`): свой предмет не создаётся, используем ванильный.
- `Items.tungsten` переиспользуется: добавлен в `shownPlanets.serpulo` и `Items.serpuloItems` (свой `tungsten` создать нельзя — конфликт имён с ванильным предметом Эрекира).

### 7.3 Жидкости (`DushnoLiquids`)

| Жидкость | Спрайт-донор | Заметки |
|---|---|---|
| `oxygen` | старый мод `liquid-oxygen.png` | `coolant = true`, `temperature = 0.1`; получается из воды |
| `helium` | Serpulo+ `quantofluid.png` | `gas = true`, `coolant = true`, `temperature = 0.05`; из криогенной жидкости |

### 7.4 Руды (`DushnoBlocks.loadOres`)

- `ore-uranium` — `OreBlock`, дропает `uranium-238`; `ore-uranium1..3.png` ← VE `ore-thorium-maress1..3.png`.
- `ore-wolframite` — `OreBlock`, дропает `Items.tungsten`; `ore-wolframite1..3.png` ← Exogenesis `ore-dytrix1..3.png`. Имя `ore-tungsten` занято ванильным Эрекиром.
- Обе руды пока не размещаются на картах и не имеют `requirements` (в генерацию и меню не входят).

### 7.5 Блоки-производители (`DushnoBlocks.loadProduction`)

Все — `GenericCrafter`, `requirements(Category.crafting, BuildVisibility.shown, ItemStack.with())` + `shownPlanets.add(Planets.serpulo)`: видны в меню постройки в кастомных играх и песочнице, в кампании — только после техдрева (этап 3); требования пустые (стоимость 0). `craftTime` в тиках (60 = 1 с); расход/выпуск жидкостей в коде указан в единицах за тик (`N/60f` = N/с).

| Блок | Размер | Время | Потребление | Выход | Спрайт-донор |
|---|---|---|---|---|---|
| `aluminium-smelter` | 3×3 | 60 | 2 scrap + 1.5 power | 1 aluminium | старый `mixing-foundry.png` |
| `aluminium-alloy-smelter` | 3×3 | 90 | 2 aluminium + 1 copper + 2.5 power | 1 aluminium-alloy | старый `metaglass-fabricator.png` |
| `lithium-separator` | 3×3 | 90 | slag 6/с + water 12/с + 2 power | 1 lithium | старый `pyratite-centrifuge.png` |
| `uranium-enricher` | 2×2 | 120 | 3 uranium-238 + 3.5 power | 1 uranium-235 | TIRPIS `enrichmenter.png` |
| `plutonium-breeder` | 2×2 | 180 | 5 uranium-238 + 6 power | 1 plutonium | TIRPIS `uranium-reducer.png` |
| `carbon-loom` | 4×4 | 90 | 2 plastanium + 2 graphite + 3 power | 1 carbon-fiber | старый `graphite-compressor.png` |
| `conductor-press` | 3×3 | 60 | 2 titanium + 2 silicon + 2.5 power | 1 advanced-conductor | старый `starium-refiner.png` |
| `superconductor-fabricator` | 3×3 | 120 | 2 advanced-conductor + helium 3/с + 5 power | 1 superconductor | старый `phase-loom.png` |
| `oxygen-liquefier` | 2×2 | 60 | water 12/с + 1.5 power | oxygen 6/с | старый `oxygen-liquefier.png` |
| `helium-separator` | 3×3 | 60 | cryofluid 6/с + 2.5 power | helium 4/с | старый `cryofluid-stirrer.png` |

### 7.5.1 Логистика (`DushnoBlocks.loadDistribution`)

Два **отдельных** класса-моста (не объединённых), оба `Category.distribution`, `BuildVisibility.shown`, `shownPlanets = serpulo`, `size = 1`, требования пустые:

- **`adapt-bridge`** — `dushno.world.blocks.distribution.AdaptItemBridge extends ItemBridge`, порт `AdaptItemBridge` из New Horizon (исходник с GitHub, v2.3.0; заменён только `MathUtil.dst` → `Mathf.dst`):
  - `allowDiagonal = true`, `range = 6`, `transportTime = 2f`, `placeableLiquid = true`, `drawTeamOverlay = false`;
  - `positionsValid` по расстоянию (`Mathf.dst <= range`) в любом направлении, `changePlacementPath` через `Placement.calculateNodes` с тем же условием, `drawPlace`/`drawConfigure` с кругом радиуса, свой `drawBridge`/`draw` с `-top` спрайтом;
  - ограничение `maxLinks = 3` входящих в `checkIncoming()` (с защитой от `null`).
  - Спрайты (5 PNG): `adapt-bridge.png`, `-arrow`, `-bridge`, `-top`, `-end` (копия базы) ← New Horizon `logistics-bridge*.png`.
- **`stack-bridge`** — `dushno.world.blocks.distribution.StackBridge extends BufferedItemBridge`, перенос `StackBridge` из старого мода (`Combination.world.blocks.distribution.StackBridge`, без изменения логики):
  - `transportDelay = 2`, `maxStackSize = 10`, `itemCapacity = 50`; `updateTile` пересылает стопку (до 10) в связанный `StackBridgeBuild`, `dumpStack` выгружает в `StackConveyor` стопкой (до 10) или в обычное здание по 1 предмету;
  - в блоке задано `range = 6` (в старом моде диапазон задавался при создании блоков); `hasPower = false`.
  - Спрайты (4 PNG): `stack-bridge.png`, `-arrow`, `-bridge`, `-end` ← старый мод `starium-bridge*.png`.

### 7.6 Локализация и сборка

- `assets/bundles/bundle.properties` (EN) и `bundle_ru.properties` (RU): названия и описания для 9 предметов, 2 жидкостей, 12 блоков. Ключи — `<item|liquid|block>.dushno-<name>.name/.description`.
- `mod.json` перенесён в корень проекта (Gradle `jar` берёт его из `rootDir`, `assets/` кладётся в корень jar); из `assets/` удалён.
- Спрайты: 36 PNG в `assets/sprites/` (`items/` 9, `liquids/` 2, `blocks/production/` 10, `blocks/environment/` 6, `blocks/distribution/` 9); размеры блоков 64/96/128 соответствуют `size` 2/3/4.
- Тестовый desktop-jar (классы + `mod.json` + `bundles/` + `sprites/` + `content/` + `sounds/`): `D:\homework\Dushno.dll\build\libs\Dushno-test.jar`; копия положена в папку модов игры `D:\SteamLibrary\steamapps\common\Mindustry\saves\mods\Dushno-test.jar`. Gradle-сборка (`gradlew jar`) на локальной Java 21 не запускалась (wrapper 7.4.2 требует JDK 17).

### 7.7 Что осталось по этапу 1

- Проверить в клиенте: отображение спрайтов (атлас) и применение бандла (ключи с префиксом `dushno-`), рецепты/скорости в песочнице.
- Реальные стоимости/требования и техдрево — этап 3; размещение руд на картах — этап 3.
- Заменяющие спрайты (углепластик ← Steel и др.) при желании заменить позже на более подходящие.
