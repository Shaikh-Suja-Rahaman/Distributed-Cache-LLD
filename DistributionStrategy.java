import java.util.List;

public interface DistributionStrategy {
    CacheNode getNode(Object key, List<CacheNode> nodes);
}
