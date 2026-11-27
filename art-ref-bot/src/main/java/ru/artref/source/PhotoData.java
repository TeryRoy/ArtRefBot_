package***REMOVED***ru.artref.source;

import***REMOVED***java.io.InputStream;
import***REMOVED***java.nio.file.Files;
import***REMOVED***java.nio.file.Path;

public***REMOVED***class***REMOVED***PhotoData***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***final***REMOVED***String***REMOVED***url;
***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***final***REMOVED***Path***REMOVED***file;

***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***PhotoData(String***REMOVED***url,***REMOVED***Path***REMOVED***file)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***this.url***REMOVED***=***REMOVED***url;
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***this.file***REMOVED***=***REMOVED***file;
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***static***REMOVED***PhotoData***REMOVED***ofUrl(String***REMOVED***url)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***new***REMOVED***PhotoData(url,***REMOVED***null);
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***static***REMOVED***PhotoData***REMOVED***ofFile(Path***REMOVED***file)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***new***REMOVED***PhotoData(null,***REMOVED***file);
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***boolean***REMOVED***isFile()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***file***REMOVED***!=***REMOVED***null;
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***String***REMOVED***getUrl()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***url;
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***InputStream***REMOVED***getStream()***REMOVED***throws***REMOVED***Exception***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***Files.newInputStream(file);
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***String***REMOVED***getName()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***file.getFileName().toString();
***REMOVED******REMOVED******REMOVED******REMOVED***}
}