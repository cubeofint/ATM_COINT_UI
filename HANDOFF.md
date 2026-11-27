# COINT — порт на ATM10 (NeoForge 1.21.1)

Точка входа для агента/разработчика. Оригинал: `D:\DESIGN\COINT\COINT_UI` (Forge 1.20.1, GTO).

## Что это

Тот же мод `coint_ui` (UI/HUD, баттл-пасс, задания, достижения, кошелёк, экономика,
торговый терминал, косметика, NPC/контракты), портированный на:

- Minecraft **1.21.1**
- NeoForge **21.1.251** (All the Mods 10 — 8.2)
- Java **21**

## Сборка и деплой

```powershell
cd D:\DESIGN\COINT\ATM10
cmd /c "gradlew.bat build --console=plain"      # -> build/libs/coint_ui-3.0.0.jar
cmd /c "gradlew.bat exportToAtm10"              # кидает jar в All-the-Mods-10-8.2 и ModernUI
```

Инстанс: `C:\Users\alexs\AppData\Roaming\PrismLauncher\instances\All-the-Mods-10-8.2\minecraft\mods`.

## Зависимости

| Мод | Версия | Роль |
|---|---|---|
| ModernUI | 3.13.0.1-NeoForge-1.21.1 | весь UI (обязателен, кладётся в инстанс) |
| GeckoLib | 4.9.3 | косметика |
| AE2 | 19.2.17 | ME-сеть торгомата |
| JEI | 19.57.0.446 | рецепты/поиск (заменил EMI) |

Jar'ы для компиляции лежат в `libs/` (в git не идут).

## Ключевые решения

- `com.coint.registry.DeferredRegister` / `RegistryObject` — тонкий слой над NeoForge
  `DeferredRegister`/`DeferredHolder`, чтобы не переписывать ~130 объявлений регистрации.
- Сеть: `com.coint.ui.network.CointNet` + `CointPayload` (`CustomPacketPayload`),
  хендлеры принимают `PacketContext` (порт `NetworkEvent.Context`).
- ModernUI остаётся движком UI; в ATM10 его нет, поэтому он обязательная зависимость.
- EMI-интеграция калькулятора цен переводится на JEI; GT-специфичные расчёты/контент
  контрактов заменяются на моды ATM10 (Mekanism, Thermal, AE2, Botania, Ars Nouveau).

## Грабли 1.21

- `ItemStack` NBT -> data components: используем `com.coint.common.ItemStacks` (codec + RegistryOps).
- `SynchedEntityData` теперь через `Builder` (`defineSynchedData(Builder)`).
- `CommandSourceStack#sendSuccess` принимает `Supplier<Component>`.
- `ResourceLocation` конструкторы -> `parse` / `fromNamespaceAndPath`.
- `mods.toml` -> `META-INF/neoforge.mods.toml`.
- Gradle: NeoGradle 7.0.170, требует Gradle >= 8.10 (wrapper 8.10.2), toolchain 21.
- Рендер-API 1.21.1 ещё старый (без `EntityRenderState`), рендереры почти не меняются.
