public class CacheNode {
    private final String nodeId;
    private final EvictionPolicy<Object, Object> evictionPolicy;

    public CacheNode(String nodeId, EvictionPolicy<Object, Object> evictionPolicy) {
        this.nodeId = nodeId;
        this.evictionPolicy = evictionPolicy;
    }

    public Object get(Object key) {
        return evictionPolicy.get(key);
    }

    public void put(Object key, Object value) {
        evictionPolicy.put(key, value);
    }

    public boolean containsKey(Object key) {
        return evictionPolicy.containsKey(key);
    }

    public String getNodeId() {
        return nodeId;
    }
}
