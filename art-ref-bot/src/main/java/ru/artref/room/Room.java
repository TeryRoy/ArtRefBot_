package***REMOVED***ru.artref.room;

import***REMOVED***java.util.Collections;
import***REMOVED***java.util.Set;
import***REMOVED***java.util.concurrent.ConcurrentHashMap;

public***REMOVED***class***REMOVED***Room***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***final***REMOVED***String***REMOVED***code;
***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***final***REMOVED***Set<Long>***REMOVED***users***REMOVED***=***REMOVED***ConcurrentHashMap.newKeySet();

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***Room(String***REMOVED***code,***REMOVED***long***REMOVED***creatorId)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***this.code***REMOVED***=***REMOVED***code;
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***this.users.add(creatorId);
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***String***REMOVED***getCode()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***code;
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***void***REMOVED***add(long***REMOVED***userId)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***users.add(userId);
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***void***REMOVED***remove(long***REMOVED***userId)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***users.remove(userId);
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***Set<Long>***REMOVED***getUsers()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***Collections.unmodifiableSet(users);
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***boolean***REMOVED***isEmpty()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***users.isEmpty();
***REMOVED******REMOVED******REMOVED******REMOVED***}
}