package admc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Checks that LruCache stores values correctly and always evicts the
 * least recently used entry when full.
 */
public class LruCacheTest {

    @Test
    public void getReturnsNullForMissingKey() {
        LruCache<Integer, String> cache = new LruCache<>(2);
        assertNull(cache.get(1));
    }

    @Test
    public void getReturnsStoredValue() {
        LruCache<Integer, String> cache = new LruCache<>(2);
        cache.put(1, "a");
        assertEquals("a", cache.get(1));
    }

    @Test
    public void evictsLeastRecentlyUsedWhenFull() {
        LruCache<Integer, String> cache = new LruCache<>(2);
        cache.put(1, "a");
        cache.put(2, "b");
        cache.put(3, "c"); // full, nothing has been read, so 1 is the oldest

        assertNull(cache.get(1));
        assertEquals("b", cache.get(2));
        assertEquals("c", cache.get(3));
    }

    @Test
    public void getMakesKeyMostRecentlyUsed() {
        LruCache<Integer, String> cache = new LruCache<>(2);
        cache.put(1, "a");
        cache.put(2, "b");
        cache.get(1);        // 1 is now more recent than 2
        cache.put(3, "c");   // so 2 should be evicted, not 1

        assertNull(cache.get(2));
        assertEquals("a", cache.get(1));
    }

    @Test
    public void putOnExistingKeyUpdatesValueWithoutGrowing() {
        LruCache<Integer, String> cache = new LruCache<>(2);
        cache.put(1, "a");
        cache.put(1, "a2");

        assertEquals("a2", cache.get(1));
        assertEquals(1, cache.size());
    }

    @Test
    public void putOnExistingKeyMakesItMostRecentlyUsed() {
        LruCache<Integer, String> cache = new LruCache<>(2);
        cache.put(1, "a");
        cache.put(2, "b");
        cache.put(1, "a2");  // updating 1 counts as using it
        cache.put(3, "c");   // so 2 should be evicted

        assertNull(cache.get(2));
        assertEquals("a2", cache.get(1));
    }

    @Test
    public void sizeNeverExceedsCapacity() {
        LruCache<Integer, String> cache = new LruCache<>(3);
        for (int i = 0; i < 10; i++) {
            cache.put(i, "v" + i);
        }
        assertEquals(3, cache.size());
    }

    @Test
    public void capacityOneKeepsOnlyLatestKey() {
        LruCache<Integer, String> cache = new LruCache<>(1);
        cache.put(1, "a");
        cache.put(2, "b");

        assertNull(cache.get(1));
        assertEquals("b", cache.get(2));
        assertEquals(1, cache.size());
    }
}