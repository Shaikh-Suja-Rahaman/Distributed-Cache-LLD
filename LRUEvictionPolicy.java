import java.util.LinkedHashMap;
import java.util.Map;

public class LRUEvictionPolicy<K, V> implements EvictionPolicy<K, V> {
    private final int capacity;

    // accessOrder=true keeps recently used items near the tail.
    private final LinkedHashMap<K, V> map;

    public LRUEvictionPolicy(int capacity) {
        this.capacity = capacity;
        this.map = new LinkedHashMap<>(capacity, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > LRUEvictionPolicy.this.capacity;
            }
        };
    }

    @Override
    public V get(K key) {
        return map.getOrDefault(key, null);
    }

    @Override
    public void put(K key, V value) {
        map.put(key, value);
    }

    @Override
    public boolean containsKey(K key) {
        return map.containsKey(key);
    }
}
