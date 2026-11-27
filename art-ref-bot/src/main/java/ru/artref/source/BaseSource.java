package***REMOVED***ru.artref.source;

import***REMOVED***org.slf4j.Logger;
import***REMOVED***org.slf4j.LoggerFactory;

public***REMOVED***abstract***REMOVED***class***REMOVED***BaseSource***REMOVED***implements***REMOVED***PhotoSource***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED***protected***REMOVED***final***REMOVED***Logger***REMOVED***log***REMOVED***=***REMOVED***LoggerFactory.getLogger(getClass());

***REMOVED******REMOVED******REMOVED******REMOVED***@Override
***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***final***REMOVED***PhotoData***REMOVED***get(long***REMOVED***userId,***REMOVED***String***REMOVED***query)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***if***REMOVED***(query***REMOVED***==***REMOVED***null***REMOVED***||***REMOVED***query.isBlank())***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***log.warn("Пустой***REMOVED***запрос***REMOVED***от***REMOVED***user={}",***REMOVED***userId);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***null;
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***}
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***log.info("Запрос***REMOVED***фото:***REMOVED***user={},***REMOVED***query='{}'",***REMOVED***userId,***REMOVED***query.trim());
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***fetch(userId,***REMOVED***query.trim());
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***protected***REMOVED***abstract***REMOVED***PhotoData***REMOVED***fetch(long***REMOVED***userId,***REMOVED***String***REMOVED***query);
}
