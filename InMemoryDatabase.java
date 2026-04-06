import java.util.HashMap;
import java.util.Map;

public class InMemoryDatabase implements Database {
    private final Map<Object, Object> store = new HashMap<>();

    @Override
    public Object fetch(Object key) {
        return store.get(key);
    }

    @Override
    public void store(Object key, Object value) {
        store.put(key, value);
    }
}
