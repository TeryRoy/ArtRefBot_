package ru.artref;

import org.junit.jupiter.api.Test;
import ru.artref.util.ShuffleBag;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ShuffleBagTest {

    @Test
    void returnsAllItemsWithoutRepeatsInOneCycle() {
        ShuffleBag bag = new ShuffleBag();
        List<String> source = Arrays.asList("url1", "url2", "url3");
        bag.setItems(source);

        Set<String> received = new HashSet<>();
        received.add(bag.next());
        received.add(bag.next());
        received.add(bag.next());

        assertEquals(3, received.size());
        assertTrue(received.containsAll(source));
    }

    @Test
    void returnsNullWhenEmpty() {
        ShuffleBag bag = new ShuffleBag();
        assertTrue(bag.isEmpty());
        assertNull(bag.next());
    }
}
