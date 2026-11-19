package***REMOVED***ru.artref;

import***REMOVED***java.util.HashMap;
import***REMOVED***java.util.List;
import***REMOVED***java.util.Map;

public***REMOVED***class***REMOVED***ReferenceStorage***REMOVED***{

***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***final***REMOVED***Map<String,***REMOVED***YandexDiskPhoto>***REMOVED***providers***REMOVED***=***REMOVED***new***REMOVED***HashMap<>();
***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***final***REMOVED***Map<String,***REMOVED***ShuffleBag>***REMOVED***userBags***REMOVED***=***REMOVED***new***REMOVED***HashMap<>();

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***ReferenceStorage()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***providers.put("portrait",***REMOVED***new***REMOVED***YandexDiskPhoto("https://yandex.ru"));
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***providers.put("pose",***REMOVED***new***REMOVED***YandexDiskPhoto("https://yandex.ru"));
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***providers.put("landscape",***REMOVED***new***REMOVED***YandexDiskPhoto("https://yandex.ru"));
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***providers.put("animal",***REMOVED***new***REMOVED***YandexDiskPhoto("https://yandex.ru"));
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***providers.put("random",***REMOVED***new***REMOVED***YandexDiskPhoto("https://yandex.ru"));
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***String***REMOVED***nextFor(long***REMOVED***userId,***REMOVED***String***REMOVED***category)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***YandexDiskPhoto***REMOVED***provider***REMOVED***=***REMOVED***providers.get(category);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***if***REMOVED***(provider***REMOVED***==***REMOVED***null)***REMOVED***return***REMOVED***null;

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***String***REMOVED***bagKey***REMOVED***=***REMOVED***userId***REMOVED***+***REMOVED***":"***REMOVED***+***REMOVED***category;

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***ShuffleBag***REMOVED***bag***REMOVED***=***REMOVED***userBags.get(bagKey);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***if***REMOVED***(bag***REMOVED***==***REMOVED***null)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***bag***REMOVED***=***REMOVED***new***REMOVED***ShuffleBag();
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***List<String>***REMOVED***urls***REMOVED***=***REMOVED***provider.getImageUrls();
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***if***REMOVED***(urls.isEmpty())***REMOVED***return***REMOVED***null;
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***bag.setItems(urls);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***userBags.put(bagKey,***REMOVED***bag);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***bag.next();
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***boolean***REMOVED***isEmpty(String***REMOVED***category)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***YandexDiskPhoto***REMOVED***provider***REMOVED***=***REMOVED***providers.get(category);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***if***REMOVED***(provider***REMOVED***==***REMOVED***null)***REMOVED***return***REMOVED***true;
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***provider.getImageUrls().isEmpty();
***REMOVED******REMOVED******REMOVED******REMOVED***}
}
