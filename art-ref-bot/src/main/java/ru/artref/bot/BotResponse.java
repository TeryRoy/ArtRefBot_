package***REMOVED***ru.artref.bot;

import***REMOVED***ru.artref.source.PhotoData;

import***REMOVED***java.util.Collections;
import***REMOVED***java.util.List;

public***REMOVED***class***REMOVED***BotResponse***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***enum***REMOVED***Type***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***TEXT,
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***PHOTO,
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***BROADCAST,
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***START_WITH_KEYBOARD
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***final***REMOVED***Type***REMOVED***type;
***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***final***REMOVED***String***REMOVED***text;
***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***final***REMOVED***PhotoData***REMOVED***photo;
***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***final***REMOVED***List<Long>***REMOVED***chatIds;

***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***BotResponse(Type***REMOVED***type,***REMOVED***String***REMOVED***text,***REMOVED***PhotoData***REMOVED***photo,***REMOVED***List<Long>***REMOVED***chatIds)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***this.type***REMOVED***=***REMOVED***type;
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***this.text***REMOVED***=***REMOVED***text;
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***this.photo***REMOVED***=***REMOVED***photo;
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***this.chatIds***REMOVED***=***REMOVED***chatIds;
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***static***REMOVED***BotResponse***REMOVED***text(String***REMOVED***text)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***new***REMOVED***BotResponse(Type.TEXT,***REMOVED***text,***REMOVED***null,***REMOVED***Collections.emptyList());
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***static***REMOVED***BotResponse***REMOVED***photo(PhotoData***REMOVED***photo,***REMOVED***String***REMOVED***caption)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***new***REMOVED***BotResponse(Type.PHOTO,***REMOVED***caption,***REMOVED***photo,***REMOVED***Collections.emptyList());
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***static***REMOVED***BotResponse***REMOVED***broadcast(List<Long>***REMOVED***chatIds,***REMOVED***PhotoData***REMOVED***photo,***REMOVED***String***REMOVED***caption)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***new***REMOVED***BotResponse(Type.BROADCAST,***REMOVED***caption,***REMOVED***photo,***REMOVED***chatIds);
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***static***REMOVED***BotResponse***REMOVED***start(String***REMOVED***greeting)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***new***REMOVED***BotResponse(Type.START_WITH_KEYBOARD,***REMOVED***greeting,***REMOVED***null,***REMOVED***Collections.emptyList());
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***Type***REMOVED***getType()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***type;
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***String***REMOVED***getText()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***text;
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***PhotoData***REMOVED***getPhoto()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***photo;
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***List<Long>***REMOVED***getChatIds()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***chatIds;
***REMOVED******REMOVED******REMOVED******REMOVED***}
}