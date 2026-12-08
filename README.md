# Лабораторна робота №2 — Gradle та Java Collections Framework

**Дисципліна:** Технології розробки на платформі Java (КПІ ім. Ігоря Сікорського)
**Студент:** ПІБ, група ХХ-ХХ  <!-- TODO: заповнити -->

## Опис проєкту

Варіант V=1: **Менеджер історії дій з обмеженням ємності**.

Клас `ActionHistoryManager` зберігає історію дій у двонаправленій черзі `java.util.ArrayDeque` (через інтерфейс `Deque`):

- нова дія додається на голову черги (`addFirst`), найновіша дія завжди на вершині;
- при перевищенні `maxCapacity` найстаріша дія видаляється з хвоста (`removeLast`);
- `undo()` / `peekRecentAction()` працюють за принципом LIFO (`pollFirst` / `peekFirst`) і повертають `null` для порожньої історії;
- `getHistory()` повертає копію (від найновішої до найстарішої), тому зміна списку не впливає на внутрішній стан.

Використовуються лише стандартні колекції `java.util.*`. Усі класи знаходяться в пакеті `ua.kpi.comsys.collections`.

```
gradle/libs.versions.toml                  — Version Catalog (версія JUnit 5)
build.gradle.kts                           — конфігурація збірки
src/main/java/ua/kpi/comsys/collections/   — реалізація
src/test/java/ua/kpi/comsys/collections/   — юніт-тести (JUnit 5)
```

## Розрахунок варіанта

```
V = N mod 3
N = ______   (номер залікової книжки)   <!-- TODO -->
V = ______ mod 3 = 1
```

## Вимоги

- JDK 21+
- Gradle окремо встановлювати не потрібно — використовується Gradle Wrapper.

## Збірка та запуск тестів

Linux / macOS:

```bash
./gradlew build
./gradlew test
```

Windows:

```bat
gradlew.bat build
gradlew.bat test
```

Звіт тестів: `build/reports/tests/test/index.html`, звіт покриття (JaCoCo): `build/reports/jacoco/test/html/index.html`.
