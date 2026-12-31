# Баланс стоимостей построек (рабочая версия)

Основано на `баланс.txt` из `D:\homework`, с исправлениями под фактическое содержимое мода и семь этапов прогрессии. Все цены — стоимость постройки одного блока (не путать с рецептами переработки — они в `docs/resources.md`).

## Принятые решения

- **Торий — эндгейм-ресурс.** В ценах блоков этапов 1–6 торий не используется (кроме старых логистических блоков, см. ниже). Ванильные `disassembler` (торий→уран-238 в цене), `phase-weaver` (торий→уран-238 в цене и уран-235 в рецепте) уже переопределены; у `surge-smelter` цена переопределена без тория: кремний 80, свинец 80, пластан 40, алюминиевый сплав 50 (импульсный сплав доступен с этапа 4).
- **Золото доступно с этапа 3 (титан):** в ванильный `separator` (переработка шлака: медь 5, свинец 3, графит 2, титан 2) добавлено золото с весом 1 — шанс 1/13 ≈ 7.7%. Наш «Шлаковый сепаратор» (`dismantler`) даёт золото 5/93 и доступен с этапа 4.
- **Фазовая ткань** — этап 6 (уран): `phase-weaver` требует уран-235; `phase-loom` (улучшенная, 4 ткани за крафт) требует торий в рецепте и стоит на этапе 6–7. Все блоки, требующие фазовую ткань в цене, отнесены к этапу 6–7. Исключение — шансовый дроп фазовой ткани из `dismantler` (этап 4, 10/93).
- **Импульсный сплав** — доступен с этапа 4: цена `surge-smelter` переопределена как кремний 80, свинец 80, **пластан 40** (вместо титана) и **алюминиевый сплав 50**. Торий из цены убран.
- **Алюминиевый сплав** используется в цене `surge-smelter` (50), «Интегрального реконструктора» (600) и «Комплексного реконструктора» (1200).
- **Endgame-блоки** (по указанию пользователя): `Integral Reconstructor` (`advancer-reconstructor`), `Complex Reconstructor` (`placeholder-reconstructor`), `Fear`, `Uprise`, `Breakthrough`, `Phantom` — без ограничений по ресурсам, цены с фазовой тканью/вольфрамом/ураном.
- **Турели и реконструкторы** переоценены по прогрессии (ориентир — ванильные Знамение 2700, Спектр 1875, Испепелитель 2500, Тетративный реконструктор 10000 предметов): наши 5×5 турели (Авгур, Фантом, Прорыв) — ~3700–4200, 8×8 (Страх, Ужас, Восстание) — ~7200–7700, Интегральный реконструктор — ~13400, Комплексный — ~23500.
- **Улучшенные ванильные заводы** (`oil-crystallizer`, `blast-centrifuge`, `cryofluid-stirrer`, `plastanium-condenser` и др.) идут позже ванильных аналогов: `oil-crystallizer` и `blast-centrifuge` — этап 3 (титан), `cryofluid-stirrer` — один блок на этапе 3 (дубль из ИИ-таблицы убран).
- **Старая логистика (22/33/44 и пачки)** — будет переработана на композиты отдельным этапом; сейчас у существующих старых блоков поправлены только явно сломанные цены (стеклянный/импульсный конвейеры, `unarmored`, `thorium-conveyor`, `armored-copper`, `DushnoLogistics`), остальные старые цены (в основном с торием) оставлены до этапа конвейеров.

## Этап 1. База (без кремния и титана)

| Блок | Стоимость |
|---|---|
| Scrapper (`scrapper`) | Cu 40, Pb 30 |
| Quartz Separator (`quartz-separator`) | Cu 50, Pb 40 |
| Graphite Compressor (`graphite-compressor`) | Cu 60, Pb 50 |
| Metaglass Fabricator (`metaglass-fabricator`) | Cu 60, Pb 50, Gr 30 |
| Aluminium Smelter (`aluminium-smelter`) | Cu 60, Pb 50, Gr 30 |
| Pyratite Centrifuge (`pyratite-centrifuge`) | Cu 70, Pb 60, Gr 30 |
| Steam Turbine (`steam-turbine`) | Cu 80, Pb 60, Gr 40, Mg 30 |
| Adapt Bridge (`adapt-bridge`) | Cu 50, Pb 40 |
| Stack Bridge (`stack-bridge`) | Cu 60, Pb 50, Gr 30 |
| Lead Wall (`lead-wall`) | Pb 6 |
| Large Lead Wall (`large-lead-wall`) | Pb 24 |
| Core Fragment (`core-frag`) | Cu 100, Pb 80 |
| Micro Unloader (`micro-unloader`) | Cu 22, Pb 5, Gr 5 |

## Этап 2. Кремний

| Блок | Стоимость |
|---|---|
| Silicon Fabricator (`silicon-fabricator`) | Cu 80, Pb 60, Gr 40, Mg 30 |
| Aluminium Alloy Smelter (`aluminium-alloy-smelter`) | Cu 80, Pb 60, Al 40, Si 30 |
| Oxygen Liquefier (`oxygen-liquefier`) | Cu 80, Pb 60, Si 40, Mg 30 |
| Lithium Separator (`lithium-separator`) | Cu 100, Pb 80, Si 40, Mg 50 |
| Helium Extractor (`helium-extractor`) | Cu 100, Pb 80, Si 50, Mg 40 |
| Composite Press (`composite-press`) | Cu 100, Pb 80, Si 60, Mg 50 |
| Mass Launcher (`mass-launcher`) | Cu 100, Pb 80, Si 60, Mg 40 |
| Mini Accelerator (`mini-driver`) | Cu 80, Pb 60, Si 40, Al 30 |

## Этап 3. Титан

| Блок | Стоимость |
|---|---|
| Cryofluid Stirrer (`cryofluid-stirrer`) | Cu 100, Pb 80, Ti 60, Si 50 |
| Cryofluid Plant (`cryofluid-plant`) | Cu 120, Pb 100, Ti 80, Si 50 |
| Oil Crystallizer (`oil-crystallizer`) | Cu 100, Pb 80, Gr 50, Ti 40, Si 30 |
| Blast Centrifuge (`blast-centrifuge`) | Cu 100, Pb 80, Gr 40, Ti 30, Mg 20 |
| Plastanium Condenser (`plastanium-condenser`) | Cu 120, Pb 100, Ti 80, Si 50, Mg 40 |
| Deuterium Extractor (`deuterium-extractor`) | Cu 120, Pb 100, Ti 60, Si 50, Mg 40 |
| Large Payload Conveyor (`large-payload-conveyor`) | Cu 100, Pb 80, Ti 60, Gr 50 |
| Large Payload Router (`large-payload-router`) | Cu 100, Pb 80, Ti 60, Gr 60 |

## Этап 4. Нефть, пластан, углепластик, золото

| Блок | Стоимость |
|---|---|
| Slag Extractor (`slag-extractor`) | Cu 150, Pb 120, Gr 100, Si 80, Mg 60 |
| Carbon Loom (`carbon-loom`) | Cu 120, Pb 100, Ti 80, Pl 60, Gr 50 |
| Conductor Press (`conductor-press`) | Cu 120, Pb 100, Ti 80, Si 60, Pl 40 |
| Helium Liquefier (`helium-separator`) | Cu 120, Pb 100, Ti 80, Si 60, Pl 40 |
| Superconductor Fabricator (`superconductor-fabricator`) | Cu 150, Pb 120, Ti 100, Si 80, Pl 60, Gr 60 |
| Radiation Press (`radiation-press`) | Cu 150, Pb 120, Ti 100, Pl 80, Mg 60 |
| Slag Separator (`dismantler`) | Cu 150, Pb 120, Ti 150, Si 120, Pl 80, Gr 100 |
| Radolite Wall (`radolite-wall`) | RS 4 |
| Large Radolite Wall (`large-radolite-wall`) | RS 16 |
| Core Quadrant (`core-quadrant`) | Cu 300, Pb 250, Ti 200, Si 150, Pl 100 |

## Этап 5. Вольфрам и кинетический сплав

| Блок | Стоимость |
|---|---|
| Thermopress (`thermopress`) | Cu 180, Pb 150, Ti 120, Pl 100, CF 40, W 60 |
| Overclocked Drill (`overclocked-drill`) | Cu 150, Pb 120, Ti 120, Si 100, Pl 80, W 60, Su 40 |
| Tungsten Conveyor (`tungsten-conveyor`) | Gr 4, W 2 (старая цена, блок будет переработан) |
| Augur (`augur`) | Cu 1000, Pb 600, Mg 400, Ti 600, Si 600, Pl 300, Su 300, W 150 |

## Этап 6. Уран

| Блок | Стоимость |
|---|---|
| Uranium Enricher (`uranium-enricher`) | Cu 150, Pb 120, Ti 100, Si 80, Pl 60, W 40 |
| Plutonium Breeder (`plutonium-breeder`) | Cu 180, Pb 150, Ti 120, Si 100, W 60, U-238 100 |
| Nuclear Reactor (`radioactive-reactor`) | Cu 200, Pb 150, Ti 150, Si 100, Pl 100, U-238 80 |
| Plasma Reactor (`plasma-reactor`) | Cu 300, Pb 250, Ti 200, Pl 150, Su 150, Ph 100, W 80 |
| Plasma Turbine (`plasma-turbine`) | Cu 200, Pb 150, Ti 120, Si 100, Su 80, W 50 |
| Dread (`dread`) | Cu 2200, Pb 1500, Ti 1200, Si 900, Pl 600, Su 500, Ph 200, U-238 300, W 300 |

## Этап 7. Эндгейм (торий, дейтерий, тритий, суперпроводник)

| Блок | Стоимость |
|---|---|
| Phase Loom (`phase-loom`) | Cu 180, Pb 150, Ti 120, Si 150, Pl 100, U-238 80 (рецепт — с торием) |
| Tritium Breeder (`tritium-breeder`) | Cu 200, Pb 150, Ti 150, Pl 100, Li 80, U-235 40 |
| Fusion Reactor (`fusion-reactor`) | Cu 400, Pb 300, Ti 250, Pl 200, Ph 150, SC 100, U-235 80 |
| Integral Reconstructor (`advancer-reconstructor`) | Cu 3000, Pb 2500, Ti 2000, Si 2000, AlAlloy 600, Pl 1200, Su 1000, Ph 500, W 600 |
| Complex Reconstructor (`placeholder-reconstructor`) | Cu 5000, Pb 4000, Ti 3500, Si 3000, AlAlloy 1200, Pl 2000, Su 1800, Ph 900, W 1000, SC 600, U-235 500 |
| Breakthrough (`breakthrough`) | Cu 1200, Pb 400, Gr 300, Ti 700, Si 600, Pl 350, Su 350, Ph 80, W 150 |
| Phantom (`phantom`) | Cu 1200, Gr 350, Ti 700, Si 500, Pl 350, Su 300, Ph 80, U-238 150, W 100 |
| Fear (`fear`) | Cu 2200, Pb 1500, Ti 1200, Si 900, Pl 600, Su 500, Ph 250, W 300 |
| Uprise (`uprise`) | Cu 2200, Pb 1200, Ti 1200, Si 900, Pl 600, Su 500, Ph 250, W 300 |
| Divinity Core (`divinity-core`) | Cu 1000, Pb 800, Ti 600, Pl 500, Ph 400, W 300, SC 200, Pu 100 |

## Логистика (после переработки ториевых блоков)

| Блок | Стоимость |
|---|---|
| Armored Copper Conveyor | Cu 4, Pb 4 |
| Unarmored Conveyor | Gr 2, Ti 2 |
| Armored Tungsten Conveyor (`armored-tungsten-conveyor`, бывш. armored-thorium) | Gr 2, Ti 3, W 5 |
| Tungsten Conveyor (`tungsten-conveyor`, 22, бывш. thorium-conveyor) | Gr 2, Ti 3, W 3 |
| Composite Conveyor (`composite-conveyor`, 33, бывш. glass-conveyor / plate-conveyor) | Pb 2, RG 2, CP 2 |
| Conductive Rail (`conductive-rail`, 44, бывш. surge-alloy-conveyor / panel-conveyor) | CPanel 2, CF 2, TSh 1 |
| Armored Conductive Rail (`armored-conductive-rail`, 44, бывш. armored-surge-alloy) | CPanel 3, CF 2, TSh 2 |
| Composite Stack Conveyor (`composite-stack-conveyor`, пачка 20, скорость 5/60) | Si 2, CP 2, RG 1 |
| Conductive Rail Stack (`conductive-rail-stack`, пачка 30, скорость 6/60) | Si 4, CPanel 2, CF 2, TSh 1 |
| Singularity Stack Conveyor (`singularity-stack-conveyor`, пачка 50, скорость 6/60; заглушка до эндгейм-материала) | Si 6, SC 3, W 2, RS 1 |
| Tungsten Router / Junction | Cu 3 / W 3; Cu 2 / W 2 |
| Tungsten Sorter / Inverted Sorter | Cu 2, Pb 2, W 2 |
| Tungsten Overflow Gate / Underflow Gate | Cu 4, Pb 2, W 3 |
| Tungsten Distributor | Cu 4, Pb 4, W 4 |
| Tungsten Unloader | Si 50, W 75 |
| Tungsten Bridge (`tungsten-bridge`) | Si 8, Pb 8, W 4 |
| Tungsten Conduit (`liquid-10-tungsten-conduit`) | Gr 1, Mg 2, W 2 |
| Armored Tungsten Conduit (`liquid-15-armored-tungsten-conduit`) | Gr 2, Mg 4, W 2 |
| Tungsten Pump (`liquid-5-tungsten-pump`) | Cu 15, Mg 10, W 10 |
| Uranium Bridge (`uranium-bridge`) | Si 12, Pl 6, U-238 8 |
| Uranium Bridge Conduit (`uranium-bridge-conduit`) | Mg 8, Gr 6, U-238 4 |

- В `quant-conveyor` и остальных жидкостных блоках (`liquid-6-reinforced-rotary-pump`, `liquid-7-reinforced-impulse-pump`, `liquid-armored-*`) торий в требованиях заменён на вольфрам (количества прежние).
- **Стаковые конвейеры:** бывшие `uranium-conveyor`, `surge-alloy-rail`, `tungsten-conveyor` (StackConveyor) переделаны в `composite-stack-conveyor` (проводящая пластина, пачка 20), `conductive-rail-stack` (проводящая панель, пачка 30) и `singularity-stack-conveyor` (пачка 50, заглушка на существующих эндгейм-материалах — SC/W/RS). Для третьего предлагается будущий эндгейм-композит «Сингулярит» / «Singularite» (пока не добавлен; заменить им часть рецепта, когда материал будет придуман).
- **Ванильный бронированный конвейер** (`armored-conveyor`): торий в стоимости постройки заменён на уран-238 (`DushnoOverrides`).
- Текстуры: новые спрайты пользователя применены для `armored-conductive-rail` (`panel_arm_conv00..20`), `armored-tungsten-conveyor` (`tungsten_dist00..20`), `tungsten-bridge` (`tungsten_dist21..24`), `tungsten-conveyor` (иконка 25 + 20 кадров из `tungsten_dist`), `tungsten-junction/router/overflow-gate/sorter/unloader/underflow-gate/inverted-sorter` (`tungsten_dist41..46,52`) и `conductive-rail-stack` (`rail0..5`). `tungsten-distributor` (2×2) и `composite-conveyor`/`conductive-rail`/`armored-conductive-rail` (обычные) пока на старых переименованных спрайтах.

## Проверка зависимостей

- Все цены этапов 1–2 не содержат Si/Ti/Pl/Ph/Th/U (кроме этапа 2, где кремний уже доступен).
- Этап 3 использует Ti (доступен после `silicon-fabricator` + переработки титановой руды); `plastanium-condenser` требует нефть — она есть через `spore-press` (Si+Pb) с этапа 2.
- Золото для этапа 4 (`conductor-press`, `composite-press` рецепт пластины, `thermopress` рецепт панели) доступно с этапа 3 из ванильного `separator`.
- Импульсный сплав доступен с этапа 4: цена `surge-smelter` — Si 80, Pb 80, Pl 40, AlAlloy 50 (без тория и титана); используется в `augur` (этап 5), старых рельсовых мостах/конвейерах и эндгейм-турелях.
- Алюминиевый сплав используется в `surge-smelter` (50) и обоих реконструкторах (600 / 1200).
- Фазовая ткань в ценах появляется только на этапе 6–7 (и как шансовый дроп из `dismantler`).
