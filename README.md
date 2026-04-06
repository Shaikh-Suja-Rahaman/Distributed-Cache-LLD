# Distributed-Cache-LLD

## UML Class Diagram (Simple LLD)

```mermaid
classDiagram
	class DistributedCache {
		- nodes: List~CacheNode~
		- strategy: DistributionStrategy
		- db: Database
		+ get(key: String): Object
		+ put(key: String, value: Object): void
	}

	class DistributionStrategy {
		<<interface>>
		+ getNode(key: String, nodes: List~CacheNode~): CacheNode
	}

	class ModuloStrategy {
		+ getNode(key: String, nodes: List~CacheNode~): CacheNode
		- hash(key: String): int
	}

	class ConsistentHashStrategy {
		+ getNode(key: String, nodes: List~CacheNode~): CacheNode
		- ring: SortedMap~Int, CacheNode~
	}

	class Database {
		<<interface>>
		+ fetch(key: String): Object
		+ store(key: String, value: Object): void
	}

	class CacheNode {
		- nodeId: String
		- policy: EvictionPolicy~String, Object~
		+ get(key: String): Object
		+ put(key: String, value: Object): void
		+ containsKey(key: String): bool
	}

	class EvictionPolicy {
		<<interface>>
		+ get(key: String): Object
		+ put(key: String, value: Object): void
		+ containsKey(key: String): bool
	}

	class LRUPolicy {
		- capacity: int
		- map: LinkedHashMap~String, Object~
		+ get(key: String): Object
		+ put(key: String, value: Object): void
		+ containsKey(key: String): bool
	}

	class LFUPolicy {
		- freqMap: Map~String, int~
		- minHeap: PriorityQueue~String~
		+ get(key: String): Object
		+ put(key: String, value: Object): void
		+ containsKey(key: String): bool
	}

	DistributedCache "1" o-- "*" CacheNode : has-a
	DistributedCache --> DistributionStrategy : uses
	DistributedCache --> Database : uses
	CacheNode --> EvictionPolicy : uses

	ModuloStrategy ..|> DistributionStrategy : implements
	ConsistentHashStrategy ..|> DistributionStrategy : future extension
	LRUPolicy ..|> EvictionPolicy : implements
	LFUPolicy ..|> EvictionPolicy : future extension
```

Assumption: `put(key, value)` updates cache and database.
