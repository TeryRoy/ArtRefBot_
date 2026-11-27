package***REMOVED***ru.artref.source;

import***REMOVED***java.net.URLEncoder;
import***REMOVED***java.nio.charset.StandardCharsets;

public***REMOVED***class***REMOVED***AiGenerator***REMOVED***extends***REMOVED***BaseSource***REMOVED***{

***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***static***REMOVED***final***REMOVED***String***REMOVED***BASE_URL***REMOVED***=***REMOVED***"https://pollinations.ai";
***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***final***REMOVED***String***REMOVED***apiKey;

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***AiGenerator(String***REMOVED***apiKey)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***this.apiKey***REMOVED***=***REMOVED***apiKey;
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***@Override
***REMOVED******REMOVED******REMOVED******REMOVED***protected***REMOVED***PhotoData***REMOVED***fetch(long***REMOVED***userId,***REMOVED***String***REMOVED***prompt)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***String***REMOVED***encoded***REMOVED***=***REMOVED***URLEncoder.encode(prompt,***REMOVED***StandardCharsets.UTF_8);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***String***REMOVED***url***REMOVED***=***REMOVED***BASE_URL***REMOVED***+***REMOVED***encoded
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***+***REMOVED***"?nologo=true&width=1024&height=1024&seed="***REMOVED***+***REMOVED***System.currentTimeMillis();

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***if***REMOVED***(apiKey***REMOVED***!=***REMOVED***null***REMOVED***&&***REMOVED***!apiKey.isEmpty())***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***url***REMOVED***+=***REMOVED***"&key="***REMOVED***+***REMOVED***apiKey;
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***}
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***PhotoData.ofUrl(url);
***REMOVED******REMOVED******REMOVED******REMOVED***}
}