package***REMOVED***ru.artref;

import***REMOVED***org.junit.jupiter.api.Test;
import***REMOVED***ru.artref.util.ShuffleBag;

import***REMOVED***java.util.Arrays;
import***REMOVED***java.util.HashSet;
import***REMOVED***java.util.List;
import***REMOVED***java.util.Set;

import***REMOVED***static***REMOVED***org.junit.jupiter.api.Assertions.*;

class***REMOVED***ShuffleBagTest***REMOVED***{

***REMOVED******REMOVED******REMOVED******REMOVED***@Test
***REMOVED******REMOVED******REMOVED******REMOVED***void***REMOVED***returnsAllItemsWithoutRepeatsInOneCycle()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***ShuffleBag***REMOVED***bag***REMOVED***=***REMOVED***new***REMOVED***ShuffleBag();
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***List<String>***REMOVED***source***REMOVED***=***REMOVED***Arrays.asList("url1",***REMOVED***"url2",***REMOVED***"url3");
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***bag.setItems(source);

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***Set<String>***REMOVED***received***REMOVED***=***REMOVED***new***REMOVED***HashSet<>();
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***received.add(bag.next());
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***received.add(bag.next());
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***received.add(bag.next());

***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertEquals(3,***REMOVED***received.size());
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertTrue(received.containsAll(source));
***REMOVED******REMOVED******REMOVED******REMOVED***}

***REMOVED******REMOVED******REMOVED******REMOVED***@Test
***REMOVED******REMOVED******REMOVED******REMOVED***void***REMOVED***returnsNullWhenEmpty()***REMOVED***{
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***ShuffleBag***REMOVED***bag***REMOVED***=***REMOVED***new***REMOVED***ShuffleBag();
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertTrue(bag.isEmpty());
***REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED******REMOVED***assertNull(bag.next());
***REMOVED******REMOVED******REMOVED******REMOVED***}
}
