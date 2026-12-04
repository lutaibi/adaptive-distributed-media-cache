package admc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Checks that LfuCache evicts the least frequently used entry, breaks
 * ties by least recently used, and resets its minimum frequency correctly.
 */
public class LfuCacheTest {

    @Test
    public void getReturnsNullForMissingKey() {
        LfuCache<Integer, String> cache = new LfuCache<>(2);
        assertNull(cache.get(1));
    }

    @Test
    public void evictsLeastFrequentlyUsedWhenFull() {
        LfuCache<Integer, String> cache = new LfuCache<>(2);
        cache.put(1, "a");
        cache.put(2, "b");
        cache.get(1);
        cache.get(1);        // 1 used 3 times, 2 used once
        cache.put(3, "c");   // so 2 should be evicted

        assertNull(cache.get(2));
        assertEquals("a", cache.get(1));
        assertEquals("c", cache.get(3));
    }

    @Test
    public void tieIsBrokenByLeastRecentlyUsed() {
        LfuCache<Integer, String> cache = new LfuCache<>(2);
        cache.put(1, "a");
        cache.put(2, "b");
        cache.get(2);
        cache.get(1);        // both used twice; 2 reached that count first
        cache.put(3, "c");   // so 2 should be evicted

        assertNull(cache.get(2));
        assertEquals("a", cache.get(1));
    }

    @Test
    public void putOnExistingKeyCountsAsUse() {
        LfuCache<Integer, String> cache = new LfuCache<>(2);
        cache.put(1, "a");
        cache.put(2, "b");
        cache.put(1, "a2");  // 1 now used twice, 2 once
        cache.put(3, "c");   // so 2 should be evicted

        assertNull(cache.get(2));
        assertEquals("a2", cache.get(1));
        assertEquals(2, cache.size());
    }

    /**
     * After an eviction, a new item starts at frequency 1, so it becomes
     * the next eviction candidate even though the old minimum was higher.
     * Tests that minFreq is reset to 1 on insert.
     */
    @Test
    public void newItemIsEvictedBeforeFrequentlyUsedOnes() {
        LfuCache<Integer, String> cache = new LfuCache<>(2);
        cache.put(1, "a");
        cache.put(2, "b");
        cache.get(1);
        cache.get(1);
        cache.get(2);
        cache.get(2);        // both at frequency 3, minimum is 3
        cache.put(3, "c");   // evicts 1 (tie, older); 3 starts at frequency 1
        cache.put(4, "d");   // must evict 3, not 2

        assertNull(cache.get(3));
        assertEquals("b", cache.get(2));
        assertEquals("d", cache.get(4));
    }

    @Test
    public void capacityOneKeepsOnlyLatestKey() {
        LfuCache<Integer, String> cache = new LfuCache<>(1);
        cache.put(1, "a");
        cache.get(1);
        cache.get(1);
        cache.put(2, "b");   // only one slot, so 1 goes despite being used more

        assertNull(cache.get(1));
        assertEquals("b", cache.get(2));
        assertEquals(1, cache.size());
    }
}