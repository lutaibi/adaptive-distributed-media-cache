package admc;

import java.util.Map;
import java.util.TreeMap;

/**
 * A consistent hashing ring that decides which cache node each key is
 * assigned to. Each node is placed at many points on the ring (virtual
 * nodes), and a key is assigned to the first node clockwise from the key's
 * position, wrapping around to the start of the ring if needed.
 */
public class HashRing {
    private final TreeMap<Long, String> ring = new TreeMap<>();

    private final int virtualNodesPerNode;

    /**
     * Creates an empty hash ring.
     *
     * @param virtualNodesPerNode how many points each cache node gets on the ring
     */
    public HashRing(int virtualNodesPerNode) {
        this.virtualNodesPerNode = virtualNodesPerNode;
    }

    /**
     * Turns a key into a position on the ring, using MurmurHash3's 64-bit
     * finalizer (fmix64) to mix the bits so that nearby keys land farther apart.
     *
     * @param key the key or virtual node name to hash
     * @return the key's position on the ring
     */
    public static long hash(Object key) {
        long h = key.hashCode();
        h ^= h >>> 33;
        h *= 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        h *= 0xc4ceb9fe1a85ec53L;
        h ^= h >>> 33;
        return h;
    }

    /**
     * Adds a cache node to the ring by placing its virtual nodes
     * at hashed positions.
     *
     * @param node the name of the cache node to add
     */
    public void addNode(String node) {
        for (int i = 0; i <= virtualNodesPerNode; i++) {
            String label = node + "#" + i;
            long position = hash(label);
            ring.put(position, node);
        }
    }

    /**
     * Finds which cache node owns a key: the first node clockwise from
     * the key's position on the ring, wrapping around to the start if needed.
     *
     * @param key the key to look up
     * @return the name of the cache node that owns the key
     * @throws IllegalStateException if no nodes have been added
     */
    public String nodeFor(Object key) {
        if (ring.isEmpty()) {
            throw new IllegalStateException("No nodes on the ring");
        }
        long position = hash(key);
        Map.Entry<Long, String> entry = ring.ceilingEntry(position);

        // Past the last point, so wrap around to the start of the ring.
        if (entry == null) {
            entry = ring.firstEntry();
        }

        return entry.getValue();
    }
}
