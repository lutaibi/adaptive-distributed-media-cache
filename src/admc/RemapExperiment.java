package admc;

/**
 * Measures how many keys move to a different node when a cache node is
 * added, comparing consistent hashing with modulo hashing.
 */
public class RemapExperiment {
    public static void main(String[] args) {
        int numKeys = 100_000; // number of keys to place
        int virtualNodesPerNode = 100; // points each node gets on the ring

        HashRing ring = new HashRing(virtualNodesPerNode);
        for (int i = 0; i <= 4; i++) {
            ring.addNode("node-" + i);
        }

        String[] before = new String[numKeys];
        for (int key = 0; key < numKeys; key++) {
            before[key] = ring.nodeFor(key);
        }

        ring.addNode("node-5");
        int ringMoved = 0;
        for (int key = 0; key < numKeys; key++) {
            if (!ring.nodeFor(key).equals(before[key])) {
                ringMoved++;
            }
        }

        int moduloMoved = 0;
        for (int key = 0; key < numKeys; key++) {
            long h = HashRing.hash(key);
            int ownerWith4 = (int) Math.floorMod(h, 4L);
            int ownerWith5 = (int) Math.floorMod(h, 5L);
            if (ownerWith4 != ownerWith5) {
                moduloMoved++;
            }
        }

        System.out.printf("Keys: %,d, virtual nodes per node: %d%n", numKeys, virtualNodesPerNode);
        System.out.printf("Consistent hashing: %.1f%% of keys moved going from 4 to 5 nodes%n",
                100.0 * ringMoved / numKeys);
        System.out.printf("Modulo hashing:     %.1f%% of keys moved going from 4 to 5 nodes%n",
                100.0 * moduloMoved / numKeys);
    }
}
