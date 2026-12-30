# Dushno.dll

Мод для **Mindustry v160.8** (только Серпуло, `minGameVersion: 160`): новое дерево ресурсов и композитов, переработанные реакторы (ядерный, термоядерный, плазменный), радиация и защита от неё, турели, юниты T6–T8, ядра и логистика.

## Моды, из которых взято что-либо

Мод использует контент, код, спрайты и идеи из следующих модов-доноров:

| Мод | Автор / репозиторий | Что взято |
|---|---|---|
| **CoMbInAtIoN (CM)** (старый мод, v2.1.15-test) | DLlord (локальный `D:\mindustry mod`) | Основной донор производственных и логистических блоков: `StackBridge`, `CustomItemBridge`, спрайты заводов/логистики/жидкостей, турели `dread`, `fear`, `phantom`, `augur`, `breakthrough`, `uprise`, идеи рецептов и построек (`helium-extractor` использует спрайт `starium-refiner`, `composite-press` — `hydraulic-press` и т.д. — см. таблицы в `docs/`). |
| **Vanilla Expansion (VE)** (v2.1.3.4 → 2.1.3.6) | 火星人076 & 128_OTEML / Martian238 — https://github.com/Martian238/Vanilla-Expansion-Mod | Ресурсы `quartz`, `gold`, `aluminium`, `reinforced-glass` (спрайт-заглушка `sugar`, позже заменён), руда кварца (`ore-quartz` из `ore-wall-quartz`), спрайты `quartz-separator`, `mass-launcher`, юниты `ray`, `corona`, `omega`, `omicron`, Java-классы (`HyperbolaLightPart`, `ConditionalImmuneAbility`, `WarpAbility`, `WarpParticleEffect`, `DarkSlashBulletType`), статусы и звуки VE. |
| **Exogenesis** | AureusStratus — https://github.com/aureusstratus/exogenesis | Юниты T6–T8 (`anvil`, `twilight`, `mariana`, `scylla`, `atlas`, `impaler`, `leviathan`, `ray`, `corona`, `magnapinna`, `toxicity`, `hex`, `stella`, `orca`, `fornax`, `nadir`, `xenoct`, `colossus`, `virgo`, `balaenoptera`), их спрайты, оружие и эффекты; спрайты части заводов (`b-silicon-kiln` → `helium-separator`, `b-stellar-furnace` → `superconductor-fabricator`, `coolant-mixer` → `lithium-separator`). |
| **MindusTrinity** | Arth0x / Wolflab Studio — https://github.com/Arth0x/MindusTrinity | T6-юниты `leviathan`, `impaler`, `atlas`, `scylla` и нано-дроны (`nano-builder`, `nano-repairer`, `nano-healer`, `nano-driller`), `mini-driver`, спрайты (`steel`, `silicide` и др.), звук `impalor.ogg`. |
| **TIRPIS Uranium** («Uranium») | THT 2 / TIRPIS — https://github.com/TIRPIS/Uranium | Урановая ветка: `uranium-238`/`uranium-235` (спрайты `depleted-uranium`/`uranium`), жидкости `plasma` и `radioactive-water`, `plasma-reactor` и `plasma-turbine` (спрайты и база), `radioactive-reactor`, `large-payload-conveyor`, `large-payload-router`, спрайты `uranium-enricher` (`enrichmenter`) и `plutonium-breeder` (`uranium-reducer`). |
| **New Horizon** (v2.3.0) | Yuria & Lao — https://github.com/Yuria-Shikibe/NewHorizonMod | Класс `AdaptItemBridge` (порт в `dushno.world.blocks.distribution.AdaptItemBridge`) и спрайты мостов `logistics-bridge*`; спрайты `hyper-reactor*` для `fusion-reactor`. |
| **Sapphirium** | Snake — https://github.com/3Snake3/Sapphirium | Юнит-ядро `lambda` и его спрайты; спрайт `charged-ingot` для `advanced-conductor`. |
| **Serpulo+** | ThePul… — https://github.com/traincrisis/SerpuloPlus | Использовался на ранних этапах: юнит-ядро `delta` (позже удалён), спрайт `quantofluid` для начальной версии гелия (позже заменён). |
| **Expanded Industries** | WMF Industries — https://github.com/WMF-Industries/ExpandedIndustries | Часть спрайтов/идей, унаследованных через CoMbInAtIoN (см. README старого мода). |
| **More Conveyors** | pseudocoffee — https://github.com/pseudocoffee/more-conveyors | Идеи и спрайты конвейеров/логистики, унаследованные через CoMbInAtIoN. |

### Отдельные заимствования из ванильной игры
- Перекрашенные ванильные спрайты (например, `oxygen.png` → жидкий гелий после переработки, стены из радолита на основе `lead-wall`), ванильные эффекты/звуки/жидкости (`water`, `slag`, `oil`, `cryofluid`), классы Mindustry/Arc.

> Если вы автор одного из модов и хотите изменить/убрать упоминание или контент — создайте issue в этом репозитории.

## Структура проекта

- `src/dushno/` — Java-код мода (контент, блоки, реакции, отрисовка, радиация, логистика).
- `assets/` — JSON-контент, спрайты, звуки, локализация (`bundles/bundle.properties`, `bundle_ru.properties`).
- `docs/design.md` — журнал решений и правок.
- `docs/resources.md` — все ресурсы и цепочки производства.
- `docs/sources.md` — инвентаризация источников и доноров.
- `mod.json` — манифест мода (`dushno.Dushno`, `minGameVersion: 160`).
- `build_dushno.ps1` / `test_dushno.ps1` (во временной папке сборки) — ручная сборка `javac --release 8` + `jar` и headless-проверка на `mindustry-server-160.8.jar`.

## Сборка

Требуется JDK (компиляция под `--release 8`) и зависимости `arc-core-v160.8.jar`, `core-v160.8.jar`:

```powershell
javac --release 8 -encoding UTF-8 -cp "arc-core-v160.8.jar;core-v160.8.jar" -d build/classes (Get-ChildItem src -Recurse -Filter *.java).FullName
```

Далее в `jar` упаковываются `mod.json`, `assets/` (включая `bundles`, `content`, `sprites`, `sprites-override`, `sounds`) и классы из `build/classes`. Готовый jar кладётся в `saves/mods/`.

## Лицензия / статус
Учебный/личный мод для Серпуло; контент доноров принадлежит их авторам.
