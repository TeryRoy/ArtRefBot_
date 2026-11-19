package***REMOVED***ru.artref;

import***REMOVED***org.telegram.telegrambots.meta.TelegramBotsApi;
import***REMOVED***org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import***REMOVED***org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public***REMOVED***class***REMOVED***Main***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***static***REMOVED***void***REMOVED***main(String[]***REMOVED***args)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***try***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***TelegramBotsApi***REMOVED***api***REMOVED***=***REMOVED***new***REMOVED***TelegramBotsApi(DefaultBotSession.class);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***ReferenceStorage***REMOVED***storage***REMOVED***=***REMOVED***new***REMOVED***ReferenceStorage();
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***ImageGenerator***REMOVED***generator***REMOVED***=***REMOVED***new***REMOVED***ImageGenerator(BotConfig.POLLINATIONS_API_KEY);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***BotLogic***REMOVED***logic***REMOVED***=***REMOVED***new***REMOVED***BotLogic(storage,***REMOVED***generator);

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***api.registerBot(new***REMOVED***ArtRefBot(logic));
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***System.out.println("Бот***REMOVED***запущен");
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***}***REMOVED***catch***REMOVED***(TelegramApiException***REMOVED***e)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***e.printStackTrace();
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***}
***REMOVED******REMOVED******REMOVED******REMOVED***}
}
