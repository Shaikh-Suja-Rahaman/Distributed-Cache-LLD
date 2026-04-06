public class Main {
    public static void main(String[] args) {
        Database db = new InMemoryDatabase();
        DistributionStrategy strategy = new ModuloDistributionStrategy();

        DistributedCache cache = new DistributedCache(
            3,
            100,
            strategy,
            db
        );

        cache.put("user:42", new User("Alice"));

        Object user42 = cache.get("user:42");
        System.out.println("Fetched user:42 -> " + user42);

        db.store("user:99", new User("Bob"));
        Object user99 = cache.get("user:99");
        System.out.println("Fetched user:99 -> " + user99);
    }
}
