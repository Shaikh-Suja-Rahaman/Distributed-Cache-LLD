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

## Overview

This design separates the distributed cache into three independent concerns:

1. **Routing a key to a node** (`DistributionStrategy`)
2. **Storing values inside a node with limited capacity** (`EvictionPolicy`)
3. **Handling misses using the backing store** (`Database`)

`DistributedCache` is the orchestration layer. It does not know *how* routing or eviction is implemented, it only coordinates them.

## What Each Component Does

- **DistributedCache**
	- Entry point for `get(key)` and `put(key, value)`.
	- Uses the configured strategy to pick the target node.
	- On cache miss, reads from database, writes into cache, then returns value.

- **DistributionStrategy (interface)**
	- Decides which node owns a key.
	- `ModuloStrategy` is the simple current implementation.
	- `ConsistentHashStrategy` is modeled as future extension for better rebalancing behavior.

- **CacheNode**
	- Represents a single node in the distributed cache.
	- Delegates in-node storage behavior to `EvictionPolicy`.

- **EvictionPolicy (interface)**
	- Encapsulates local cache behavior under capacity constraints.
	- `LRUPolicy` is implemented now.
	- `LFUPolicy` is shown as future extension.

- **Database (interface)**
	- Abstracts persistence/backing store.
	- Keeps cache layer independent from concrete DB technology.

## Request Flow

- **put(key, value)**
	1. `DistributedCache` asks `DistributionStrategy` for target node.
	2. Target `CacheNode` stores value through `EvictionPolicy`.
	3. Assumed: database is updated as part of write path.

- **get(key)**
	1. `DistributedCache` resolves target node from strategy.
	2. If key exists in node, return cached value.
	3. On miss, fetch from database, insert into node cache, then return.

## Why This Design

- **Pluggability over hard-coding**
	- Routing and eviction are interface-driven, so new strategies can be added without changing `DistributedCache` logic.

- **Single Responsibility**
	- Routing, storage policy, and data fetch concerns are separated, reducing coupling.

- **Easy extension path**
	- Upgrading from modulo to consistent hashing, or from LRU to LFU/MRU, is mostly configuration + new class implementation.

- **Good LLD interview balance**
	- Keeps implementation simple for in-memory exercise while preserving production-style extensibility points.
