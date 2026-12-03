План разработки и задачи 

1. Настройка логирования и зависимостей
   1.1: Подключить `ch.qos.logback:logback-classic` в `pom.xml`.
   1.2: Настроить конфигурацию `src/main/resources/logback.xml` для вывода логов в консоль и файл `logs/artrefbot.log`.
   1.3: Заменить все `System.out.println` и `e.printStackTrace()` на вызовы `SLF4J` логгера.

2. Проектирование ООП-иерархии
   2.1: Создать модель `PhotoData` для инкапсуляции URL и файловых потоков (`InputStream`).
   2.2: Выделить интерфейс `PhotoSource` (полиморфизм источников данных).
   2.3: Создать абстрактный класс `BaseSource` с общей логикой валидации и логирования.
   2.4: Унаследовать `AiGenerator` от `BaseSource` и исправить формирование URL.

3. Безопасное локальное хранилище
   3.1: Заменить `YandexDiskPhoto` на класс `LocalStorage extends BaseSource`.
   3.2: Реализовать проверку путей (`Path.normalize()` и `startsWith()`) для защиты от *Path Traversal* и фильтрацию расширений файлов.
   3.3: Реализовать передачу изображений в `ArtRefBot` через `InputStream` без раскрытия локальной файловой системы.

4. Многопользовательский режим и тестирование
   4.1: Реализовать потокобезопасные классы `Room` и `Rooms` на базе `ConcurrentHashMap`.
   4.2: Добавить команды `/room create`, `/room join`, `/room next`, `/room leave` и рассылку `BROADCAST`.
   4.3: Обновить модульные тесты JUnit 5 для `LocalStorage`, `AiGenerator` и `Rooms`.
