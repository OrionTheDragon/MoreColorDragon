# More Color Dragon

**More Color Dragon** is a NeoForge addon for **Ice and Fire CE** that extends dragon rendering with persistent, per-dragon color data, dynamic texture blending, custom eyes, paint tools, and simple genetic inheritance.

With cross-element color mixing enabled, one dragon can have up to **2,460,375 color variations** across body overlays and independent eye colors.

## English

### What The Addon Changes

More Color Dragon does not replace Ice and Fire CE dragons. It attaches extra color state to existing fire, ice, and lightning dragons, then uses mixins and client-side texture generation to render custom variants on top of the original dragon models.

The system colors five visual channels:

- abdomen
- back
- sides / base
- left eye
- right eye

Body colors are stored separately from eye colors, so heterochromia is supported naturally.

### How Coloring Works

When a supported dragon enters the world on the server, `DragonColorManager` checks whether it already has saved color data. If not, it generates a color set based on the dragon element:

- fire dragons use fire color palettes
- ice dragons use ice color palettes
- lightning dragons use lightning color palettes

If `disableElementCheck` is enabled in the config, the generator can pick colors and eyes from every element palette. This is what allows the full **2,460,375** per-dragon variation count.

Color data is stored in `DragonColorState`, a world `PersistentState` saved under `morecolordragon_colors`. The saved data is keyed by dragon UUID and includes active colors plus body-color alleles used by breeding.

### Rendering Pipeline

Rendering is handled client-side:

1. The server syncs color data with `DragonColorSyncPayload`.
2. The client stores that data in `ClientColorCache`.
3. `DragonTextureProviderMixin` intercepts the base Ice and Fire CE dragon texture.
4. `DragonColorTextureBlender` loads the original texture and blends selected overlay PNGs onto it.
5. The generated result is registered as a dynamic texture and cached.
6. `DragonCustomEyesFeatureRenderer` renders custom left and right eye layers.

The body texture is blended from three independent overlay folders:

- `option_abdomen`
- `option_back`
- `option_sides_and_base`

For cross-element colors, the addon resolves overlay paths by the element that owns the chosen color, not only by the dragon's own element. If needed, `TextureMorpher` adapts overlays to the current dragon type.

### Eye Rendering

Eyes are rendered as a separate feature layer instead of being baked into the body texture. This lets each eye use a different color.

`EyeTextureNormalizer` also normalizes transparent pixels in eye textures before registering them. This prevents additive eye rendering from causing unwanted bright artifacts on the dragon model.

### Painting

The Paint Gun lets players manually recolor dragons.

The flow is server-authoritative:

- the client opens the paint GUI when the player uses a loaded Paint Gun on a dragon
- selected colors are sent with `PaintDragonPayload`
- the server validates distance, held item, ammo, and color IDs
- one ammo is consumed when paint is applied
- a glass bottle is returned when the gun becomes empty

The gun is reloaded with Paint for Dragons. Washing a dragon requires a water bucket and restores genetic colors.

### Genetics

Breeding support is implemented around Ice and Fire CE egg creation:

- `DragonAIMateGoalMixin` attaches parent UUIDs to newly created eggs
- color alleles are rolled and stored on the egg UUID
- `DragonEggNbtMixin` persists parent UUIDs on the egg
- `DragonEggEntityMixin` transfers stored egg genetics to the hatched baby

Body colors use simple dominance values per element palette. Eye colors are inherited separately and can produce heterochromia.

### DragonCare Compatibility

If DragonCare is installed, More Color Dragon detects its client dirt cache through reflection and blends DragonCare dirt overlays into the generated dragon texture. The dependency is soft from More Color Dragon's side, so the addon can still run without DragonCare.

### Requirements

- Minecraft 1.21.1
- NeoForge 21.1.x
- Ice and Fire CE
- Java 21

### Building

```powershell
cd MoreColorDragon
.\gradlew.bat build
```

The remapped jar is generated in:

```text
build/libs/
```

### Project Layout

```text
src/main/java/com/morecolordragon/
  client/       client caches, dynamic textures, GUI, eye renderer
  command/      debug and color commands
  event/        world join, tracking, command registration
  item/         Paint Gun, paint item, data components, creative tab
  mechanics/    persistent color state, palettes, genetics
  mixin/        Ice and Fire CE integration points
  network/      client/server payloads
  recipe/       custom paint flask recipe

src/main/resources/
  assets/       lang files, item models, dragon overlay textures
  data/         crafting recipes
  META-INF/     NeoForge mod metadata
```

## Русский

### Что Меняет Аддон

More Color Dragon не заменяет драконов из Ice and Fire CE. Вместо этого он добавляет существующим огненным, ледяным и грозовым драконам отдельное сохраненное состояние окраса, а затем через миксины и динамическую генерацию текстур отображает новые варианты поверх оригинальных моделей.

Система окрашивает пять визуальных каналов:

- брюшко
- спина
- бока / основа
- левый глаз
- правый глаз

Цвета тела и глаз хранятся отдельно, поэтому гетерохромия поддерживается естественно.

### Как Работает Окрас

Когда поддерживаемый дракон появляется в мире на сервере, `DragonColorManager` проверяет, есть ли у него уже сохраненные данные окраса. Если данных нет, создается новый набор цветов с учетом стихии дракона:

- огненные драконы используют огненную палитру
- ледяные драконы используют ледяную палитру
- грозовые драконы используют грозовую палитру

Если в конфиге включен `disableElementCheck`, генератор может брать цвета и глаза из всех палитр сразу. Именно этот режим дает до **2 460 375** вариаций окраса на одного дракона.

Данные хранятся в `DragonColorState`, world `PersistentState` под ключом `morecolordragon_colors`. Записи привязаны к UUID дракона и содержат активные цвета, а также аллели цветов тела для наследования.

### Рендеринг

Рендеринг выполняется на клиенте:

1. Сервер отправляет данные окраса через `DragonColorSyncPayload`.
2. Клиент сохраняет их в `ClientColorCache`.
3. `DragonTextureProviderMixin` перехватывает базовую текстуру дракона Ice and Fire CE.
4. `DragonColorTextureBlender` загружает оригинальную текстуру и смешивает с ней выбранные PNG-оверлеи.
5. Полученная текстура регистрируется как динамическая и кешируется.
6. `DragonCustomEyesFeatureRenderer` отдельно рендерит левый и правый глаз.

Тело собирается из трех независимых папок оверлеев:

- `option_abdomen`
- `option_back`
- `option_sides_and_base`

При смешении стихий путь к оверлею определяется стихией выбранного цвета, а не только стихией самого дракона. При необходимости `TextureMorpher` адаптирует оверлей под текущий тип дракона.

### Рендер Глаз

Глаза рендерятся отдельным feature layer, а не запекаются в текстуру тела. Благодаря этому левый и правый глаз могут иметь разные цвета.

`EyeTextureNormalizer` нормализует прозрачные пиксели текстур глаз перед регистрацией. Это предотвращает яркие артефакты при аддитивном рендере глаз.

### Покраска

Paint Gun позволяет игроку вручную перекрашивать драконов.

Логика остается серверной:

- клиент открывает GUI покраски при использовании заряженного Paint Gun на драконе
- выбранные цвета отправляются через `PaintDragonPayload`
- сервер проверяет дистанцию, предмет в руке, заряд и ID цветов
- при покраске расходуется один заряд
- когда заряд заканчивается, игрок получает стеклянную бутылку

Пистолет заряжается предметом Paint for Dragons. Смывание цвета требует ведро воды и возвращает генетический окрас.

### Генетика

Поддержка разведения встроена вокруг создания яйца Ice and Fire CE:

- `DragonAIMateGoalMixin` записывает UUID родителей в созданное яйцо
- аллели цветов рассчитываются и сохраняются на UUID яйца
- `DragonEggNbtMixin` сохраняет UUID родителей в NBT яйца
- `DragonEggEntityMixin` переносит генетику яйца на вылупившегося дракончика

Цвета тела используют простые значения доминантности внутри палитр. Цвета глаз наследуются отдельно и могут давать гетерохромию.

### Совместимость С DragonCare

Если установлен DragonCare, More Color Dragon через reflection определяет клиентский кеш грязи и смешивает оверлеи грязи DragonCare с динамической текстурой дракона. Со стороны More Color Dragon это мягкая интеграция, поэтому аддон может работать и без DragonCare.

### Требования

- Minecraft 1.21.1
- NeoForge 21.1.x
- Ice and Fire CE
- Java 21

### Сборка

```powershell
cd MoreColorDragon
.\gradlew.bat build
```

Готовый remapped jar создается в:

```text
build/libs/
```

### Планировка проекта

```text
src/main/java/com/morecolordragon/
  client/       client caches, dynamic textures, GUI, eye renderer
  command/      debug and color commands
  event/        world join, tracking, command registration
  item/         Paint Gun, paint item, data components, creative tab
  mechanics/    persistent color state, palettes, genetics
  mixin/        Ice and Fire CE integration points
  network/      client/server payloads
  recipe/       custom paint flask recipe

src/main/resources/
  assets/       lang files, item models, dragon overlay textures
  data/         crafting recipes
  META-INF/     NeoForge mod metadata
```
