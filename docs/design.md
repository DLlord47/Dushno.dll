# Dushno.dll — дизайн-документ

Черновик. Здесь фиксируем принятые решения и открытые вопросы по мере обсуждения.

## Общее

- Игра: Mindustry `v160.8`, мод **только для Серпуло**.
- Порядок работы: сначала добавляем контент, затем перестраиваем техдрево, меняем рецепты ванили, карты и занимаемся балансом.
- Новый контент до перестройки техдрева тестируется в песочнице/кастомных играх; кампанийное техдрево не трогаем, пока набор контента не устоялся.
- Источники контента:
  - старый мод `D:\mindustry mod` — производственные и логистические блоки, часть контента;
  - Expanded Industries, Exogenesis, More conveyors (см. `README.md`);
  - готовые юниты и турели из других модов — берём и адаптируем требования/характеристики.

## Ресурсное дерево

- Стрелки в `концепт1(не доделан).drawio` — **порядок прогрессии**, не рецепты.
- «Стекло» = ванильное метастекло.
- Стартовый тир T0: медь, свинец, песок, уголь, металлолом.
- Вода — после метастекла (в ванили водяной экстрактор требует метастекло).
- Алюминий — из металлолома.
- Литий — из шлака + воды (утверждено). Шлак — ванильный.
- Уран и вольфрам — новые руды.
  - Уран: **урановая руда → сырьё (уран-238) → уран-235 и плутоний**. Уран идёт раньше тория. Первые сюжетные сектора с торием позже переделываются под уран (правка карт — на этапе интеграции в кампанию).
  - Вольфрам: **из вольфрамовой руды сразу получается вольфрам** (без промежуточного сырья). Вольфрам — поздний ресурс (подтверждено: T8).
  - Новые сектора планируются; есть папка «минда карты» со сложными картами на ванильном контенте. Позже будут карты с новым контентом. Картами займёмся после добавления контента.
- Торий: **ториевое топливо не добавляем**. Большую часть ванильных применений тория заменяем на уран; за торием остаются оставшиеся старые применения + новые.
- Плутоний — из U-238 в бридере, эндгейм.
- Ресурсы, для которых нет готовых спрайтов у модов-источников, получают похожие спрайты (например, спрайт Steel для углепластика); позже при необходимости заменяем.
- Принятые материалы из ref_mods (точечно): уран/обеднённый уран/`liquid-plasma`/`uranium-water` (TIRPIS), `aluminium` (Vanilla Expansion), кислород — `liquid-oxygen` (старый мод); остальное по необходимости. Наборы материалов модов целиком не тащим.

## Карты

- Ванильные карты Серпуло лежат в `desktop.jar`: `maps/serpulo/` — 32 именованные карты, `maps/serpulo/hidden/` — 46 скрытых карт (числовые id). Извлечены в `D:\homework\_vanilla_maps\`. `zipdata.zip` в папке игры — пользовательские данные, не карты.
- Имя пресета = имя файла карты; в v160.8 у Серпуло 29 пресетов, им соответствуют 29 карт. Без пресета остались `cruxscape`, `fallenVessel`, `geothermalStronghold`.
- «Минда карты» (`D:\минда карты`, 9 файлов) — в основном те же скрытые карты других версий (111, 243, 244, 246, 27, 263 «Polar Dome»), плюс 3 отдельные карты.
- Руда в `.msav` — слой `ore`; рабочий парсер написан, отчёт по всем 78 картам: `C:\Users\dlord\AppData\Local\Temp\opencode\msav\serpulo_ores.txt`. Новые руды (уран, вольфрам) на существующих картах сами не появятся — правим `.msav` или догенерируем при загрузке сектора.
- Сектора с торием (по убыванию, именованные пресеты): `planetaryTerminal` 409, `littoralShipyard` 332, `nuclearComplex` 307, `testingGrounds` 293, `weatheredChannels` 264, `mycelialBastion` 178, `extractionOutpost` 165, `coastline` 158, `impact0078` 151, `sunkenPier` 141, `overgrowth` 129, `atolls` 112, `navalFortress` 86, `desolateRift` 73, `tarFields` 42; без пресета — `cruxscape` 688, `fallenVessel` 551, `geothermalStronghold` 219. Кандидаты в «первые» (diff 5): `extractionOutpost`, `coastline`, `tarFields`, `overgrowth`. Полные таблицы — в `docs/sources.md` §1.

## Применение материалов

- **Литий** — энергетика после свинца: аккумуляторы, постройка реакторов, возможно теплоноситель/термоядерная ветка.
- **Алюминий** — лёгкие блоки, авиация, дроны, алюминиевый сплав.
- **Вольфрам** — поздние сплавы, кинетика, броня, буры (T8 — подтверждено).
- **Кинетический сплав = ванильный Surge alloy** (`Items.surgeAlloy`) — уточнено пользователем; отдельный предмет не нужен, используем ванильный.
- **Уран** — реакторы, обогащение, плутоний, броня и боеприпасы.
- **Гелий** — сверхпроводник, охлаждение.
- **Кислород** — металлургия/окислитель.
- **Шлак** — литий, стройматериалы, изоляция.

## Контент

- Юниты: сейчас максимум T5; цель — T6–T8. Ветки: наземные, пауки, ховеры, авиация, флот, поддержка (6 веток). Объём большой — делаем поэтапно.
  - Готовых юнитов из модов-источников хватает на все ветки до T8, **кроме ветки водных саппортов — там только до T7**.
  - T8 — из Exogenesis; T6–T7 — оттуда же либо из MindusTrinity / Vanilla Expansion. Точный порядок юнитов по веткам — позже.
  - Ядра (блоки) — свои, из старого мода; юниты-ядра — из модов, что назывались (Sapphirium `lambda`, Serpulo+ `delta`, VE `omega`/`omicron`/`delta`/`lambda` и др.).
- Турели: продолжение линий «Испепелитель» / «Спектр» / «Знамение»; в старом моде уже есть `dread`, `fear`, `phantom`, `augur`, `breakthrough`, `uprise`.
- Блоки: производство, логистика, стены с новыми свойствами, энергетика.
- **Логистика/мосты:** для мостов берём не только спрайты, а **класс из New Horizon** (`newhorizon.expand.block.distribution.item.logistics.AdaptItemBridge`, v2.3.0): связь в любом направлении в пределах радиуса, до 3 входящих. Отдельно берём **класс `StackBridge` из старого мода** (`Combination.world.blocks.distribution.StackBridge`): передача стопками и выгрузка в `StackConveyor`. Классы **не объединяются**, используются раздельно: `dushno.world.blocks.distribution.AdaptItemBridge` (тестовый блок `adapt-bridge`) и `dushno.world.blocks.distribution.StackBridge` (тестовый блок `stack-bridge`).
- Ванильные рецепты и требования меняем, включая юнитов (например, авиация: свинец → алюминий).

## Этапы

0. Инвентаризация источников: что берём из старого мода, что из модов-источников, какие готовые юниты/турели.
1. ~~Ресурсы и переработка: предметы, жидкости, руды + минимальные блоки-производители. Без техдрева; проверка в песочнице.~~ Готово (см. «Этап 1 — сделано»); осталась проверка в клиенте/песочнице.
2. ~~Перенос блоков, турелей, юнитов; адаптация характеристик и требований под новые материалы.~~ Черновой перенос готов (см. «Этап 2 — сделано»); остались юниты-ядра и ядра-блоки.
3. Интеграция: правка рецептов ванили, техдрево, карты секторов (уран вместо тория), размещение новых руд, новые сектора.
4. Баланс, сохранения, мультиплеер, совместимость, локализация.

## Этап 1 — сделано

Подробный список с рецептами, спрайтами-донорами и проверкой — в `docs/sources.md` §7.

- **Предметы (9):** `aluminium`, `aluminium-alloy`, `lithium`, `uranium-238`, `uranium-235`, `plutonium`, `carbon-fiber` (углепластик), `advanced-conductor`, `superconductor`. Все привязаны к Серпуло (`shownPlanets`).
- **Кинетический сплав:** это ванильный **Surge alloy** (`Items.surgeAlloy`) — свой предмет и тигель не нужны, используем ванильный (уточнено пользователем после первой сборки; `kinetic-alloy` и `kinetic-crucible` удалены).
- **Вольфрам:** переиспользуется ванильный `Items.tungsten` (свой предмет создать нельзя — конфликт имён); добавлен в `shownPlanets.serpulo` и `Items.serpuloItems`. Вольфрамовая руда дропает его сразу.
- **Жидкости (2):** `oxygen` (из воды), `helium` (из криогенной жидкости, газ).
- **Руды (2):** `ore-uranium` (дропает уран-238), `ore-wolframite` (дропает вольфрам); по 3 варианта спрайтов; пока не размещаются на картах.
- **Блоки-производители (10 `GenericCrafter`):** плавильня алюминия (scrap → aluminium), плавильня алюминиевого сплава (aluminium + copper → aluminium-alloy), сепаратор лития (slag + water → lithium), обогатитель урана (U-238 → U-235), бридер плутония (U-238 → plutonium), линия углепластика (plastanium + graphite → carbon-fiber), пресс проводников (titanium + silicon → advanced-conductor), фабрикатор сверхпроводника (advanced-conductor + helium → superconductor), сжижитель кислорода (water → oxygen), сепаратор гелия (cryofluid → helium).
- **Логистика (2 тестовых моста):** `adapt-bridge` — порт `AdaptItemBridge` из New Horizon (связь в любом направлении в пределах радиуса, до 3 входящих, спрайты `logistics-bridge*`); `stack-bridge` — `StackBridge` из старого мода (передача предметов стопками, выгрузка в `StackConveyor`, спрайты `starium-bridge*`). Классы отдельные, не объединённые. Пока тестовые, бесплатные; параметры по умолчанию классов (`adapt-bridge`: range 6, transportTime 2; `stack-bridge`: range 6, stack 10, itemCapacity 50, transportDelay 2).
- Все блоки — `BuildVisibility.shown` с пустыми требованиями: видны в меню постройки в кастомных играх и песочнице, в кампании — только после техдрева (этап 3). Конкретные рецепты/время/размеры — рабочие варианты (см. `docs/sources.md` §7.5).
- Спрайты: 32 PNG; для ресурсов без донора взяты похожие (углепластик ← Steel, литий ← осмий, плутоний ← enriched-peridotium и т.п. — таблица в `docs/sources.md` §7).
- Локализация: EN + RU (`bundle.properties`, `bundle_ru.properties`), ключи с префиксом `dushno-` (внутренние имена контента в v160.8 получают `<mod.name>-`).
- `mod.json` перенесён в корень проекта (так его забирает Gradle при сборке jar).
- Тестовый desktop-jar: `D:\homework\Dushno.dll\build\libs\Dushno-test.jar` (копия — в папке модов игры `D:\SteamLibrary\steamapps\common\Mindustry\saves\mods\Dushno-test.jar`). Gradle-сборка не запускалась: wrapper 7.4.2 не работает на локальной Java 21 (нужен JDK 17); jar собран вручную `javac --release 8` + `jar`.
- Проверено: компиляция `javac --release 8`; загрузка headless-сервером v160.8 (`1 mods loaded`, ошибок нет). В клиенте (спрайты/локализация/песочница) проверяет пользователь.

## Этап 2 — сделано (черновой перенос, без техдрева)

- **Текстуры (7 замен):** `aluminium-alloy-smelter` ← old `oil-refiner`, `lithium-separator` ← Exo `coolant-mixer`, `carbon-loom` ← old `thermite-mixer`, `helium-separator` ← Exo `b-silicon-kiln`, `conductor-press` ← old `phase-loom`, `superconductor-fabricator` ← Exo `b-stellar-furnace`, `plutonium-breeder` ← old `peridotium-enricher`.
- **Улучшенные ванильные заводы (10, `DushnoUpgrades.java`):** `graphite-compressor` (замена graphite-press), `silicon-fabricator`, `metaglass-fabricator`, `plastanium-condenser` (AttributeCrafter, `Attribute.oil`), `oil-crystallizer`, `scrapper`, `pyratite-centrifuge`, `blast-centrifuge`, `cryofluid-stirrer`, `cryofluid-plant`. Требования пустые, `BuildVisibility.shown`; рецепты/размеры — из старого мода (см. `DushnoUpgrades.java`).
- **Турели (6, JSON `assets/content/blocks/turrets/`):**
  - `dread` (ItemTurret 8×8): боеприпасы `uranium-235` / `metaglass` / `surge-alloy` (было `thorium`/`metaglass`/`surge-alloy`);
  - `fear` (ItemTurret 8×8): `surge-alloy` / `plutonium` (было `item-20-composite-matter`);
  - `phantom` (ItemTurret 5×5): `uranium-235` / `surge-alloy`;
  - `augur` (ItemTurret 5×5, power 20): `surge-alloy` / `plutonium`;
  - `breakthrough` (LaserTurret 5×5, power 24), `uprise` (LaserTurret 8×8, power 48).
  - Кастомные спрайты/регионы получили префикс `dushno-` (`dushno-cm-gauss-bullet`, `dushno-cm-spikething`, `dushno-cm-star`, `dushno-cm-wide`), базы `block-5..8`, heat-спрайты на месте. Требования пустые, `shown`, `shownPlanets: serpulo`.
  - Статус `dushno-surge-charge` (`DushnoStatusEffects`, спрайт `status/surge-charge.png`).
- **Юниты T6–T8 (17 + 2 юнита-снаряда, JSON `assets/content/units/` + спрайты `assets/sprites/units/`):**
  - **Раскладка по тирам (ревизия 2):**
    - **T6:** `anvil` (reign), `twilight` (eclipse), `mariana` (navanax; ветка спущена на тир из-за недостающего звена), `scylla` (toxopid), `atlas` (oct), `impaler` (corvus), `leviathan` (omura).
    - **T7:** `ray` (anvil→; Луч и Наковальня поменяны местами по тирам), `corona` (twilight→; Сумерки и Корона поменяны местами), `magnapinna` (mariana→), `toxicity` (scylla→), `hex` (atlas→), `stella` (impaler→), `orca` (leviathan→).
    - **T8:** `fornax` (ray→), `nadir` (corona→), `xenoct` (toxicity→), `colossus` (hex→), `virgo` (stella→), `balaenoptera` (orca→). Реконструктора T8 сейчас нет (Terra удалён — слишком маленький, 11×11; нужен спрайт больше 14×14 / 448 px, готового в ref_mods нет) — T8-юниты пока недостижимы через реконструкторы.
    - **Линия corvus (Ворон → Пронзатель → Стелла → Дева):** только импульсные лазеры (`LaserBulletType`), эффекты привязаны к пушкам (заряд `chargeEffect` и луч рисуются от точки орудия, `laserEffect: none`). Дальность лазеров по тирам: Ворон (ваниль) 460 → Пронзатель (T6) 560 → Стелла (T7) 600 → Дева (T8) 680. Координаты оружия юнита: `x` — вбок, `y` — вперёд/назад (+ вперёд). Звуки лазеров — как у Ворона: `chargeSound: chargeCorvus`, `shootSound: shootCorvus`. Зарядка = длительности `greenLaserCharge` (80 тиков): `firstShotDelay: 80`, `shootStatus: laser-charge` 85 тиков (статус `dushno-laser-charge`, `speedMultiplier 0`, `disarm: true`, `show: false` — юнит стоит, пушки не вращаются). У `stella` (T7): ракеты `small-energy-launcher`/`energy-swarm-launcher` (reload 3 и 4) + задняя центральная пушка `stella-laser` (спрайт `virgo-cannon.png`, x=0, y=-20, mirror=false, одиночный импульс: `LaserBulletType` damage 260, length 600, width 60, sideWidth 1.2, sideLength 46, reload 170, статус `shocked`, range юнита 600). У `virgo` (T8): ДВЕ независимые пушки `virgo-cannon` (x=25 и x=-25 с `flipSprite: true`, `mirror: false`, `alternate: false`, каждая со своим reload 150) — импульсный лазер damage 300, length 680, width 78, sideWidth 1.3, sideLength 56, статус `shocked`; ракеты `small-energy-launcher` reload 5 (как в оригинале). У `impaler` возвращён оригинальный звук выстрела `impalor` (`sounds/impalor.ogg`).
  - ~~T8-титаны Exogenesis (`T-prometheus`, `T-atlas`, `T-nemesis`)~~ — убраны по решению пользователя (вместе с `titan-assembler` и юнитами-снарядами).
  - MindusTrinity (T6): `leviathan` (omura), `impaler` (corvus), `atlas` (oct), `scylla` (toxopid) + скрытые нано-дроны `nano-builder`/`nano-repairer`/`nano-healer`/`nano-driller` (призываются Атласом); звук `impalor.ogg`.
  - Vanilla Expansion (оригинальные JSON восстановлены + перенесены классы VE, декомпилированы CFR): `corona` (T6), `ray` (T6), `omega`, `omicron` (юниты-ядра). `MultiBulletType`, `RadialEffect`, `ShootBarrel`, `ShootSummon` — ванильные классы v160.8. Перенесённые классы в `src/dushno/expand/`: `HyperbolaLightPart` (деталь), `ConditionalImmuneAbility`, `WarpAbility` (+`WarpParticleEffect`), `DarkSlashBulletType`; ссылки в JSON — `dushno.expand.*`. `VESettings` заменён на `Core.settings` (`dushno-ve-core-unit-light` по умолчанию true, `dushno-ve-mobile-auto-warp` false). Статусы VE: `dushno-frozen`, `dushno-dusty`, `dushno-blown`, `dushno-plasma-status`, `dushno-plasma-status-orange`, `dushno-killed`, `dushno-warp-charging-general` (JSON + спрайты). Звуки VE скопированы в `assets/sounds/`: `roFlyingBombExplode`, `endfieldTriaggeloisMissilesEdited`, `shootOmicron`, `si2Explosive1..5`, `si2TeleporterActive`, `si2Teleporter1..4Echo`, `trMartianCrash`. Спрайт `dushno-ve-gggg` отсутствует (используется только в `spawnBullets` с шансом 0.0001).
  - Юниты-ядра: `piece` (старый мод, для `core-frag`), `lambda` (Sapphirium; спущена на тир ниже — ядро `core-quadrant`), `omega` (VE; заняла место после лямбды — ядро `divinity-core`). `delta` (Serpulo+) удалена. `omicron` — юнит-ядро без ядра (получение позже). Спрайт `fast-power-weapon.png` (боковые пушки Омеги) скопирован из `ve/sprites/units/`.
  - Статусы Exogenesis перенесены JSON-ом (см. выше).
  - Имена оружий в JSON получили префикс `dushno-` (спрайты оружия лежат в `sprites/units/`), спец-регионы `dushno-pointy-bullet`, `dushno-emitter-effect`, `dushno-heal`, `dushno-tall`, `dushno-wide`; `nemesis-weapon-barrel-1..4` переименованы/скопированы из `erekir`.
  - `toxicity`: жидкость `acid` → `slag`. `colossus` без оружия получил фиктивное неатакующее оружие (`display:false, noAttack:true`) — иначе v160.8 не принимает пустой `weapons`.
  - Статусы Exogenesis перенесены JSON-ом: `dushno-acidic`, `dushno-high-energy-blast`, `dushno-militarian-buff`, `dushno-nuclear-toxicity`, `dushno-octane-blast`, `dushno-octane-charged` (спрайты 5 из 6; у `acidic` спрайта не было).
  - В JSON юнитов остались предупреждения v160.8 «Unknown field» для устаревших полей Exo (`shots`, `shotDelay`, `trailX/Y`, `rotateShooting`, `fragCone`, `mechStepShake`, `legTrns`, `landShake`, `maxStretch`, `visualElevation`, `targetFlag`, `commandLimit`, `scaleVelocity`, `chargeSound`, `parts` внутри RegionPart, `under`) — они игнорируются; `shots`/`shotDelay` пока не сконвертированы в `shoot`-паттерны.
- **Реконструкторы (JSON `assets/content/blocks/units/`):**
  - `advancer-reconstructor` («Интегральный реконструктор» / Integral Reconstructor, 11×11, T5→T6, спрайты из старого мода): constructTime 12000, oxygen 2/с (`dushno-oxygen/2`); reign→anvil, eclipse→twilight, navanax→mariana, toxopid→scylla, oct→atlas, corvus→impaler, omura→leviathan;
  - `placeholder-reconstructor` («Комплексный реконструктор» / Complex Reconstructor, 14×14, T6→T7; `voltirium-alloy` → `superconductor/800`, `thorium` → `uranium-235/1200`): constructTime 18000, helium 1/с (`dushno-helium/1`); anvil→ray, twilight→corona, mariana→magnapinna, scylla→toxicity, atlas→hex, impaler→stella, leviathan→orca;
  - `terra-reconstructor` — удалён (T8-реконструктор пока не определён).
  - Требования пустые, `shown`, `shownPlanets: serpulo`.
- **Ядра (3, JSON `assets/content/blocks/effect/`, спрайты из старого мода):** `core-frag` (2×2, юнит `piece`), `core-quadrant` (6×6, юнит `lambda`), `divinity-core` (7×7, юнит `omega`). Требования пустые, `shown`, `shownPlanets: serpulo`, `core-frag` — `isFirstTier`/`alwaysUnlocked`.
- **Получение юнитов:** `omicron` пока без ядра/пути получения; `corona`/`ray` — T6 через `advancer-reconstructor`.
- **Баланс (итерация):**
  - Лазеры: Стелла (`stella-laser`) reload 400 (0.15 выстр/с), damage 1200, shake 7; Дева (`virgo-cannon` ×2) reload 300 (0.2 выстр/с), damage 1500, shake 12; у обеих `cooldownTime` = reload.
  - Ракеты: Стелла W1 damage/splash 30→15, W2 50→20 (reload 3/4); Дева `small-energy-launcher` reload 5.
  - Надир: `tyrant-gunner` 90→100, `tyrant-artillery` 200→225 (×2), `balaenoptera-launcher` 175→200.
  - Сцилла: reload `scylla-weapon` 150→75, `laser-scylla` 245→122.5; дробовик damage 165→200, lifetime 10→15 (дальность ×1.5).
  - Токсичность: `toxicity-energy-gun` — новый `BasicBulletType` (зелёный кислотный снаряд, `dushno-acidic`, splash 10/радиус 20, эффекты выстрела/попадания/трейла), damage 18, reload 3 (≈280 снарядов/с ≈ 5040 ДПС + большая пушка ~200 ДПС ≈ 5.2к); у `toxicity-energy-nuke` исправлены звуки (`shootQuad`/`chargeCorvus`/`explosion`).
  - **ХП/броня (T6 → T7 → T8):** ground reign: anvil 58k/35 → ray 82k/36 → fornax 165k/65; air: twilight 44k/28 → corona 78k/32 → nadir 155k/60; naval: leviathan 46k/28 → orca 80k/36 → balaenoptera 160k/50; spider: scylla 42k/18 → toxicity 78k/36 → xenoct 170k/60; hover: impaler 36k/12 → stella 66k/28 → virgo 120k/40; support: atlas 48k/35 → hex 82k/30 → colossus 155k/35; naval support: mariana 44k/26 → magnapinna 84k/38. Ядра-юниты без изменений (piece 80, lambda 320, omega 620, omicron 1900).
- **Локализация:** EN/RU для турелей, статусов, юнитов (RU-описания юнитов — краткие, свои), реконструкторов. EN-описания 14 юнитов T6/T7 берутся из JSON Exo.
- Проверено: сборка + headless v160.8 — `1 mods loaded`, `Content loaded!`, ошибок `[E]` нет. Jar скопирован в папку модов игры (`Dushno-test.jar`, 1.81 МБ). В клиенте (спрайты/поведение) ещё не проверялось.

## Логистика, новые блоки и мелкие правки

- **База данных:** у `corona`, `ray`, `omega`, `omicron` убран `databaseTag` из VE (`09cyclant-strengthened-unit` / `01core-unit`) — теперь v160.8 сам раскладывает их по `unit-air` / `unit-ground`.
- **Текстуры крафтеров:** `oxygen-liquefier`, `carbon-loom`, `conductor-press` — верхние спрайты из старого мода имели прозрачный центр; скомпозичены с `-bottom` (oxygen-liquefier-bottom, thermite-mixer-bottom, phase-loom-bottom).
- **Логистика старого мода:**
  - JSON (34): distribution 23 (`composite-*`, `armored-*`, `thorium-*`, `surge-*`, `glass-conveyor`, `unarmored-conveyor`, `quant-conveyor` и др.) + liquid 11 (`liquid-*` трубопроводы/насосы/баки/мосты); требования сохранены с заменой `item-20-composite-matter` → `plutonium`; `research` убран; `shown`, `shownPlanets: serpulo`. Плюс `compact-driver` (MassDriver 2×2, range 310, из `compact-driver.hjson`).
  - Java (13, `DushnoLogistics.java` + порт `CustomItemBridge`): `micro-unloader`, `layered-unloader`, `uranium-conveyor` (быв. `starium-alloy-conveyor`, StackConveyor), `surge-alloy-rail`, `tungsten-conveyor`, `plastanium-bridge`, `uranium-bridge` (быв. `starium-bridge`, StackBridge), `surge-rail-bridge`, `titanium-bridge`, `thorium-bridge` (CustomItemBridge), `titanium-bridge-conduit`, `uranium-conduit` (быв. `starium-conduit`), `uranium-bridge-conduit` (быв. `starium-bridge-conduit`). Замены: `starium` → `uranium-238`, `starium-alloy` → `uranium-235`; требования и `shown`/`shownPlanets` заданы; спрайты `starium-*` переименованы в `uranium-*`.
- **Из других модов:**
  - TIRPIS Uranium: `plasma-reactor` (ConsumeGenerator 5×5, power 160; cryofluid 3/с, uranium-235 + blast-compound + surge-alloy → plasma 4/с), `plasma-turbine` (ConsumeGenerator 3×3, power 80; plasma 3.4/с), `radioactive-reactor` (быв. `uranium-reactor`, ConsumeGenerator 4×4, power 46, `itemRadioactive` + graphite + water → radioactive-water, взрывается при переполнении), `large-payload-conveyor` и `large-payload-router` (PayloadConveyor/PayloadRouter 5×5). `uranium` → `uranium-235`; новые жидкости `dushno-plasma` и `dushno-radioactive-water` (`DushnoLiquids`, спрайты из TIRPIS); звук `loopNecroplasm` заменён на `loopFlux`.
  - Vanilla Expansion: `mass-launcher` (MassDriver 2×2, range 320, power 1; `silicide` → `surge-alloy/20`).
  - MindusTrinity: `mini-driver` («Mini Driver», MassDriver 1×1, range 120, power 0.55, звук `pew-pew` из MT `sounds/pew-pew.mp3`; `iron` → `aluminium/12`, `steel` → `aluminium-alloy/25`).
  - Локализация: EN имена JSON-блоков берутся из `name` в JSON, RU добавлены в `bundle_ru.properties` (55+ строк).

## Радиация (своя механика) и правки логистики

- Убраны композитные блоки (`composite-junction`, `composite-unloader`, `armored-composite-conveyor`, `composite-conveyor`) и `compact-driver`; `mini-driver` переименован в «Мини-ускоритель» / Mini Accelerator (id прежний). Плазма: реактор выдаёт ровно 4/с, турбина потребляет 3/с.
- **Радиация** (`DushnoRadiation.java`, `Events.run(Trigger.update, ...)` + `BlockDestroyEvent`): сила `S`, радиус (тайлы) = `3 + 1.2·S`, интенсивность `I(d) = S·(1 − d/R)²`.
  - Реакторы излучают очень слабо и только когда активны (множитель `warmup()`): `radioactive-reactor` S=2.5, `plasma-reactor` S=2.0, ванильный `thorium-reactor` S=1.2; хранящиеся предметы у реакторов не учитываются.
  - Прочие источники: `uranium-enricher` S=4, `plutonium-breeder` S=6 + вклад хранящихся радиоактивных предметов (`Σ radioactivity·amount·0.15`, максимум +10) у не-реакторов.
  - Урон юнитам `I·1.2`/с (бронебойный), электронике (`hasPower || outputsPower || conductivePower`, кроме источника) `I·0.6` hp/с.
  - **Свинцовые стены:** `lead-wall` (1×1, 320 hp, броня 4, 6 свинца) — множитель 0.25 за стену; `large-lead-wall` (2×2, 1280 hp, броня 6, 24 свинца) — множитель 0.08 (блок учитывается один раз, даже если луч пересекает 2 его тайла). Текстуры: `lead-wall.png` (32×32), `large-lead-wall.png` (64×64), `radioactive-wreck.png` (32×32) — ассеты пользователя из `D:\homework` (`leadwall.png`, `bigleadwall.png`, `rad.png`).
  - **Обломки:** класс `RadioactiveWreck` (`dushno.world.blocks`, `breakable = destructible = true`, внутренний `RadioactiveWreckBuild`); пока поле в точке обломков ≥ `wreckBreakThreshold` (0.6) — `canBreak=false`, здоровье восстанавливается, `canBeReplaced` не даёт ставить блоки сверху; когда радиация ниже порога — обломки ломаются и заменяются постройкой. Частицы: `motes`/`hotMotes` крупнее (1.0–3.0 / 1.6–4.4), чаще (каждые 9 тиков, 2–4 у источников, 3–8 у обломков).
  - **Радиоактивные предметы:** вклад хранящихся предметов `Σ radioactivity·amount·0.08` (максимум +6) теперь работает и у блоков логистики без базовой силы (конвейеры, мосты и т.п.). Юнит, несущий радиоактивные предметы (`unit.stack`), излучает `radioactivity·amount·0.06` (очень слабо).
  - ~~Улучшение «освинцован»~~ — убрано по решению пользователя (слишком сложно/неудобно). Ядра по-прежнему не излучают от хранимых предметов. Оверлеи `-ui` для тория лежат в `assets/sprites-override/ui/` (страница UI), мировые — в `assets/sprites-override/`.
- **Пар и Т3-заводы стандартных ресурсов из старого мода:** жидкость `dushno-steam` (газ, t=0.875, вязкость 1.2, спрайт `liquids/steam.png`); `steam-turbine` (Java, `DushnoPower.java`: ConsumeGenerator 3×3, health 925, power 11.5, `ConsumeItemFlammable(0.75)`, вода 15/с, выдаёт пар 5/с, drawer DrawDefault/DrawWarmupRegion/DrawRegion(-turbine)/DrawLiquidRegion×2, звук `loopSteam`, спрайты из старого мода); `phase-loom` (GenericCrafter 3×3: sand 10 + thorium 6 + silicon 6 + power 6 → phase-fabric 3, craftTime 180, DrawMulti(-bottom, DrawWeave, DrawDefault)); `slag-extractor` (Fracker 3×3: blast-compound + cryofluid → slag, attribute oil); `dismantler` (Separator 4×4: scrap 2 + slag 0.2 + power 6 → titanium 35 / thorium 30 / plastanium 25 / phase-fabric 10). Остальные заводы старого мода делают его собственные материалы (starium/перидиций/люмий/термит/тяжёлая и лёгкая нефть) и не переносились.
- **Выход пара у реакторов на воде:** `radioactive-reactor` теперь `SteamOutputGenerator` (`dushno.world.blocks.power`): при работе (productionEfficiency > 0.01) отдаёт в соседние принимающие блоки 0.03 пара/тик (1.8/с) напрямую (без хранения); если соседи не принимают — пар просто не выходит.
  - **Взрывы/разрушение реакторов:** событие `BlockDestroyEvent` для `dushno-radioactive-reactor` (поле S=26, 150 с) и `thorium-reactor` (S=18, 120 с) создаёт `Meltdown` — сильный источник с затуханием `S·(1−t/T)²` — и на следующий тик ставит блок `radioactive-wreck` (1×1, до 5 тайлов вокруг центра). Через T поле исчезает, обломки остаются инертными.
  - Визуал: бледные зелёные частицы (`motes`) вокруг источников, более яркие/частые (`hotMotes`) вокруг обломков. Переключатель `DushnoRadiation.enabled`; шаг 15 тиков.
  - **Нужны текстуры (плейсхолдеры уже стоят):** `assets/sprites/blocks/defense/lead-wall.png` — 32×32, непрозрачная текстура стены 1×1 (тайл); `assets/sprites/blocks/effect/radioactive-wreck.png` — 32×32, непрозрачная текстура обломков/расплавленного ядра реактора 1×1.

## Дейтерий, тритий и термоядерный реактор

- **Газы (`DushnoLiquids`):** `dushno-deuterium` (стабильный тяжёлый водород: gas, coolant, t=0.25, heatCapacity 1.8, viscosity 0.12, `freezing`; спрайт `liquids/deuterium.png` — ассет пользователя) и `dushno-tritium` (радиоактивный изотоп: gas, coolant, t=0.15, heatCapacity 1.5, viscosity 0.1, explosiveness 0.05, flammability 0.1, `freezing`; `liquids/tritium.png`).
- **`deuterium-extractor`** (GenericCrafter 3×3, 260 hp, ассеты `fordeuterium*.png` → `deuterium-extractor.png`, `-top`, `-vents`): вода 15/с + 2.5 энергии → дейтерий 6/с; drawer DrawMulti(DrawDefault, DrawRegion(-vents), DrawRegion(-top, spin 1.5)). Требования: lead 120, graphite 90, silicon 120, titanium 70, metaglass 50.
- **`tritium-breeder`** (GenericCrafter 3×3, 280 hp, спрайт `fortritium.png` → `tritium-breeder.png`): литий 2 + уран-235 1 (craftTime 120) + 4 энергии → тритий 3/с. Требования: copper 200, lead 150, silicon 160, titanium 110, thorium 90, metaglass 60.
- **`fusion-reactor`** (SteamOutputGenerator, 8×8 — спрайты newhorizon `hyper-reactor*.png` → `fusion-reactor*.png`): дейтерий 6/с + тритий 4/с + криожидкость 3/с → 700 энергии, выход `outputLiquid` гелий 1/с (liquidCapacity 30, `explodeOnFull=false`) и пар 15/с напрямую соседям (`steamOutput`); анимация плазмы `fusion-reactor-plasma-0..3` через `DrawAnimatedFrames` (аддитивно, тонировка `bfe9ff`, по warmup), слои `-bottom`, база, плазма, `-armor`, `-gate`. Требования: surge-alloy 600, superconductor 120, advanced-conductor 150, plastanium 450, phase-fabric 300, silicon 650, titanium 550, lead 800. Радиация: только при работе S=5.0; при разрушении — meltdown S=32 на 180 с и обломки `radioactive-wreck`.

## Слои-эффекты блоков и Overclocked Drill

- Добавлен `DrawAnimatedFrames` (`dushno.world.draw`): слой/серия кадров, показывается только при `warmup > 0.02` с прозрачностью по прогреву; умеет вращаться (`spin`, `rotateSpeed`), проигрывать кадры (`frames`, `frameDuration`), аддитивное смешивание.
- Пересмотрены все блоки с суффиксными спрайтами (эффекты больше не висят постоянно и не перекрывают друг друга):
  - `deuterium-extractor`: база; `-vents` (вспышки вентиляции) и вращающийся `-top` — только во время работы;
  - `slag-extractor`: база, `-liquid` (шлак через DrawLiquidRegion), вращающиеся `-rotator` и `-top` — при работе;
  - `phase-loom`: `-bottom`, вращающаяся `-weave` при работе, база;
  - `dismantler`: `-bottom`, `DrawLiquidTile` шлака, вращающийся `-spinner` при работе, база;
  - `plasma-reactor`: `-bottom`, база, `DrawLiquidTile` криожидкости, `DrawFlame`, `-cover` и `-glow` (аддитивно) — только при работе;
  - `plasma-turbine`: `-bottom`, жидкость, `-bottom2`, вращающиеся `-rotor`/`-rotor2` (±9°/тик) и `-glow` — при работе, `-top`/база на месте;
  - `radioactive-reactor`: `-bottom`, база, `DrawLiquidTile` воды, `DrawFlame`; убран неизвестный `unstableSpeed`; `-top` не используется;
  - `steam-turbine`: база, `DrawWarmupRegion` (`-top`, пульс по прогреву), вращающаяся `-turbine` при работе, `DrawLiquidRegion` только для воды (пар в том же `-liquid` не накладывается); `-liquid`-пар всё ещё виден в UI-баре жидкости;
  - `fusion-reactor`: `-bottom`, база, `-armor`, кадры `-plasma-0..3` (тонировка `bfe9ff`, аддитивно) и `-gate` (аддитивно) — только при работе.
- **`overclocked-drill`** (из старого мода `drill-20-overclocked-drill.*`, спрайты `overclocked-drill{,-rim,-rotator,-top}.png`): Drill 4×4, tier 6, drillTime 30, hardnessDrillMultiplier 4.5, rotateSpeed 12, drawRim, `pulverizeRed`/`mineHuge`, power 6 + криожидкость 0.1, liquidCapacity 10, envDisabled 16; требования graphite 350, silicon 600, thorium 150, phase-fabric 80; `shown`, `shownPlanets: serpulo`.

## Эффекты заводов: доработка

- Скорости вращения снижены (0.4–1.0°/тик), чтобы симметричные спрайты не выглядели статичными из-за стробоскопического эффекта: `deuterium-extractor` `-top` 1.0; `slag-extractor` `-rotator` 0.75, `-top` 0.5; `phase-loom` `-weave` 0.5; `dismantler` `-spinner` 0.4; `plasma-turbine` `-rotor`/`-rotor2` ±1.5.
- `fusion-reactor`: порядок слоёв `-bottom`, плазма (кадры `-plasma-0..3`, аддитивно, оттенок `b8ffd0`), корпус (DrawDefault), `-armor`, `-gate` (аддитивно, `b8ffd0`) — плазма теперь внутри корпуса, а не поверх него.
- Эффекты прошлых заводов (спрайты из модов-доноров, warmup-gated):
  - `aluminium-smelter` — исправлен прозрачный центр (скомпозирован old `mixing-foundry-bottom.png` + верхний слой) + `aluminium-smelter-top.png` (old `mixing-foundry-top.png`) и `DrawFlame(ffef99)`;
  - `aluminium-alloy-smelter` — `-rotator` (old `oil-refiner-rotator.png`, 0.75°/тик);
  - `lithium-separator` — `-top` (Exo `coolant-mixer-top.png`, 0.6);
  - `carbon-loom` — `-rotator` (old `thermite-mixer-rotator.png`, 0.75);
  - `conductor-press` — `-weave` (old `phase-loom-weave.png`, 0.5);
  - `superconductor-fabricator` — `-top` (Exo `b-stellar-furnace-top.png`, 0.6);
  - `oxygen-liquefier` — `-top` (old `oxygen-liquefier-top.png`, 0.6);
  - `helium-separator` — `-top` (Exo `b-silicon-kiln-top.png`, 0.8);
  - `plutonium-breeder` — `-top` (TIRPIS `uranium-reducer-top.png`, аддитивно 0.85).
  - У 10 улучшенных заводов из старого мода (DushnoUpgrades) проверены оригинальные drawer'ы старого мода: уже совпадают (DrawFlame/DrawFade/DrawLiquidTile/DrawRegion rotator) и используют скопированные `-top`/`-bottom`/`-rotator`/`-weave`. Для `uranium-enricher` эффект-спрайтов в донорах не найдено.

## Эффекты заводов: правки 2

- Вращение `-top` оставлено только у: `deuterium-extractor`, `lithium-separator`, `superconductor-fabricator`, `oxygen-liquefier`, `helium-separator`; у `slag-extractor` `-top` статичен (вращается только `-rotator`), у `phase-loom` `-weave` не вращается.
- `dismantler`: порядок слоёв исправлен — база, затем `DrawLiquidTile` шлака и вращающийся `-spinner` поверх (раньше спиннер был под непрозрачной базой).
- `phase-loom`: база скомпозирована из `phase-loom-bottom.png` + `phase-loom.png` (убрана дыра/наложение), `-weave` рисуется поверх базы без вращения.
- `conductor-press`: новая текстура из доноров — old `oil-purifier` (композит `oil-purifier-bottom.png` + `oil-purifier.png`) + `-rotator` (old `oil-purifier-rotator.png`, вращение 0.75°/тик при работе); `-weave` удалён.
- `fusion-reactor`: кадры плазмы `-plasma-0..3` переключаются кроссфейдом (`fadeFrames = true`: текущий затухает, следующий одновременно проявляется), прозрачность кадров 0.5 (`alpha = 0.5`), период кадра 6 тиков, оттенок `b8ffd0`.
- `DrawAnimatedFrames`: добавлено поле `fadeFrames` (кроссфейд кадров) и `warmupSpin` (фаза вращения = `totalTime`/`totalProgress`, т.е. скорость вращения ∝ прогреву).
- `fusion-reactor` (разгон как у `ImpactReactor`): `warmupSpeed = 0.002` (~6 с до 50%, ~19 с до 90%, ~38 с до 99%), `scaleWithWarmup = true`, `warmupExponent = 5` (`productionEfficiency = efficiency·warmup^5`) — мощность, гелий и пар выходят на максимум (700 эн., 1 гелий/с, 15 пар/с) по мере разгона. Плазма: `spin = true`, `warmupSpin = true`, `rotateSpeed = 1.2` (вращается медленно на старте и ускоряется до ~1.2°/тик), непрозрачность = `0.5·warmup` (от 0 до 0.5), кадры по-прежнему кроссфейдятся.

## Эффекты заводов: правки 3 (по исходникам доноров)

- Вращение `-top` оставлено только у `deuterium-extractor`, `lithium-separator`, `superconductor-fabricator`, `oxygen-liquefier`, `helium-separator`; у `fusion-reactor` вращается плазма (по прогреву). Остальные эффекты статичны (warmup-gated): `slag-extractor` `-rotator`/`-top`, `dismantler` `-spinner`, `phase-loom` `-weave`, `aluminium-alloy-smelter`/`carbon-loom`/`conductor-press` `-rotator`, `plasma-turbine` `-rotor`/`-rotor2`. По исходникам доноров вращаются `-turbine` у `steam-turbine` (old `DrawRegion rotateSpeed 2`) и `-rotator` у `scrapper` (old `DrawRegion spinSprite 2.25`).
- `phase-loom`: восстановлены оригинальные слои из `phase-loom.json` старого мода: `phase-loom-bottom` (плита) → `-weave` (статические жёлтые полосы, warmup-gated) → `phase-loom.png` (верхняя рамка с прозрачным окном, DrawDefault).
- `dismantler`: база непрозрачная (`dismantler.png`), поэтому эффект рисуется поверх: `DrawDefault` → `-spinner` (статичный, warmup-gated); `DrawLiquidTile` и `-bottom` не накладываются.

## Правки 4: вращение и обзор VE 2.1.3.6

- Вращение убрано у `-top` пяти блоков (`deuterium-extractor`, `lithium-separator`, `superconductor-fabricator`, `oxygen-liquefier`, `helium-separator`) — теперь они статичны; у `phase-loom` `-weave` статичен. Вращение возвращено: `slag-extractor` `-rotator`/`-top`, `dismantler` `-spinner`, `aluminium-alloy-smelter`/`carbon-loom`/`conductor-press` `-rotator`, `plasma-turbine` `-rotor`/`-rotor2`; также вращаются `-turbine` у `steam-turbine`, `-rotator` у `scrapper` и плазма `fusion-reactor`.
- Обзор обновления VE 2.1.3.4 → 2.1.3.6 (`saves/mods/martian238vanilla-expansion-mod1.zip`, 31.4 МБ): добавлено 26 файлов (в основном `status/java-written`: biological, charging, exhausted, frosted, pog, resonant, restraints, sentry-alert/seen, silverified, suppressed, thunder-charging, zenith-shielded и др.; блоки `silver-container`, `melon-cell-large`, `phoon-free-spore`, `dialog-block`), изменено 35 (6 блоков: `advanced-plastanium-wall(-large)`, `crack`, `meteor`, `stab`, `melon-cell`; 28 юнитов: `meta`, `meta-orb(-small)`, `pantype-missile*`, `thorium-blaster`, `thorium-bomber`, `fly-laser-drill`, `speaker`, `skibidi-bryde`, `surge-officer-spawn` и др.; 1 сектор). Наши импортированные из VE спрайты (omega, omicron, ray, corona, fast-power-weapon) не менялись.

## Правки 5: пульсы, ткацкий станок, плазма реактора

- `deuterium-extractor`, `superconductor-fabricator`, `helium-separator`: вместо статичного `-top` — `DrawFlame` с цветами `f59ad8` / `9fe8ff` / `a8e4ff` (тот же пульсирующий эффект, что у `aluminium-smelter`: спрайт `-top` + пульсирующие круги пламени по прогреву); у экстрактора дейтерия дополнительно статичный `-vents` при работе.
- `phase-loom`: drawer как у ванильного `phase-weaver` и old-mod `phase-loom` — `DrawRegion("-bottom")` → `DrawWeave` (вращение `-weave` + колеблющаяся линия цвета accent с alpha по warmup) → `DrawDefault` (верхняя рамка с окном).
- `fusion-reactor` плазма: вращение через `efficiencySpin` (угол накапливается по `productionEfficiency`, т.е. скорость ∝ выходу энергии; 2.5°/тик на полной мощности); кроссфейд кадров плавный: сначала проявляется следующий кадр (`nextA = clamp(f·1.6)`), предыдущий держится до ~0.37 перехода и затем гаснет (`curA = clamp((1−f)·1.6)`); все кадры рисуются одновременно с одним углом поворота. Непрозрачность = 0.5·warmup, `fadeFrames`, 4 кадра по 6 тиков.

## Правки 6: анимация плазмы по оригиналу, пульсы, VE-ресурсы

- **Плазма `fusion-reactor`:** разобрал `HyperReactor` (New Horizon, CFR) и `DrawPlasma` ванильного `impact-reactor` — там нет переключения кадров: все 4 слоя `-plasma-0..3` рисуются одновременно (additive), каждый вращается со своей скоростью `12 + i·6` °/тик (12, 18, 24, 30) по `totalProgress` (интеграл `warmup·delta`), альфа пульсирует `(0.3 + absin(...))·warmup`, размер слегка пульсирует, цвет от `plasma2` к `plasma1`. Поставил ванильный `DrawPlasma` с зелёными `c8ffd8`/`6fdc9f`; `SteamGeneratorBuild` теперь копит `totalProgress` и отдаёт его наружу.
- **Пульсы эффектов:** `deuterium-extractor`, `superconductor-fabricator`, `helium-separator` — вместо `DrawFlame`-кругов используется `DrawWarmupRegion` (белый цвет): пульсирует сама `-top`-текстура блока (alpha `warmup·(0.4 + 0.6·absin)`). У `aluminium-smelter` остался `DrawFlame` как был.
- **Паровая турбина:** убран `DrawWarmupRegion` (`-top`-скобки дублировали детали корпуса); остались корпус, вращающиеся `-turbine` (всегда, даже на холостом ходу) и `-liquid` (вода).
- **Вращающиеся элементы не пропадают на холостом ходу** (`alwaysActive = true` в `DrawAnimatedFrames`): `slag-extractor` `-rotator`/`-top`, `dismantler` `-spinner`, `aluminium-alloy-smelter`/`carbon-loom`/`conductor-press` `-rotator`, `plasma-turbine` `-rotor`/`-rotor2`, `steam-turbine` `-turbine`; `scrapper` и так рисует ротатор всегда.
- **UI:** `DrawAnimatedFrames.icons()` возвращает пустой массив — эффект-слои больше не попадают в UI-иконку (починило `plutonium-breeder`).
- **Ресурсы из VE:** добавлены предметы `dushno-quartz` (Кварц, спрайт VE quartz), `dushno-gold` (Золото, спрайт VE gold), `dushno-reinforced-glass` (Улучшенное стекло, заглушка — спрайт VE sugar). `carbon-fiber` текстурa заменена на VE `silicide.png`. `conductor-press` теперь требует `gold 1` (titanium 2, silicon 2, gold 1); `dismantler` в результаты добавлен `dushno-gold` с весом 5 (≈4.8%). Рецепты/блоки для кварца и улучшенного стекла пока не добавлены.

## Правки 7: ванильные разборщик/ткач, наш разборщик, слой gate

- `fusion-reactor`: слой `-gate` («палка») удалён из drawer; спрайт `fusion-reactor-gate.png` удалён пользователем и обратно не добавляется.
- `DushnoOverrides`: ванильный `disassembler` (Separator) — результаты `sand 8, graphite 4, titanium 4, uranium-238 4, gold 1` (вместо тория уран-238 + маленький шанс золота ~4.8%), в требованиях постройки торий заменён на `uranium-238`. Ванильный `phase-weaver`: потребляет `uranium-235` вместо тория (замена в `ConsumeItems.items` + `itemFilter`), в требованиях постройки торий → `uranium-238`.
- Наш `dismantler` переименован: EN «Slag Separator», RU «Шлаковый сепаратор» (чтобы не совпадало с ванильным «Разборщиком»); результаты: titanium 35, thorium 3 (было 30), uranium-238 15, plastanium 25, phase-fabric 10, gold 5.
- `phase-loom`: выход `phase-fabric` 3 → 4 за те же ресурсы.

## Правки 8: композиты, заводы композитов, кварц и стекло

- **Спрайты пользователя** из `D:\Downloads\спрайты` разложены по проекту:
  - `радолит.png` → `sprites/items/radolite.png`;
  - `термощит.png` → `sprites/items/thermoshield.png`;
  - `проводящая пластина.png` → `sprites/items/conductive-plate.png`;
  - `проводящая панель.png` → `sprites/items/conductive-panel.png`;
  - `улучшенное стекло.png` → `sprites/items/reinforced-glass.png` (заменил заглушку VE `sugar`);
  - `ванильное стекло.png` → `sprites-override/item-metaglass.png` + `sprites-override/ui/item-metaglass-ui.png` (замена текстуры ванильного метастекла).
  - Спрайт `quartz` отдельным файлом не приходил — остался из VE.
- **Новые предметы композитов** (`DushnoItems`): `dushno-conductive-plate` (Проводящая пластина; charge 0.8, hardness 3, cost 1.6), `dushno-conductive-panel` (Проводящая панель; charge 1.6, hardness 4, cost 2.6), `dushno-thermoshield` (Термощит; hardness 4, cost 2.8, healthScaling 0.9), `dushno-radolite` (Радолит; hardness 5, cost 3.4, radioactivity 1.0, healthScaling 1.0). Все привязаны к Серпуло.
- **`MultiCrafter`** (`src/dushno/world/blocks/production/MultiCrafter.java`) — наследник `GenericCrafter` с несколькими рецептами (входы/выходы/время на рецепт; энергия, вместимость и drawer общие). Выбор рецепта — кнопками с иконками в меню конфигурации (`configure`, сохраняется в `saveConfig`); при смене рецепта прогресс сбрасывается. `shouldConsume` требует наличия входов и места под выход, поэтому энергия не тратится впустую. Выходы и остатки от прошлого рецепта выталкиваются в соседние блоки (`dump`), входы не выгружаются.
- **Заводы композитов** (`DushnoBlocks`, `shown`, `shownPlanets: serpulo`, пустые требования):
  - `quartz-separator` (1×1, без энергии, 40 тиков; спрайты VE `quartz-separator*`): `sand 2 → quartz 1`; `-rotator` вращается всегда, `-top` статичен.
  - `composite-press` «Композитный пресс» (3×3, 3 эн/с, 30 предметов; спрайты VE `hydraulic-press`: `composite-press.png` = bottom+top композит, `-rotator` вращается всегда): рецепт 1 — `plastanium 2 + gold 1 → conductive-plate 1` (60 тиков); рецепт 2 — `quartz 2 + metaglass 2 → reinforced-glass 2` (60 тиков).
  - `thermopress` «Термопресс» (4×4, 5 эн/с, 40 предметов; old `lumium-smelter` + `-top`, `DrawFlame` `ffb066`, `flameRadius 4`, `flameRadiusIn 2.2`): рецепт 1 — `tungsten 2 + carbon-fiber 1 + graphite 2 → thermoshield 1` (90 тиков); рецепт 2 — `carbon-fiber 2 + advanced-conductor 2 + gold 1 → conductive-panel 1` (90 тиков).
  - `radiation-press` «Радиационный пресс» (3×3, 7 эн/с, 30 предметов; old `molecular-reassembler`: `-bottom` → `DrawArcSmelt` зелёный `8fe6a0`/`d8ffe0` → база): `lead 4 + plastanium 2 + reinforced-glass 2 → radolite 1` (120 тиков). Сам блок не числится источником радиации; хранящийся радолит добавляет радиацию по общему правилу `radioactivity·amount·0.08`.
- Локализация EN + RU добавлена в `bundle.properties` / `bundle_ru.properties` (предметы, 4 блока).
- Сборка: `BUILD OK`, jar 2 973 042 байт; headless-тест: `1 mods loaded`, ошибок/отсутствующих спрайтов и звуков нет.

## Правки 9: ядерный реактор, распад при взрыве, показ рецептов

- **Переименование:** `dushno-radioactive-reactor` — EN «Nuclear Reactor», RU «Ядерный реактор» (id и ключи сохранены для совместимости сохранений и радиации). Описание обновлено.
- **Слой жидкости:** у реактора `DrawLiquidTile` (вода и криожидкость) перенесён под `DrawDefault` (порядок: `-bottom` → жидкость → база → `DrawFlame`). Синяя полупрозрачная текстура больше не рисуется поверх корпуса, жидкость видна только в окне реактора.
- **Новая модель — `ThermalReactor`** (`src/dushno/world/blocks/power/ThermalReactor.java`, наследник `PowerGenerator`; JSON `radioactive-reactor.json` переведён на этот тип, старые `consumes`/`outputLiquid`/`explodeOnFull` убраны):
  - топливо — любой радиоактивный предмет (приоритет по выбору: U-235 > плутоний > радолит > торий > U-238), расход: 1 топливо + 2 графита за 360 тиков; графит принимается до 8 шт., топливо — до 32 шт. (итого `itemCapacity` 40);
  - нагрев: `heatIn = 0.11/с · heatMult(топливо) · (топливо / 32)`; множители: U-235 — нагрев ×1.0, мощность ×1.0; плутоний — ×1.75 / ×1.35; радолит — ×1.45 / ×1.15; торий — ×0.9 / ×0.85; U-238 — ×0.5 / ×0.6; прочие радиоактивные — ×0.8 / ×0.8;
  - охлаждение: вода — 0.02 тепла за единицу, криожидкость — 0.05 за единицу; общий лимит расхода 6 ед./с; вода расходуется первой, криожидкость добирает остаток. При наличии хладагента уже накопленный жар дополнительно снижается со скоростью 0.25/с; без топлива пассивное охлаждение 0.006/с;
  - без воды/криожидкости (или при нехватке охлаждения, например полный плутоний на воде: 0.1925 > 0.12 тепла/с) жар растёт до 1.0 → `kill()` → взрыв с параметрами блока (`explosionRadius 20`, `explosionDamage 9000`, `explosionShake 8/20`, `explosionMinWarmup 0.8`); при жаре > 0.35 идёт дым `Fx.reactorsmoke`, свет меняется от голубого к красному;
  - выходы как раньше: 46 эн. × множитель мощности топлива, `dushno-radioactive-water` 0.5/с в буфер (выгружается в соседей; если её некуда девать, буфер заполняется и реактор остаётся без охлаждения), пар 1.8/с соседям; состояние (`heat`, `burnProgress`, `warmup`, `totalProgress`) сохраняется в сейвах (revision 2);
  - в статах — таблица топлива, таблица хладагентов и выходы; добавлена шкала «Heat».
- **Радиация при взрыве:** `WRECK_STRENGTH_RADIOACTIVE` 26 → 64 (×2.46, радиус поля ≈ 80 тайлов), `WRECK_LIFETIME_RADIOACTIVE` 150 → 180 с. Точечная интенсивность в эпицентре 64 (урон юнитам ~77 hp/с, электронике ~38 hp/с), обломки остаются горячими/неразрушаемыми ~2.6 мин. `thorium-reactor` и `fusion-reactor` не менялись.
- **Показ рецептов `MultiCrafter`:**
  - в статах блока (окно «?» / база) — статистика `stat.dushno-recipes` со списком всех рецептов (иконки входов → выходы, время);
  - при наведении на **построенный** завод в мире (`MultiCrafterBuild.display`) — строка «Текущий рецепт» и список рецептов с подсветкой текущего (`> 1.`);
  - при наведении/выборе завода в **меню постройки** (`DushnoHoverInfo`, `Trigger.update`, рефлексия к `PlacementFragment.topTable/menuHoverBlock`) — панель со списком рецептов добавляется в ванильную информацию о блоке над меню.
- Локализация EN/RU: новые ключи `stat.dushno-reactor-fuel`, `stat.dushno-reactor-fuel-info`, `stat.dushno-reactor-fuel-note`, `stat.dushno-reactor-coolant`, `stat.dushno-reactor-coolant-info`, `stat.dushno-recipes`, `dushno-recipe-current`.
- Сборка: `BUILD OK`, jar 2 986 771 байт; headless-тест: `1 mods loaded`, ошибок нет.

## Правки 10: радолит-щит, новые хладагенты, термоядерный реактор

- **Радолит — щит, а не источник радиации:** `radioactivity` у `dushno-radolite` убран (0); описание предмета и «Радиационного пресса» исправлено; из списка топлива ядерного реактора радолит удалён.
- **Стены из радолита** (`DushnoBlocks`, `Category.defense`, `shown`): `radolite-wall` (1×1, 480 hp, броня 6, 4 радолита, ослабление радиации ×0.12) и `large-radolite-wall` (2×2, 1920 hp, броня 8, 16 радолита, ×0.03). Для сравнения: свинцовые ×0.25 / ×0.08. Спрайты — перекрашенные в сине-серый с бледно-зелёными вкраплениями `lead-wall`/`large-lead-wall`. `DushnoRadiation.shieldFactor` теперь учитывает все 4 типа стен (каждый блок/тайл учитывается один раз).
- **Хладагенты:** ядерный и термоядерный реакторы принимают 4 жидкости: вода — 0.02 тепла за единицу, кислород — 0.035, криожидкость — 0.05, гелий — 0.065; общий лимит расхода 6 ед./с, расходуются от слабого к сильному (вода → кислород → криожидкость → гелий). В статах обоих реакторов — таблица хладагентов; в drawer ядерного реактора добавлены `DrawLiquidTile` для кислорода и гелия (всё ещё под корпусом).
- **Радиация при взрыве:** `thorium-reactor` 18 → 45, `fusion-reactor` 32 → 80 (сроки 120 с / 180 с без изменений); ядерный реактор — 64 / 180 с.
- **Термоядерный реактор — новый класс `FusionReactor`** (`src/dushno/world/blocks/power/FusionReactor.java`, наследник `PowerGenerator`; в `DushnoPower` заменяет `SteamOutputGenerator`):
  - топливо: дейтерий 6/с + тритий 4/с расходуются непрерывно, пока есть оба и блок включён; разгон как раньше: `warmupSpeed 0.002`, мощность и выходы × `warmup^5`, 700 эн.;
  - выходы: гелий 1/с и пар 15/с напрямую в соседние принимающие блоки (масштабируются `productionEfficiency`); гелий оставлен, т. к. это физически обосновано: D-T реакция `²H + ³H → ⁴He + n + 17.6 МэВ`, гелий-4 — «зола» реакции, которую необходимо откачивать из плазмы; вывод в соседние трубы/ёмкости, а не в общий буфер хладагентов (чтобы произведённый гелий не расходовался как coolant);
  - тепло: `heatIn = 0.09/с` при горении; при наличии хладагента накопленный жар дополнительно снижается 0.25/с, без горения пассивное охлаждение 0.008/с; без охлаждения жар доходит до 1.0 примерно за 11 с (плюс запас жидкости в буфере 30 ед.) → `kill()`;
  - расплав: взрыв слабый и неразрушительный — `explosionDamage 0`, `explosionRadius 0`, `explosionBreaksProps false`, без файерболов/луж/тряски/подпалин; эффект `Fx.smokeCloud`, звук `Sounds.explosionDull`; уничтожается только сам реактор, после чего `DushnoRadiation` создаёт поле расплава силой 80 на 180 с и радиоактивные обломки. Радиация при работе — как раньше 5.0;
  - шкала Heat, дым при жаре > 0.25, свет от зелёного к красному; в сейв пишутся `heat`, `warmup`, `totalProgress` (revision 2).
- Локализация EN/RU обновлена (радолит, стены из радолита, оба реактора).
- Сборка: `BUILD OK`, jar 2 998 260 байт; headless-тест: `1 mods loaded`, ошибок нет.

## Правки 11: исправление жидкостных буферов реакторов

- **Причина:** оба реактора принимали жидкости через общий буфер `liquids` без ограничений по типу. Избыток воды/криожидкости (трубы качают больше, чем расходуется, а без нагрева расход равен нулю) или накопленная радиоактивная вода занимали весь `liquidCapacity` и блокировали приём топлива/другого хладагента — реактор останавливался. В термоядерном реакторе произведённый гелий и вода-хладагент также могли вытеснять дейтерий/тритий.
- **Решение (в духе прежней ванильной системы потребителей, с квотами):** у каждого типа жидкости своя небольшая квота в общем буфере, приём (`acceptLiquid`) ограничен квотой, а не общим объёмом:
  - ядерный реактор (`liquidCapacity 40`): на каждый хладагент ≤ 8 ед., суммарно все хладагенты ≤ 16 ед., выходная радиоактивная вода ≤ 16 ед. Итого максимум 32 ≤ 40. Радиоактивная вода выгружается `dumpLiquid` каждый тик; если её некуда девать, она просто перестаёт накапливаться на 16 ед. и не мешает охлаждению и работе реактора;
  - термоядерный реактор (`liquidCapacity 30 → 40`): дейтерий ≤ 10 ед., тритий ≤ 10 ед., каждый хладагент ≤ 8 ед., суммарно хладагенты ≤ 16 ед. Итого максимум 36 ≤ 40. Топливо и охлаждение больше не могут вытеснить друг друга; гелий и пар по-прежнему выводятся напрямую в соседние блоки и буфер не занимают.
- **Порядок расхода хладагентов изменён на «сильный первым»:** гелий → криожидкость → кислород → вода. Слабый хладагент больше не может занять весь лимит 6 ед./с и помешать работе подключённого сильного; при наличии только воды она по-прежнему используется одна.
- Тепловая модель, мощности охлаждения (вода 0.02, кислород 0.035, криожидкость 0.05, гелий 0.065), радиация при расплавах (64/45/80) и остальные механики без изменений.
- Сборка: `BUILD OK`, jar 2 998 477 байт; headless-тест: `1 mods loaded`, ошибок нет.

## Правки 12: панель рецептов, статы реакторов, непрерывное топливо, формула нагрева, свойства кислорода/гелия

- **Панель рецептов у всех блоков:** `PlacementFragment.topTable` — это внешняя рамка; ванилла очищает и перестраивает её первый дочерний `Table` (внутренний контент), а `DushnoHoverInfo` добавлял `RecipePanel` прямо во внешнюю рамку, поэтому панель не очищалась при смене блока и висела у всех блоков. Теперь панель добавляется во внутренний контент-`Table` (ищется как первый дочерний `Table`, не `RecipePanel`); при смене блока ванилла его очищает.
- **Статы реакторов:** значения `StatValue` для топлива/хладагентов/выходов теперь оборачиваются в отдельный под-`Table` (одна ячейка в `inset`), а не добавляют строки прямо в `inset` — из-за этого раньше ломалась вёрстка (смещение/наложение строк). Текст переносится (`width 330`, `wrap`), ключ `stat.dushno-reactor-coolant-info` сокращён до `%s heat per unit` / `%s тепла за единицу` (лимит 6 ед./с убран — его больше нет).
- **Непрерывное топливо ядерного реактора:** предметы топлива и графита при поступлении (`handleItem`/`handleStack`/`acceptStack`) переводятся в дробные резервы (`fuelReserve` по типам, `graphiteUnits`), а не лежат в `items` целыми штуками. Каждый тик сжигается `delta()/itemDuration` ед. топлива и `×2` графита; состав смеси расходуется пропорционально, нагрев и мощность считаются по средневзвешенным множителям смеси × остаток топлива / 32. Наполнение идёт до 32 ед. топлива и 8 ед. графита, приём — только если есть место под целый предмет; в буфере всегда ~31–32 ед. топлива и 7–8 графита, без скачков «полный → 0». Добавлены шкалы Fuel и Graphite; сейв — revision 3 (резервы, heat, warmup, totalProgress) с миграцией старых сохранений (rev 2 и ниже: предметы из `items` переносятся в резервы).
- **Формула нагрева (оба реактора):** лимит расхода 6 ед./с удалён. За тик: `coolingAvailable = Σ (запас жидкости × её теплоёмкость охлаждения)`; `need = heatOut + heat·0.25·dt`; `removal = min(coolingAvailable, need)`; расходуется ровно столько жидкости, сколько нужно для `removal` (сильные хладагенты первыми: гелий → криожидкость → кислород → вода); `heat += heatOut − removal`. Если охлаждения не хватает (`coolingAvailable < heatOut`), расходуется весь запас и нагрев растёт ровно на `heatOut − coolingAvailable`. Без горения пассивное охлаждение 0.006/с (ядерный) / 0.008/с (термоядерный). Квоты буфера сохранены: ядерный — 8 ед. на хладагент, 16 суммарно, 16 на радиоактивную воду; термоядерный — 10 дейтерия, 10 трития, 8 на хладагент, 16 суммарно; `liquidCapacity` 40 у обоих.
- **Кислород и гелий (ближе к реальности):**
  - `oxygen` (жидкий кислород): `temperature 0.08`, `heatCapacity 0.25`, `viscosity 0.2`, `explosiveness 0`, `flammability 0`, `boilPoint 0.15`, `gasColor dff1ff`, `coolant = true`, эффект `freezing` (LOX кипит при ~90 K, невзрывоопасен сам по себе, маловязкий, теплоёмкость ниже воды);
  - `helium` (газообразный He-4): `gas = true`, `temperature 0.08`, `heatCapacity 0.5`, `viscosity 0.05`, `explosiveness/flammability 0`, `gasColor f2fbff`, `coolant = true`. Гелий уже был газом (`gas = true`), поэтому отдельный дублирующий «газообразный гелий» не добавлялся: выход термоядерного реактора — это тот же газообразный гелий (зола D-T). Описания EN/RU уточнены.
- Сборка: `BUILD OK`, jar 3 000 695 байт; headless-тест: `1 mods loaded`, ошибок нет.

## Правки 13: целые предметы, жидкий и газообразный гелий

- **Отмена дробных резервов (исправление Правок 12):** ядерный реактор снова хранит топливо и графит целыми предметами в обычном `items` (`acceptItem`, `getMaximumAccepted`, `items.remove`). Сжигание — дискретное: 1 топливо + 2 графита за 360 тиков (`burnProgress`), выбор топлива по приоритету (U-235 > плутоний > торий > U-238). Шкалы Fuel и Graphite оставлены, но считаются по целым предметам. Сейв — revision 2 (heat, burnProgress, warmup, totalProgress), совместим со старым форматом. «Непрерывность» относится только к жидкостям и газам: расход топлива/хладагентов fusion-реактора и охлаждение обоих реакторов считаются дробно каждый тик, без скачков.
- **Жидкий гелий** (`dushno-helium`, существующий ресурс) — теперь именно жидкость (`gas` убран): `coolant = true`, `temperature 0.02`, `heatCapacity 0.5`, `viscosity 0.02`, `boilPoint 0.03`, `gasColor f2fbff`, `effect freezing`. Название: EN «Liquid Helium», RU «Жидкий гелий»; описание про криогенную жидкость с температурой кипения ~4 K. Спрайт заменён на каплю (перекрашенный `oxygen.png` → `helium.png`).
- **Газообразный гелий** (`dushno-helium-gas`, новый ресурс «Helium Gas» / «Газообразный гелий»): `gas = true`, `coolant = false`, `temperature 0.42`, `heatCapacity 0.5`, `viscosity 0.05`, `explosiveness/flammability 0`, `gasColor f2fbff`, `effect none`; спрайт — прежняя газовая текстура гелия (`helium-gas.png`). Выход термоядерного реактора переведён на `heliumGas` (D-T → ⁴He + n + 17.6 МэВ): 1/с в соседние блоки. Хладагентом обоих реакторов остаётся жидкий гелий (`dushno-helium`), кислород — жидкий кислород.
- Описания EN/RU обновлены (жидкий гелий, газообразный гелий, сепаратор гелия, термоядерный и ядерный реакторы, сверхпроводник).
- Сборка: `BUILD OK`, jar 3 001 299 байт; headless-тест: `1 mods loaded`, ошибок нет.

## Правки 14: ключи статов, шкалы хладагента и радиоактивной воды

- **«???dushno-reactor-coolant-info???» в статах:** код вызывал `Core.bundle.format("dushno-reactor-coolant-info", ...)` без префикса `stat.`, а ключи в бандле называются `stat.dushno-reactor-*`. Исправлены все три вызова: `stat.dushno-reactor-coolant-info`, `stat.dushno-reactor-fuel-info`, `stat.dushno-reactor-fuel-note`.
- **Шкалы ядерного реактора:** убраны шкалы Fuel и Graphite (топливо и графит — предметы, видны в предметном буфере). Стандартная динамическая шкала `liquid` удалена (`removeBar("liquid")`), вместо неё:
  - `coolant` — «Хладагент: <запас>/16 (<расход>/с)», заполнение = суммарный запас хладагентов / 16, расход — сглаженная скорость потребления жидкости/газа в ед./с;
  - `radioactiveWater` — «Радиоактивная вода: <запас>/16», цвет и заполнение по выходной жидкости;
  - `heat` — шкала нагрева.
- **Шкалы термоядерного реактора:** динамическая `liquid` удалена; добавлены отдельные шкалы дейтерия и трития («<жидкость>: <запас>/10»), шкала `coolant` («Хладагент: <запас>/16 (<расход>/с)») и `heat`. Потребление хладагента в обоих реакторах считается непрерывно каждый тик; дискретность подачи идёт от труб/кондуктов самой игры.
- Новые ключи бандла: `dushno-reactor-liquid-bar = %s: %s/%s`, `dushno-reactor-coolant-bar = %s: %s/%s (%s/s)` (RU: `(%s/с)`).
- Сборка: `BUILD OK`, jar 3 002 817 байт; headless-тест: `1 mods loaded`, ошибок нет.

## Правки 15: формат бандла `{0}` и разделение шкал хладагента

- **Причина `%s` на экране:** `Core.bundle.format` в Mindustry использует плейсхолдеры `{0}`, `{1}`, …, а не `%s`. Все ключи переведены на `{0}`-формат: `stat.dushno-reactor-fuel-info`, `stat.dushno-reactor-fuel-note`, `stat.dushno-reactor-coolant-info`, `dushno-reactor-liquid-bar`, `dushno-reactor-coolant-bar`, `dushno-reactor-coolant-use`.
- **Двойной слэш в «ед./сек»:** `StatUnit.perSecond.localized()` уже содержит ведущий слэш (`/сек`), поэтому лишний `"/"` в статах убран (топливо/выходы обоих реакторов).
- **Шкалы хладагента разделены на две:**
  - `coolant` — «Хладагент: <запас>/16»: текущий объём жидкости/газа-хладагента в буфере (сумма всех хладагентов) и общая квота 16 ед. (на каждый хладагент ≤ 8 ед.);
  - `coolantUse` — «Расход хладагента: <расход>/с»: сглаженная скорость потребления хладагента в единицах в секунду (заполнение шкалы — `расход/10` для наглядности);
  - `radioactiveWater` у ядерного реактора — «Радиоактивная вода: <запас>/16»;
  - `heat` — нагрев; у термоядерного также отдельные шкалы дейтерия и трития «<газ>: <запас>/10».
  - «Расход» — это именно объём хладагента в ед./с, а не снятое тепло; тепло в ед./с = расход × коэффициент хладагента (вода 0.02, кислород 0.035, криожидкость 0.05, жидкий гелий 0.065).
- Сборка: `BUILD OK`, jar 3 003 178 байт; headless-тест: `1 mods loaded`, ошибок нет.

## Правки 16: шкалы реакторов по вместимости и цвет активного хладагента

- **Переполнение буфера («дейтерий 30/10»):** `acceptLiquid` только разрешал/запрещал приём, а источник (труба/бак/мост) мог передать крупный пакет жидкости через `handleLiquid` в обход квоты. Теперь `handleLiquid` в обоих реакторах обрезает добавляемое количество по квотам (дейтерий/тритий ≤ 10, каждый хладагент ≤ 8, суммарно хладагенты ≤ 16, всего ≤ `liquidCapacity 40`).
- **Шкалы объёма без цифр и по вместимости:** все жидкостные шкалы считаются как `запас / liquidCapacity (40)`; текст объёма «X/Y» со шкал убран (заполнение шкалы и есть объём):
  - термоядерный: «Дейтерий» (цвет дейтерия), «Тритий» (цвет трития), шкала хладагента, шкала расхода, «Нагрев»;
  - ядерный: шкала хладагента, шкала расхода, «Радиоактивная вода» (цвет жидкости), «Нагрев».
- **Шкала хладагента:** подпись — имя активного хладагента (того, что снял больше всего тепла за тик; если расхода нет — последнего использованного, пока он в буфере, иначе самого abundant из оставшихся; если пусто — «Хладагент»/«Coolant»), цвет шкалы — цвет этого хладагента (`activeCoolant`).
- **Шкала расхода:** подпись «Расход хладагента: X/с» / «Coolant use: X/s» без изменений, цвет перекрашен в красноватый (`ff7a6e`) для отличия от шкалы объёма.
- Сборка: `BUILD OK`, jar 3 004 068 байт; headless-тест: `1 mods loaded`, ошибок нет.

## Правки 17: шкалы по конкретным квотам и раздел «Буфер жидкостей» в статах

- **Шкалы объёма переведены на конкретные квоты жидкостей** (чтобы шкала заполнялась до конца):
  - термоядерный: дейтерий `запас/10`, тритий `запас/10`;
  - оба реактора: шкала хладагента — `запас активного хладагента/8` (подпись и цвет — по активному хладагенту);
  - ядерный: радиоактивная вода `запас/16`;
  - шкала расхода без изменений (`clamp(расход/10)`, красный цвет).
- **Новый стат `stat.dushno-reactor-buffer` («Буфер жидкостей» / «Fluid buffer»):** перечисляет все квоты с иконками:
  - термоядерный: дейтерий — до 10 ед., тритий — до 10 ед., вода/кислород/криожидкость/жидкий гелий — до 8 ед. каждого, все хладагенты вместе — до 16 ед., общая вместимость — 40 ед.;
  - ядерный: вода/кислород/криожидкость/жидкий гелий — до 8 ед. каждого, все хладагенты вместе — до 16 ед., радиоактивная вода — до 16 ед., общая вместимость — 40 ед.
- Ключи бандла: `stat.dushno-reactor-buffer`, `dushno-reactor-buffer-row = до {0} ед.`, `dushno-reactor-buffer-coolant-total = Все хладагенты вместе: до {0} ед.`, `dushno-reactor-buffer-total = Общая вместимость жидкостей: {0} ед.` (EN аналогично).
- Сборка: `BUILD OK`, jar 3 004 645 байт; headless-тест: `1 mods loaded`, ошибок нет.

## Правки 18: плазменный реактор, вращение только при работе, кварцевая руда

- **Плазменный реактор переработан (`PlasmaReactor`, `src/dushno/world/blocks/power/PlasmaReactor.java`; JSON `plasma-reactor.json` удалён, блок создаётся в `DushnoPower`):**
  - очень эффективный: 400 МВт + плазма 6/с; топливо — 3 урана-235 + 1 взрывчатая смесь + 2 импульсного сплава за 360 тиков (6 с); лимиты предметов: U-235 12, взрывчатка 4, сплав 8;
  - очень опасный: требует хладагент (вода/кислород/криожидкость/жидкий гелий, та же тепловая модель и квоты 8/16, что у ядерного реактора; тепло 0.13/с, при 100% — расплав); буфер плазмы 24 ед., если плазму не отводить (нужно 2 турбины или трубы), при заполнении буфера — взрыв;
  - взрыв катастрофический: радиус 24, урон 12000, тряска 10/24, 8 файерболов, шанс поджога 0.6, подпалины, 12 луж плазмы, эффект `massiveExplosion`, звук `explosionReactor2`; после уничтожения `DushnoRadiation` создаёт поле расплава силой 56 на 150 с и радиоактивные обломки; радиация при работе 3.0;
  - шкалы: Heat, хладагент (активный, цвет/имя), расход хладагента, Plasma (буфер плазмы); статы: топливная смесь, хладагенты, буфер жидкостей (хладагенты 8/16, плазма 24, всего 40), выход плазмы 6/с.
- **Плазменная турбина:** мощность 80 → 160 МВт (потребление плазмы 3/с прежнее); роторы (`-rotor`, `-rotor2`) — `efficiencySpin`, вращаются только при работе.
- **Вращающиеся элементы больше не вращаются на холостом ходу:** в `DrawAnimatedFrames` режим `efficiencySpin` для не-генераторов теперь использует фактический `build.warmup()` (раньше при `alwaysActive` брался `w = 1`, и крафтеры крутились всегда). Всем вращающимся слоям с `alwaysActive = true` добавлен `efficiencySpin = true`: `aluminium-alloy-smelter`, `carbon-loom`, `conductor-press`, `quartz-separator`, `composite-press`, `steam-turbine` (Java), `dismantler`, `slag-extractor` (`-rotator`, `-top`), `plasma-turbine` (`-rotor`, `-rotor2`) (JSON). Слои остаются видимыми, но угол поворота накапливается только при работе (warmup/КПД > 0); `DrawRegion` у `scrapper` уже использовал `totalProgress` и останавливался сам.
- **Кварцевая руда из Vanilla Expansion:** добавлен `ore-wall-quartz` (`OreBlock`, `wallOre = true`, `oreDefault = false`, `useColor = true`, 3 варианта, дроп — `dushno-quartz`); спрайты VE `ore-wall-quartz1..3.png` скопированы в `assets/sprites/blocks/environment/`. Как и остальные руды, пока не размещается на картах.
- Локализация EN/RU: добавлены/обновлены ключи плазменного реактора, турбины, `stat.dushno-plasma-recipe`.
- Сборка: `BUILD OK`, jar 3 018 703 байт; headless-тест: `1 mods loaded`, ошибок нет.

## План на будущее: композиты для улучшенных конвейеров

Цель: обычные конвейеры на скорости 22 / 33 / 44 и пачковые конвейеры на 20 / 30 / 50 предметов в пачке (пластановый — 10). Есть 4 готовых композита (проводящая пластина, проводящая панель, термощит, радолит); предлагается закрыть 6 конвейерных тиров так:

| Конвейер | Материал | Статус | Роль |
|---|---|---|---|
| Лента 22 | Проводящая пластина | есть (T4) | лёгкая проводящая лента |
| Лента 33 | Проводящая панель | есть (T5) | плетёный углепластик с дорожками |
| Лента 44 | **Магнопласт** (Magnoplast) | новый (T6) | магнитный скользящий композит: проводящая панель 2 + сверхпроводник 1 + термощит 1 |
| Пачки 20 (чуть быстрее пластана) | Термощит | есть (T5) | керамико-металлическая износостойкая лента для тяжёлых пачек |
| Пачки 30 (ещё быстрее) | **Углекерамика** (Carboceramic) | новый (T5–T6) | углепластик 2 + термощит 1 + проводящая панель 1 |
| Пачки 50 (та же скорость, что у 30) | **Гелиопласт** (Helioplast) | новый (T7, эндгейм) | сверхпроводник 2 + проводящая панель 2 + термощит 1 (+ радиолит 1 как вариант) |

Итого новых композитов — 3 (магнопласт, углекерамика, гелиопласт), они же дают задел для других улучшенных блоков (ускорители, сортировщики, броня). Рецепты/заводы (расширение термопресса или отдельный сборочный пресс T6–T7) и сами конвейеры — отдельным этапом.

## Правки 19: руда кварца, сепаратор кварца, радиация обогатителя/бридера, сохранение рецепта

- **Кварцевая руда:** `ore-wall-quartz` → обычная руда `ore-quartz` (`wallOre` убран, руд в стенах не делаем); спрайты `ore-wall-quartz1..3.png` переименованы в `ore-quartz1..3.png`.
- **Сепаратор кварца:** вход песка увеличен с 2 до 10 (`sand 10 → quartz 1`, 40 тиков, без энергии).
- **Радиация `uranium-enricher` и `plutonium-breeder`:** теперь зависят от содержимого: если в блоке нет радиоактивных предметов — радиация 0; если есть, но блок не работает (нет энергии/места/входов) — 60% от базовой силы (2,4 у обогатителя, 3,6 у бридера); при работе (efficiency > 0.01) — полная базовая (4 и 6) + вклад хранящихся радиоактивных предметов по общему правилу. Реализовано в `DushnoRadiation.strength` (`isWorkerRadiator`).
- **Сброс рецепта у `MultiCrafter` при перезаходе:** `saveConfig` в Mindustry не пишет конфиг в сейв автоматически. Добавлены `write/read` (revision 1): `recipeIndex` сохраняется как int и читается с клампом; старые сейвы (revision 0) получают рецепт 0.
- **Документ ресурсов:** создан `docs/resources.md` — все предметы (33) и жидкости/газы (12) Серпуло в модде, ниже — все цепочки производства (ванильные, улучшенные, наши, композиты, энергетика/реакторы) и список ресурсов без текущего применения.
- Сборка: `BUILD OK`, jar 3 018 471 байт; headless-тест: `1 mods loaded`, ошибок нет.

## Правки 20: сжижение гелия через газ + ранний источник гелия

- **`helium-separator`** переименован в «Сжижитель гелия» / «Helium Liquefier» и теперь потребляет **газообразный гелий 4/с + криожидкость 6/с** (60 тиков, 2.5 эн., `liquidCapacity 60`) → **жидкий гелий 4/с**.
- **Новый ранний слабый источник газообразного гелия — `helium-extractor`** («Экстрактор гелия» / «Helium Extractor», 3×3, спрайты старого мода `starium-refiner` + `-top`, `DrawWarmupRegion`): вода 30/с + 2.5 эн. (60 тиков) → газообразный гелий 1/с. Второй источник — термоядерный реактор (1/с).
- Локализация EN/RU обновлена (экстрактор, сжижитель, описания жидкого и газообразного гелия); `docs/resources.md` обновлён.
- Сборка: `BUILD OK`, jar 3 024 611 байт; headless-тест: `1 mods loaded`, ошибок нет.

## Правки 21: баланс стоимостей построек

- Прочитан `D:\homework\баланс.txt`, учтены поправки пользователя: `Advancer Reconstructor`, `Fear`, `Uprise`, `Breakthrough`, `Phantom` — эндгейм без ограничений по ресурсам; `oil-crystallizer` и `blast-centrifuge` — улучшенные ванильные, идут позже (этап 3); `cryofluid-stirrer` — один блок на этапе 3; золото добавлено в ванильный `separator` (доступен после титана).
- Итоговая таблица цен — в `docs/balance.md`. Кратко по решениям:
  - `DushnoOverrides`: в результаты ванильного `separator` добавлено золото (вес 1, сумма 13 → ~7,7%); у ванильного `surge-smelter` торий в требованиях заменён на титан (70), чтобы импульсный сплав был доступен с этапа 3–4; `disassembler`/`phase-weaver` переопределены как раньше.
  - Цены обновлены у всех наших Java-блоков (производство, композиты, реакторы, стены, мосты, апгрейды) и у 27 JSON-блоков (турели, реконструкторы, ядра, плазменная турбина, ядерный реактор, payload-блоки, dismantler, phase-loom, slag-extractor, overclocked-drill, часть старой логистики).
  - Торий не используется в ценах блоков этапов 1–6 (кроме старых логистических блоков, оставленных до этапа конвейерных композитов). Фазовая ткань в ценах — только этап 6–7. Золото — с этапа 3 (ванильный `separator`). Улучшенные заводы (`oil-crystallizer`, `blast-centrifuge`) — этап 3. `Plasma Reactor`/`Plasma Turbine` — этап 6 (нужен уран-235). `Thermopress` — один блок на этапе 5. `Nuclear Reactor`/`Radioactive Reactor` — один блок `radioactive-reactor` на этапе 6 (U-238 80 в цене). Стены из радолита — RS 4 / RS 16 (этап 4).
  - Старая логистика: поправлены явно сломанные цены (`glass-conveyor`, `surge-alloy-conveyor`, `armored-surge-alloy-conveyor`, `thorium-conveyor`, `unarmored-conveyor`, `armored-copper-conveyor`, часть `DushnoLogistics`); остальная старая логистика (22/33/44, пачки, ториевые роутеры/жидкостные блоки) оставлена до этапа композитов для конвейеров.
- Сборка: `BUILD OK`, jar 3 027 968 байт; headless-тест: `1 mods loaded`, ошибок нет. Изменения закоммичены и отправлены в GitHub.

## Правки 22: переоценка турелей/реконструкторов и алюминиевый сплав в ценах

- **Турели по прогрессии** (ориентир — ванильные Знамение 2700, Спектр 1875, Испепелитель 2500 предметов):
  - Знамение → Авгур (`augur`, 5×5): Cu 1000, Pb 600, Mg 400, Ti 600, Si 600, Pl 300, Su 300, W 150 (~3950);
  - Спектр → Фантом (`phantom`, 5×5) → Ужас (`dread`, 8×8): Фантом ~3730 (Cu 1200, Gr 350, Ti 700, Si 500, Pl 350, Su 300, Ph 80, U-238 150, W 100), Ужас ~7700 (Cu 2200, Pb 1500, Ti 1200, Si 900, Pl 600, Su 500, Ph 200, U-238 300, W 300);
  - Испепелитель → Прорыв (`breakthrough`, 5×5) → Восстание (`uprise`, 8×8): Прорыв ~4130 (Cu 1200, Pb 400, Gr 300, Ti 700, Si 600, Pl 350, Su 350, Ph 80, W 150), Восстание ~7150 (Cu 2200, Pb 1200, Ti 1200, Si 900, Pl 600, Su 500, Ph 250, W 300);
  - Знамение → Авгур → Страх (`fear`, 8×8): Страх ~7450 (Cu 2200, Pb 1500, Ti 1200, Si 900, Pl 600, Su 500, Ph 250, W 300).
- **Реконструкторы по прогрессии** (ванильный Тетративный — 10000 предметов): «Интегральный» (`advancer-reconstructor`, 11×11) — Cu 3000, Pb 2500, Ti 2000, Si 2000, AlAlloy 600, Pl 1200, Su 1000, Ph 500, W 600 (~13400); «Комплексный» (`placeholder-reconstructor`, 14×14) — Cu 5000, Pb 4000, Ti 3500, Si 3000, AlAlloy 1200, Pl 2000, Su 1800, Ph 900, W 1000, SC 600, U-235 500 (~23500).
- **Алюминиевый сплав теперь используется:** `surge-smelter` — цена переопределена в `DushnoOverrides`: кремний 80, свинец 80, пластан 40 (вместо титана), алюминиевый сплав 50 (вместо тория); плюс 600 и 1200 алюминиевого сплава в реконструкторах.
- `docs/balance.md` обновлён (Авгур перенесён на этап 5, турели/реконструкторы переоценены).
- Сборка: `BUILD OK`, jar 3 028 176 байт; headless-тест: `1 mods loaded`, ошибок нет.

## Правки 23: уран в реконструкторах, переработка ториевой логистики, конвейеры из композитов

- **Ванильные реконструкторы T3–T5:** в `DushnoOverrides` торий в стоимости постройки заменён: `multiplicativeReconstructor` (T3) → `uranium-238 650`; `exponentialReconstructor` (T4) → `uranium-235 750`; `tetrativeReconstructor` (T5) → `uranium-235 1000`. В их `consumeItems` тория нет — ничего менять не пришлось.
- **Бронированный конвейер:** `armored-thorium-conveyor` → `armored-uranium-conveyor` («Бронированный урановый конвейер»), в рецепте торий 5 → уран-238 5 (спрайты переименованы, временные).
- **Ториевая логистика → вольфрамовая:**
  - `thorium-conveyor` → `tungsten-conveyor` (обычный конвейер, скорость 22; старый StackConveyor `tungsten-conveyor` переименован, см. ниже);
  - `thorium-router/junction/sorter/inverted-sorter/overflow-gate/underflow-gate/distributor/unloader` → `tungsten-*`; `thorium-bridge` (Java `CustomItemBridge`) → `tungsten-bridge`;
  - `liquid-10-thorium-conduit` → `liquid-10-tungsten-conduit`, `liquid-15-armored-thorium-conduit` → `liquid-15-armored-tungsten-conduit`, `liquid-5-thorium-pump` → `liquid-5-tungsten-pump`; в остальных жидкостных блоках и `quant-conveyor` торий в требованиях заменён на вольфрам;
  - все старые спрайты переименованы под новые id (временные текстуры), RU/EN локализация обновлена; старые ключи удалены.
- **Стеклянный и кинетический конвейеры → композитные:**
  - `glass-conveyor` (33) → `plate-conveyor` («Пластинчатый конвейер» / Plate Conveyor): Pb 2, RG 2, CP 2;
  - `surge-alloy-conveyor` (44) → `panel-conveyor` («Панельный конвейер» / Panel Conveyor): CPanel 2, CF 2, TSh 1;
  - `armored-surge-alloy-conveyor` → `armored-panel-conveyor`: CPanel 3, CF 2, TSh 2;
  - спрайты переименованы (временные текстуры).
- **Стаковые конвейеры (3 StackConveyor):**
  - `uranium-conveyor` → `plate-stack-conveyor`: пачка 20, скорость 5/60, Si 2, CP 2, RG 1;
  - `surge-alloy-rail` → `panel-stack-conveyor`: пачка 30, скорость 6/60, Si 4, CPanel 2, CF 2, TSh 1;
  - `tungsten-conveyor` (старый StackConveyor) → `singularity-stack-conveyor`: пачка 50, скорость 6/60, заглушка Si 6, SC 3, W 2, RS 1. Отдельный эндгейм-материал не добавлялся (рабочее название для будущего — «Сингулярит» / Singularite); спрайты переименованы, старые `tungsten-conveyor*`-спрайты StackConveyor освободили имена для нового обычного вольфрамового конвейера.
- `docs/balance.md` обновлён (раздел логистики). Сборка: `BUILD OK`, jar 3 028 322 байт; headless-тест: `1 mods loaded`, ошибок нет.

## Правки 24: ванильный бронированный конвейер, переименование конвейеров, новые спрайты

- **Ванильный бронированный конвейер** (`Blocks.armoredConveyor`): в `DushnoOverrides` торий 1 в стоимости постройки заменён на `dushno-uranium-238 1`. Наш бывший `armored-uranium-conveyor` — это **бронированный вольфрамовый** конвейер: `armored-tungsten-conveyor` (Gr 2, Ti 3, W 5).
- **Переименования по просьбе пользователя:**
  - `plate-conveyor` → `composite-conveyor` («Композитный конвейер» / Composite Conveyor);
  - `panel-conveyor` → `conductive-rail` («Проводящая рельса» / Conductive Rail);
  - `armored-panel-conveyor` → `armored-conductive-rail` («Бронированная проводящая рельса» / Armored Conductive Rail);
  - `plate-stack-conveyor` → `composite-stack-conveyor` («Композитный пачковый конвейер» / Composite Stack Conveyor);
  - `panel-stack-conveyor` → `conductive-rail-stack` («Проводящая пачковая рельса» / Conductive Rail Stack);
  - `singularity-stack-conveyor` оставлен как есть.
  - JSON-файлы, спрайты (переименованы) и ключи RU/EN обновлены.
- **Применены новые спрайты из `D:\Downloads\спрайты`:**
  - `panel_arm_conv.zip` (00 → иконка, 01..20 → `-0-0..-4-3`) → `armored-conductive-rail`;
  - `tungst_dist.zip`: 00 → иконка + 01..20 → `-0-0..-4-3` для `armored-tungsten-conveyor`; 21..24 → `tungsten-bridge` (база, `-arrow`, `-bridge`, `-end`); 25..52 (7×4 кадров) → `tungsten-conveyor-0-0..-6-3`;
  - `rail.zip`: rail0→`-2`, rail1→база `.png`, rail2→`-0`, rail3→`-1`, rail4→`-stack`, rail5→`-edge` для `conductive-rail-stack` (StackConveyor).
  - Спрайты роутеров/сортировщиков/стыков/ворот/разгрузчика/дистрибьютора и `composite-conveyor`/`conductive-rail` (обычных) остаются старыми переименованными — пользователь доделает позже.
- Сборка: `BUILD OK`, jar 3 048 007 байт; headless-тест: `1 mods loaded`, ошибок нет.

## Правки 25: уточнённая раскладка `rail.zip` и `tungst_dist.zip`

- `rail.zip` — это полный набор StackConveyor (6 файлов: `.png`, `-0`, `-1`, `-2`, `-edge`, `-stack`). Семантически разложено: rail1→`.png`, rail2→`-0`, rail3→`-1`, rail0→`-2`, rail5→`-edge`, rail4→`-stack` (в `conductive-rail-stack`).
- `tungst_dist.zip` (53 файла) — это не только конвейеры, а весь набор вольфрамовой логистики:
  - 00..20 → `armored-tungsten-conveyor` (00 — иконка, 01..20 — кадры `-0-0..-4-3`);
  - 21..24 → `tungsten-bridge` (база, `-arrow`, `-bridge`, `-end`);
  - 25 → иконка `tungsten-conveyor`, кадры обычного вольфрамового конвейера (20 шт., перемешаны в архиве): `-0-0..-1-3` = 26..33, `-2-0`=34, `-2-1`=35, `-2-2`=50, `-2-3`=51, `-3-0`=49, `-3-1`=47, `-3-2`=36, `-3-3`=48, `-4-0..-4-3`=37..40 (сверено с первым набором кадров по совпадению форм; лишние кадры `-5-*`/`-6-*` удалены);
  - 41 → `tungsten-junction`, 42 → `tungsten-router`, 43 → `tungsten-overflow-gate`, 44 → `tungsten-sorter`, 45 → `tungsten-unloader`, 46 → `tungsten-underflow-gate`, 52 → `tungsten-inverted-sorter`;
  - `tungsten-distributor` (2×2, 64×64) в архиве не было — остался прежний переименованный спрайт.
- Сборка: `BUILD OK`, jar 3 043 651 байт; headless-тест: `1 mods loaded`, ошибок нет.

## Открытые вопросы

Подробная инвентаризация источников — в `docs/sources.md` (§6 — ответы и что осталось).

- Юнит-ядро `omicron` — пока без ядра/способа получения; T8-реконструктор пока не определён (нужен спрайт больше 14×14 / 448 px, среди ref_mods готового нет).
- **Исправление текстур юнитов:** ContentParser сам добавляет `<mod.name>-` к `Weapon.name`, поэтому в JSON юнитов имена оружий должны быть БЕЗ префикса `dushno-` (раньше был двойной префикс → регионы не находились, у RegionPart рисовалась заглушка «oh no»). Префикс убран во всех JSON юнитов; у `omega.json` оружию `fast-power-weapon` выставлено `top: true`. Догружены спрайты: Sapphirium `small-mount-weapon`, `missile-weapon-mount` (лямбда), VE `heal-weapon-mount` (нано-ремонтник), Exo `energy-launcher` → `energy-gun` (мариана). У `balaenoptera-cannon` часть `-barrel` получила `drawRegion: false` (спрайта нет). У `omicron` убрано `drawBody: false` (корпус снова виден). Без спрайтов остались только базовые регионы оружий, которых нет и в модах-источниках (`impalor`, `e-point`, `nadir-nuke`, `toxicity-energy-nuke`, `repairer`, `omega-weapon` — последний рисуется частью `-weapon`); они не рисуются (заглушек нет).
- Турели `dread` и `phantom`, патрон `uranium-235`: снаряды и эффекты выстрела/попадания/исчезновения перекрашены в светло-голубой (`frontColor D6F4FFFF`, `backColor/trailColor 8FD4FFFF`, цвета эффектов `A8E4FF`/`6FB8E6`).
- Точная раскладка T6–T8 по веткам, характеристики и коэффициенты юнитов/титанов — по итогам тестов в клиенте; `shots`/`shotDelay` у оружия юнитов при необходимости сконвертировать в `shoot`-паттерны.
- Названия, спрайты-заменители и рецепты этапа 1 — рабочие варианты, правятся по ходу.
- Карты и кампания (какие сектора под уран, что с картами без пресетов и скрытыми) — после добавления контента.
