package***REMOVED***ru.artref;

import***REMOVED***org.junit.jupiter.api.Test;
import***REMOVED***static***REMOVED***org.junit.jupiter.api.Assertions.*;

class***REMOVED***BotLogicTest***REMOVED***{

***REMOVED******REMOVED******REMOVED******REMOVED***@Test
***REMOVED******REMOVED******REMOVED******REMOVED***void***REMOVED***handlesStartAndHelpCommands()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***BotLogic***REMOVED***logic***REMOVED***=***REMOVED***new***REMOVED***BotLogic(new***REMOVED***ReferenceStorage(),***REMOVED***new***REMOVED***ImageGenerator("key"));

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***BotResponse***REMOVED***startResp***REMOVED***=***REMOVED***logic.handleMessage(1L,***REMOVED***"/start");
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertEquals(BotResponse.Type.START_WITH_KEYBOARD,***REMOVED***startResp.getType());
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertTrue(startResp.getText().contains("Привет!"));

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***BotResponse***REMOVED***helpResp***REMOVED***=***REMOVED***logic.handleMessage(1L,***REMOVED***"/help");
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertEquals(BotResponse.Type.TEXT,***REMOVED***helpResp.getType());
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertTrue(helpResp.getText().contains("/generate"));
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***@Test
***REMOVED******REMOVED******REMOVED******REMOVED***void***REMOVED***handlesEmptyGenerateCommand()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***BotLogic***REMOVED***logic***REMOVED***=***REMOVED***new***REMOVED***BotLogic(new***REMOVED***ReferenceStorage(),***REMOVED***new***REMOVED***ImageGenerator("key"));

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***BotResponse***REMOVED***resp***REMOVED***=***REMOVED***logic.handleMessage(1L,***REMOVED***"/generate***REMOVED******REMOVED******REMOVED***");
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertEquals(BotResponse.Type.TEXT,***REMOVED***resp.getType());
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertEquals("Напиши,***REMOVED***что***REMOVED***нарисовать.***REMOVED***Например:***REMOVED***/generate***REMOVED***кот***REMOVED***в***REMOVED***космосе",***REMOVED***resp.getText());
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***@Test
***REMOVED******REMOVED******REMOVED******REMOVED***void***REMOVED***generatesPhotoResponseOnValidPrompt()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***BotLogic***REMOVED***logic***REMOVED***=***REMOVED***new***REMOVED***BotLogic(new***REMOVED***ReferenceStorage(),***REMOVED***new***REMOVED***ImageGenerator("key"));

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***BotResponse***REMOVED***resp***REMOVED***=***REMOVED***logic.handleMessage(1L,***REMOVED***"/generate***REMOVED***дракон");
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertEquals(BotResponse.Type.PHOTO,***REMOVED***resp.getType());
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertEquals("Сгенерировано***REMOVED***по***REMOVED***запросу:***REMOVED***дракон",***REMOVED***resp.getText());
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertTrue(resp.getImageUrl().startsWith("https://pollinations.ai"));
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***@Test
***REMOVED******REMOVED******REMOVED******REMOVED***void***REMOVED***handlesUnknownCommand()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***BotLogic***REMOVED***logic***REMOVED***=***REMOVED***new***REMOVED***BotLogic(new***REMOVED***ReferenceStorage(),***REMOVED***new***REMOVED***ImageGenerator("key"));

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***BotResponse***REMOVED***resp***REMOVED***=***REMOVED***logic.handleMessage(1L,***REMOVED***"абракадабра");
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertEquals(BotResponse.Type.TEXT,***REMOVED***resp.getType());
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertEquals("Неправильная***REMOVED***команда.***REMOVED***Напиши***REMOVED***/help.",***REMOVED***resp.getText());
***REMOVED******REMOVED******REMOVED******REMOVED***}
}
