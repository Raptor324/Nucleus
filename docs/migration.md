# Мастер-план выделения Nucleus

Состояние локального переноса после перехода на Java 25. Отметка означает выполненную часть, а не готовность мода.
Исходная точка HBM-Modernized — 4cea7abac и локальная работа над Nucleus.
Подробности проверки авторства находятся в [blame.md](blame.md).

## 1. Граница репозиториев

- [x] Выделить независимую сборку, пространство имён dev.raptor.nucleus и namespace ресурсов nucleus.
- [x] Вынести NucleusMeshCompiler.kt в подключаемый Gradle-плагин. Проверить OBJ, MTL и NMESH на синтетической модели.
- [x] Перенести NMeshData, чтение v3/v4, запись v4 и загрузчик готовых мешей через AssetSource.
- [ ] Перенести runtime OBJ fallback, AbstractObjPartModelLoader, NMeshObjModelLoader, RemappedPartModel, NMeshPartBakedModel. Заменить зависящие от игры типы адаптерами.
- [ ] Перевести MachineSpec, Builder, Ber, PartRenderer, RenderApi, Hook, Registry, State, PartAnimator и QuadResolver в ObjectSpec и универсальные API. Вместо BaseHbmBlockEntity принимать объект хоста.
- [x] Определить интерфейсы настроек, логирования, границ, динамических данных, излучателей, clip planes и NucleusBackend. Реализовать DeferredRenderPassRegistry.
- [x] Перенести DirtyMask, InstanceSlotAllocator, InstanceWindows и HalfFloat.
- [ ] Вынести RetainedInstanceGraph, ChunkInstancePartition, MachineInstanceHandle, SparseUpdateQueue, NucleusDispatcherBypass, ManagedType, TrackedBlockEntity и JointSpecs.
- [ ] Вынести RenderVersion, FrameViewState, RenderBoundsCache, RenderDistanceHelper, RenderFrameLight, RenderStateGuard, LightSampleCache, RenderCacheManager, RenderDirtyTracker, HardwareTierManager, PartEnqueueRequest, PartGeometry и MeshRenderCache.
- [ ] Реализовать GL backend. Перенести MdiBatchCoordinator, MdiGeometryAtlas, MdiRenderDiag, MdiRenderFrameGate, BakeRecordDiffer, BakeVramPoolManager, PassPool и BakedMesh.
- [ ] Вынести InstancedStaticPartRenderer, VanillaInstancedBatchRenderer, SingleMeshVboRenderer, AbstractGpuMesh, AbstractPartBasedRenderer, ImmediateVertexWriter и NucleusEntityPartVbo. Исключить зависимость от оружейного рендера.
- [ ] Перенести GpuSpanUploader, ComputeScatterUploader, PersistentUploadStaging, InstancedGlCompat, GlVaoSafety и GlDebugProbe.
- [ ] Перенести NucleusGpuCuller, HiZDepthPyramid, CpuFrustumCuller, OcclusionCullingHelper, InstancedRenderFrame, InstancedRenderStats, GpuCullCoverage и GpuCullingCapability.
- [x] Отделить получение имени пака Iris/Oculus. Перенести bake, cull, block_lit и core/iris. Заменить iris_hbm* и doorDistances, удалить специальный режим GradParams.x == -2.0.
- [ ] Подключить NUCLEUS_CLIP_PLANES в рендерере. Пока плоскости общие на draw, объекты с разными плоскостями нужно группировать отдельно. Проверить двери и теневой проход.
- [ ] Перенести NucleusGpuBaker, IrisInstancedBatchRenderer, IrisCompanionMesh, IrisBakeBridge, IrisShadowBatchCollector, IrisShadowBeFunction121, остальные Iris* и ShaderCompatibilityDetector. DH рассматривать отдельно.
- [ ] Перенести проверенные миксины Sodium, Embeddium, Caffeine, Iris, BlockEntity, ClientChunkCache, LevelChunk, RenderTarget и Window. Проверить запуск без опциональных модов.
- [x] Вынести в dev ProfilerFrameState, ProfilerSummaryBuilder, анализатор профилей и тесты.
- [ ] Отвязать NucleusDebug, DebugCullOverlay, FrameCapture, RenderProfiler, GpuTimerRing, RenderConfigSnapshot и стресс-команды от контента. Проверять фактическое количество инстансов.
- [x] Зарезервировать 26.3 с явным отказом от создания неподдерживаемого бэкенда.
- [ ] Создать новый путь NMESH и GPU для 26.3 с нуля. Не брать NMeshGeometry, NMeshModelLoader26, NMeshPartRegistry и старые адаптеры NMesh*26.

## 2. Что остаётся в HBM-Modernized

- [ ] Сохранить implementations, raptorpath, двери, Soyuz, турели, РБМК, оружие, броню и загрузчики контентных моделей.
- [ ] Оставить nuke_cloud, nuke_add, screen_space_light, RawScreenSpaceLight, FleijaSphereMesh, nt_color_tex_lightmap, PackAdditiveQueue, thermal_lwir, thermal_entity, RawThermalVision, headlamp_light, RawHeadlampLight, weapon_lit и gun_additive.
- [ ] Оставить Brdm2NucleusRenderer, WIAJ, cannery, MixinSbwWreck и все модели, материалы, текстуры и готовые NMESH хоста.
- [ ] Создать мост конфигурации, ресурсов, отложенных жидкостей, границ и DoorPartClipper. Регистрация через API и плагин.

## 3. Происхождение и лицензирование

- [x] Добавить LGPL-3.0-only, сопровождающий текст GPLv3 и MIT-уведомления AMD FidelityFX SPD, Flywheel и CrankShaft. В лицензии локального CrankShaft указан movblock. Сохранены кредиты fewizz и Jdb100.
- [x] Проверить компилятор и найденные миксины по git blame -w. Подтверждение авторства Cursor Agent / Alex предоставлено владельцем.
- [ ] Независимо реализовать затронутые части SingleMeshVboRenderer (22 строки), NMeshPartBakedModel (23), NucleusDebugCullOverlay (1, проверить d023ec312), NucleusFrameCapture (ещё 2). Эти классы не входят в первый перенос.
- [ ] Перед публикацией повторить проверку по релизному тегу и сверить лицензии зависимостей. Blame показывает последнюю правку строки.

## 4. Последовательность релиза

- [ ] До 0.3.0 проверить права GitHub, CurseForge, Modrinth, защиту main и machines и происхождение ассетов trfvalle.
- [ ] Завершить machines для 1.20.1 и 1.21.1, выпустить HBM 0.3.0, вернуть vcsVersion, выполнить обычный merge в main без squash и поставить v0.3.0.
- [x] Единое дерево minecraft и JVM-модули на Java 25. Проверка готовых JAR на JVM 8, 17, 21 и 25 описана в [architecture.md](architecture.md).
- [x] Stonecutter и четыре цели. Проверка разрешения Architectury API для трёх GL-целей. В 26.3 не подключать неподтверждённый API.
- [ ] Подключить реальные загрузчики и платформенные события. Тестировать отдельно Forge 1.16.5, Forge 1.20.1 с Oculus и NeoForge 1.21.1 с Iris.
- [ ] Проверить права на push. Выбрать GitHub Packages, собственный Maven или Modrinth Maven. Выпустить Nucleus 0.1.0 для современных GL-целей и stub 26.3. Поддержку 1.16.5 подтвердить отдельно.
- [ ] В одном PR подключить HBM через modImplementation и Jar-in-Jar с версиями из gradle.properties. Для локальной работы разрешить includeBuild или mavenLocal. CI использует только опубликованные JAR. Удалять прежнюю реализацию после проверки паритета.
- [ ] После переключения архивировать machines, закрыть FFA, настроить CODEOWNERS и короткие ветки с PR. Согласовать границы ответственности и кредиты с Фуксом.
- [ ] Для 0.2.0 реализовать Vulkan, компиляцию GLSL в SPIR-V, validation layers и стресс-тесты. Обновить версию в адаптере HBM 26.3.


## Проверки перед подключением рендера

- [x] Сверить UBO с NucleusGpuBaker. В machines (d1deee2c7) и рабочем дереве codex/nucleus (4cea7abac) в слот режима пишется 0. В bake_expand.comp сохранено смещение reservedTransform. Поддерживается только позиция и упакованный кватернион.
- [ ] При переносе загрузчика записывать ноль при каждом заполнении UBO. Отводить аффинные матрицы в совместимый проход до отправки на GPU.
- [x] Проверить компиляцию NUCLEUS_CLIP_PLANES для основной программы и самостоятельной теневой программы Iris. На драйвере с GL_KHR_shader_subgroup проверить обе программы culling с размером 32 и 64.
- [ ] Для разных плоскостей разделять вызовы отрисовки или передавать плоскости по инстансам. До реализации клиппинга в compute-bake и внешних программах Iris/Oculus направлять такие объекты в совместимый проход. Проверить двери в основной сцене и тенях. Не полагаться на упоминания block_lit_instanced_packed в комментариях.
- [ ] Перед подключением Forge проверить порядок remap/reobf, downgrade и shading на реальной сборке. Проверить чтение class major 69 инструментом ремаппинга и загрузку миксинов из итогового JAR старым Mixin. В миксинах избегать record.
- [ ] При изменении триангуляции сравнить результаты NMeshData и NucleusMeshCompiler на вогнутых полигонах.
