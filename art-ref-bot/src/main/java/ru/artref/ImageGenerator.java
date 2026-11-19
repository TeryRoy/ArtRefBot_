package***REMOVED***ru.artref;

import***REMOVED***java.net.URLEncoder;
import***REMOVED***java.nio.charset.StandardCharsets;

public***REMOVED***class***REMOVED***ImageGenerator***REMOVED***{

***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***static***REMOVED***final***REMOVED***String***REMOVED***BASE_URL***REMOVED***=***REMOVED***"https://pollinations.ai";
***REMOVED******REMOVED******REMOVED******REMOVED***private***REMOVED***final***REMOVED***String***REMOVED***apiKey;

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***ImageGenerator(String***REMOVED***apiKey)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***this.apiKey***REMOVED***=***REMOVED***apiKey;
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***public***REMOVED***String***REMOVED***generateImageUrl(String***REMOVED***userPrompt)***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***if***REMOVED***(userPrompt***REMOVED***==***REMOVED***null***REMOVED***||***REMOVED***userPrompt.trim().isEmpty())***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***null;
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***String***REMOVED***encodedPrompt***REMOVED***=***REMOVED***URLEncoder.encode(userPrompt.trim(),***REMOVED***StandardCharsets.UTF_8);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***String***REMOVED***url***REMOVED***=***REMOVED***BASE_URL***REMOVED***+***REMOVED***encodedPrompt
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***+***REMOVED***"?nologo=true"
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***+***REMOVED***"&width=1024"
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***+***REMOVED***"&height=1024"
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***+***REMOVED***"&seed="***REMOVED***+***REMOVED***System.currentTimeMillis();

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***if***REMOVED***(apiKey***REMOVED***!=***REMOVED***null***REMOVED***&&***REMOVED***!apiKey.isEmpty())***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***url***REMOVED***+=***REMOVED***"&key="***REMOVED***+***REMOVED***apiKey;
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***}
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***return***REMOVED***url;
***REMOVED******REMOVED******REMOVED******REMOVED***}
}
