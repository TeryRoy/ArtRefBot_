package***REMOVED***ru.artref.util;

import***REMOVED***java.util.ArrayList;
import***REMOVED***java.util.Collections;
import***REMOVED***java.util.List;
import***REMOVED***java.util.Random;

public***REMOVED***class***REMOVED***ShuffleBag***REMOVED***{

***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***final***REMOVED***List<String>***REMOVED***items***REMOVED***=***REMOVED***new***REMOVED***ArrayList<>();
***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***final***REMOVED***List<String>***REMOVED***remaining***REMOVED***=***REMOVED***new***REMOVED***ArrayList<>();
***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***final***REMOVED***Random***REMOVED***random***REMOVED***=***REMOVED***new***REMOVED***Random();

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***void***REMOVED***setItems(List<String>***REMOVED***newItems)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***this.items.clear();
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***this.items.addAll(newItems);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***refill();
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***String***REMOVED***next()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***if***REMOVED***(items.isEmpty())***REMOVED***return***REMOVED***null;
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***if***REMOVED***(remaining.isEmpty())***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***refill();
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***}
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***remaining.remove(remaining.size()***REMOVED***-***REMOVED***1);
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***void***REMOVED***refill()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***remaining.clear();
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***remaining.addAll(items);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***Collections.shuffle(remaining,***REMOVED***random);
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***boolean***REMOVED***isEmpty()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***items.isEmpty();
***REMOVED******REMOVED******REMOVED******REMOVED***}
}