package***REMOVED***ru.artref;

import***REMOVED***org.junit.jupiter.api.Test;
import***REMOVED***static***REMOVED***org.junit.jupiter.api.Assertions.*;

class***REMOVED***ImageGeneratorTest***REMOVED***{

***REMOVED******REMOVED******REMOVED******REMOVED***@Test
***REMOVED******REMOVED******REMOVED******REMOVED***void***REMOVED***buildsValidUrlWithEncodedPrompt()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***ImageGenerator***REMOVED***generator***REMOVED***=***REMOVED***new***REMOVED***ImageGenerator("test_key");
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***String***REMOVED***url***REMOVED***=***REMOVED***generator.generateImageUrl("кот***REMOVED***в***REMOVED***космосе");

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertNotNull(url);
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertTrue(url.startsWith("https://pollinations.ai"));
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertTrue(url.contains("&width=1024&height=1024"));
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertTrue(url.endsWith("&key=test_key"));
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***@Test
***REMOVED******REMOVED******REMOVED******REMOVED***void***REMOVED***returnsNullForBlankPrompt()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***ImageGenerator***REMOVED***generator***REMOVED***=***REMOVED***new***REMOVED***ImageGenerator("test_key");
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertNull(generator.generateImageUrl("***REMOVED******REMOVED******REMOVED***"));
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertNull(generator.generateImageUrl(null));
***REMOVED******REMOVED******REMOVED******REMOVED***}
}
