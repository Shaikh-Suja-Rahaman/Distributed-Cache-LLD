public interface Database {
    Object fetch(Object key);
    void store(Object key, Object value);
}
