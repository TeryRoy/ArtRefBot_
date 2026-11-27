План***REMOVED***разработки***REMOVED***и***REMOVED***задачи***REMOVED***

1.***REMOVED***Настройка***REMOVED***логирования***REMOVED***и***REMOVED***зависимостей
***REMOVED******REMOVED******REMOVED***1.1:***REMOVED***Подключить***REMOVED***`ch.qos.logback:logback-classic`***REMOVED***в***REMOVED***`pom.xml`.
***REMOVED******REMOVED******REMOVED***1.2:***REMOVED***Настроить***REMOVED***конфигурацию***REMOVED***`src/main/resources/logback.xml`***REMOVED***для***REMOVED***вывода***REMOVED***логов***REMOVED***в***REMOVED***консоль***REMOVED***и***REMOVED***файл***REMOVED***`logs/artrefbot.log`.
***REMOVED******REMOVED******REMOVED***1.3:***REMOVED***Заменить***REMOVED***все***REMOVED***`System.out.println`***REMOVED***и***REMOVED***`e.printStackTrace()`***REMOVED***на***REMOVED***вызовы***REMOVED***`SLF4J`***REMOVED***логгера.

2.***REMOVED***Проектирование***REMOVED***ООП-иерархии
***REMOVED******REMOVED******REMOVED***2.1:***REMOVED***Создать***REMOVED***модель***REMOVED***`PhotoData`***REMOVED***для***REMOVED***инкапсуляции***REMOVED***URL***REMOVED***и***REMOVED***файловых***REMOVED***потоков***REMOVED***(`InputStream`).
***REMOVED******REMOVED******REMOVED***2.2:***REMOVED***Выделить***REMOVED***интерфейс***REMOVED***`PhotoSource`***REMOVED***(полиморфизм***REMOVED***источников***REMOVED***данных).
***REMOVED******REMOVED******REMOVED***2.3:***REMOVED***Создать***REMOVED***абстрактный***REMOVED***класс***REMOVED***`BaseSource`***REMOVED***с***REMOVED***общей***REMOVED***логикой***REMOVED***валидации***REMOVED***и***REMOVED***логирования.
***REMOVED******REMOVED******REMOVED***2.4:***REMOVED***Унаследовать***REMOVED***`AiGenerator`***REMOVED***от***REMOVED***`BaseSource`***REMOVED***и***REMOVED***исправить***REMOVED***формирование***REMOVED***URL.

3.***REMOVED***Безопасное***REMOVED***локальное***REMOVED***хранилище
***REMOVED******REMOVED******REMOVED***3.1:***REMOVED***Заменить***REMOVED***`YandexDiskPhoto`***REMOVED***на***REMOVED***класс***REMOVED***`LocalStorage***REMOVED***extends***REMOVED***BaseSource`.
***REMOVED******REMOVED******REMOVED***3.2:***REMOVED***Реализовать***REMOVED***проверку***REMOVED***путей***REMOVED***(`Path.normalize()`***REMOVED***и***REMOVED***`startsWith()`)***REMOVED***для***REMOVED***защиты***REMOVED***от***REMOVED****Path***REMOVED***Traversal****REMOVED***и***REMOVED***фильтрацию***REMOVED***расширений***REMOVED***файлов.
***REMOVED******REMOVED******REMOVED***3.3:***REMOVED***Реализовать***REMOVED***передачу***REMOVED***изображений***REMOVED***в***REMOVED***`ArtRefBot`***REMOVED***через***REMOVED***`InputStream`***REMOVED***без***REMOVED***раскрытия***REMOVED***локальной***REMOVED***файловой***REMOVED***системы.

4.***REMOVED***Многопользовательский***REMOVED***режим***REMOVED***и***REMOVED***тестирование
***REMOVED******REMOVED******REMOVED***4.1:***REMOVED***Реализовать***REMOVED***потокобезопасные***REMOVED***классы***REMOVED***`Room`***REMOVED***и***REMOVED***`Rooms`***REMOVED***на***REMOVED***базе***REMOVED***`ConcurrentHashMap`.
***REMOVED******REMOVED******REMOVED***4.2:***REMOVED***Добавить***REMOVED***команды***REMOVED***`/room***REMOVED***create`,***REMOVED***`/room***REMOVED***join`,***REMOVED***`/room***REMOVED***next`,***REMOVED***`/room***REMOVED***leave`***REMOVED***и***REMOVED***рассылку***REMOVED***`BROADCAST`.
***REMOVED******REMOVED******REMOVED***4.3:***REMOVED***Обновить***REMOVED***модульные***REMOVED***тесты***REMOVED***JUnit***REMOVED***5***REMOVED***для***REMOVED***`LocalStorage`,***REMOVED***`AiGenerator`***REMOVED***и***REMOVED***`Rooms`.
