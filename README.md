# Панель команд (Fabric 1.20.1)

Клиентский мод: графическая панель для команд gamemode, gamerule, kill, give, enchant, weather, time, effect.
Команды отправляются на сервер как обычные команды игрока, поэтому серверу мод не нужен,
а права оператора (уровень 2+) проверяются как обычно. Защита сервера не обходится.

## Горячие клавиши
- R + правый Ctrl + ← — открыть меню
- R + правый Shift + правый Ctrl — переключить современную / дореформенную орфографию
Левые Ctrl и Shift сочетания не активируют.

Зачарования: любые зачарования на любой предмет, уровень до 255 (предмет в руке заменяется командой /item replace с теми же данными).

## Сборка
Нужны JDK 17 и интернет (Gradle скачает Minecraft и Fabric).

    gradle wrapper --gradle-version 8.7     # один раз, если нет gradlew
    ./gradlew build                          # Windows: gradlew.bat build

Готовый JAR: build/libs/cmdpanel-1.0.0.jar (не берите *-sources.jar).
Для запуска из среды разработки: ./gradlew runClient

## Установка
1. Установите Fabric Loader 0.15.11+ для Minecraft 1.20.1.
2. Положите в папку mods: Fabric API 0.92.2+1.20.1 (или новее для 1.20.1) и cmdpanel-1.0.0.jar.
3. В игре нужны права оператора (в одиночной игре — включённые читы).

## Структура
- src/main/java/ru/cmdpanel — запуск, горячие клавиши, язык, очередь команд, поиск предметов
- src/main/java/ru/cmdpanel/gui — экраны
- src/main/resources/assets/cmdpanel/panel/ru.json — современная локализация
- src/main/resources/assets/cmdpanel/panel/ru_dorev.json — дореформенная локализация
