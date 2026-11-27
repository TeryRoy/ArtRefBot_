ArtRefBot***REMOVED***—***REMOVED***Telegram-бот***REMOVED***для***REMOVED***художников

Telegram-бот***REMOVED***для***REMOVED***получения***REMOVED***фото-референсов***REMOVED***из***REMOVED***закрытого***REMOVED***локального***REMOVED***хранилища,***REMOVED***генерации***REMOVED***изображений***REMOVED***через***REMOVED***ИИ***REMOVED***и***REMOVED***проведения***REMOVED***совместных***REMOVED***скетч-сессий.

Функциональность
-***REMOVED***Безопасное***REMOVED***локальное***REMOVED***хранилище:***REMOVED***изображения***REMOVED***хранятся***REMOVED***в***REMOVED***закрытой***REMOVED***системной***REMOVED***директории***REMOVED***(вне***REMOVED***resources***REMOVED***и***REMOVED***публичного***REMOVED***доступа),***REMOVED***проверяются***REMOVED***на***REMOVED***Path***REMOVED***Traversal***REMOVED***и***REMOVED***передаются***REMOVED***в***REMOVED***Telegram***REMOVED***потоком***REMOVED***байтов***REMOVED***(InputStream).
-***REMOVED***Умная***REMOVED***выдача***REMOVED***без***REMOVED***повторов:***REMOVED***алгоритм***REMOVED***ShuffleBag***REMOVED***гарантирует,***REMOVED***что***REMOVED***пользователь***REMOVED***увидит***REMOVED***все***REMOVED***референсы***REMOVED***в***REMOVED***категории***REMOVED***до***REMOVED***того,***REMOVED***как***REMOVED***они***REMOVED***начнут***REMOVED***повторяться.
-***REMOVED***ИИ-генерация:***REMOVED***создание***REMOVED***референсов***REMOVED***по***REMOVED***текстовому***REMOVED***описанию***REMOVED***через***REMOVED***/generate.
-***REMOVED***Многопользовательский***REMOVED***режим***REMOVED***(Скетч-комнаты):
***REMOVED******REMOVED******REMOVED******REMOVED***-***REMOVED***/room***REMOVED***create***REMOVED***—***REMOVED***создание***REMOVED***приватной***REMOVED***комнаты***REMOVED***с***REMOVED***4-значным***REMOVED***кодом.
***REMOVED******REMOVED******REMOVED******REMOVED***-***REMOVED***/room***REMOVED***join***REMOVED***[код]***REMOVED***—***REMOVED***подключение***REMOVED***других***REMOVED***художников***REMOVED***к***REMOVED***комнате.
***REMOVED******REMOVED******REMOVED******REMOVED***-***REMOVED***/room***REMOVED***next***REMOVED***[категория]***REMOVED***—***REMOVED***синхронная***REMOVED***отправка***REMOVED***одного***REMOVED***референса***REMOVED***всем***REMOVED***участникам***REMOVED***комнаты.

Принципы***REMOVED***ООП***REMOVED***и***REMOVED***архитектура
-***REMOVED***Полиморфизм:***REMOVED***бизнес-логика***REMOVED***(BotLogic)***REMOVED***взаимодействует***REMOVED***с***REMOVED***источниками***REMOVED***изображений***REMOVED***через***REMOVED***единый***REMOVED***интерфейс***REMOVED***PhotoSource.
-***REMOVED***Наследование:***REMOVED***базовый***REMOVED***абстрактный***REMOVED***класс***REMOVED***BaseSource***REMOVED***инкапсулирует***REMOVED***логирование***REMOVED***(SLF4J)***REMOVED***и***REMOVED***валидацию***REMOVED***запросов;***REMOVED***от***REMOVED***него***REMOVED***наследуются***REMOVED***LocalStorage***REMOVED***и***REMOVED***AiGenerator.
-***REMOVED***Логирование:***REMOVED***реализовано***REMOVED***на***REMOVED***базе***REMOVED***SLF4J***REMOVED***+***REMOVED***Logback***REMOVED***с***REMOVED***записью***REMOVED***событий***REMOVED***в***REMOVED***консоль***REMOVED***и***REMOVED***ротируемый***REMOVED***файл***REMOVED***logs/artrefbot.log.

Запуск***REMOVED***проекта
1.***REMOVED***Задайте***REMOVED***переменные***REMOVED***окружения:
***REMOVED******REMOVED******REMOVED******REMOVED***-***REMOVED***BOT_TOKEN***REMOVED***—***REMOVED***токен***REMOVED***вашего***REMOVED***Telegram-бота***REMOVED***(обязательно)
***REMOVED******REMOVED******REMOVED******REMOVED***-***REMOVED***BOT_USERNAME***REMOVED***—***REMOVED***имя***REMOVED***бота***REMOVED***(по***REMOVED***умолчанию***REMOVED***ArtRefBot)
***REMOVED******REMOVED******REMOVED******REMOVED***-***REMOVED***STORAGE_PATH***REMOVED***—***REMOVED***путь***REMOVED***к***REMOVED***закрытой***REMOVED***папке***REMOVED***с***REMOVED***фото***REMOVED***(по***REMOVED***умолчанию***REMOVED***./secure_refs)
***REMOVED******REMOVED******REMOVED******REMOVED***-***REMOVED***POLLINATIONS_API_KEY***REMOVED***—***REMOVED***API-ключ***REMOVED***для***REMOVED***генерации***REMOVED***изображений***REMOVED***(опционально)
2.***REMOVED***Положите***REMOVED***изображения***REMOVED***(.jpg,***REMOVED***.png,***REMOVED***.webp)***REMOVED***в***REMOVED***подпапки***REMOVED***portrait,***REMOVED***pose,***REMOVED***landscape,***REMOVED***animal***REMOVED***внутри***REMOVED***STORAGE_PATH.
3.***REMOVED***Соберите***REMOVED***и***REMOVED***запустите:
***REMOVED******REMOVED******REMOVED***mvn***REMOVED***clean***REMOVED***package
***REMOVED******REMOVED******REMOVED***java***REMOVED***-jar***REMOVED***target/art-ref-bot-1.0-SNAPSHOT.jar