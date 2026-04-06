import java.util.ArrayList;
import java.util.List;

public class DistributedCache {
    private final List<CacheNode> nodes;
    private final DistributionStrategy strategy;
    private final Database database;

    public DistributedCache(int numNodes,
                            int nodeCapacity,
                            DistributionStrategy strategy,
                            Database database) {
        this.strategy = strategy;
        this.database = database;
        this.nodes = new ArrayList<>();

        for (int i = 0; i < numNodes; i++) {
            EvictionPolicy<Object, Object> policy = new LRUEvictionPolicy<>(nodeCapacity);
            nodes.add(new CacheNode("node-" + i, policy));
        }
    }

    public Object get(Object key) {
        CacheNode node = strategy.getNode(key, nodes);
        if (node.containsKey(key)) {
            System.out.println("Cache HIT on " + node.getNodeId());
            return node.get(key);
        }

        // Cache miss: fetch from DB, populate cache, return value.
        System.out.println("Cache MISS on " + node.getNodeId() + " - fetching from DB");
        Object value = database.fetch(key);
        if (value != null) {
            node.put(key, value);
        }
        return value;
    }

    public void put(Object key, Object value) {
        CacheNode node = strategy.getNode(key, nodes);
        node.put(key, value);

        // Assumption: caller or a write-through layer handles DB persistence.
        // If write-through is required here: database.store(key, value);
    }
}
