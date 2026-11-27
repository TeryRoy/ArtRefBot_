package***REMOVED***ru.artref;

import***REMOVED***org.slf4j.Logger;
import***REMOVED***org.slf4j.LoggerFactory;
import***REMOVED***org.telegram.telegrambots.meta.TelegramBotsApi;
import***REMOVED***org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import***REMOVED***org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import***REMOVED***ru.artref.bot.ArtRefBot;
import***REMOVED***ru.artref.bot.BotConfig;
import***REMOVED***ru.artref.bot.BotLogic;
import***REMOVED***ru.artref.room.Rooms;
import***REMOVED***ru.artref.source.AiGenerator;
import***REMOVED***ru.artref.source.LocalStorage;
import***REMOVED***ru.artref.source.PhotoSource;

public***REMOVED***class***REMOVED***Main***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***static***REMOVED***final***REMOVED***Logger***REMOVED***log***REMOVED***=***REMOVED***LoggerFactory.getLogger(Main.class);

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***static***REMOVED***void***REMOVED***main(String[]***REMOVED***args)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***log.info("Запуск***REMOVED***бота...");
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***try***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***TelegramBotsApi***REMOVED***api***REMOVED***=***REMOVED***new***REMOVED***TelegramBotsApi(DefaultBotSession.class);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***PhotoSource***REMOVED***storage***REMOVED***=***REMOVED***new***REMOVED***LocalStorage(BotConfig.STORAGE_PATH);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***PhotoSource***REMOVED***ai***REMOVED***=***REMOVED***new***REMOVED***AiGenerator(BotConfig.POLLINATIONS_API_KEY);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***Rooms***REMOVED***rooms***REMOVED***=***REMOVED***new***REMOVED***Rooms();

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***BotLogic***REMOVED***logic***REMOVED***=***REMOVED***new***REMOVED***BotLogic(storage,***REMOVED***ai,***REMOVED***rooms);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***api.registerBot(new***REMOVED***ArtRefBot(logic));

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***log.info("Бот***REMOVED***запущен!***REMOVED***Папка***REMOVED***хранилища:***REMOVED***{}",***REMOVED***BotConfig.STORAGE_PATH);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***}***REMOVED***catch***REMOVED***(TelegramApiException***REMOVED***e)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***log.error("Ошибка***REMOVED***запуска***REMOVED***бота",***REMOVED***e);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***}
***REMOVED******REMOVED******REMOVED******REMOVED***}
}