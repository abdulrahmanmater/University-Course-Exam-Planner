# Complexity tables

Every figure below is read from the code under `src/main/java/eg/edu/benha/ele331`, not from a textbook. `n` is the number of stored items, `V` the number of vertices, `E` the number of edges, `C` the number of connected components, `k` the number of keys inside a range. Costs are per call.

## Data structures

### DynamicArray

| Operation | Average | Worst case | Source |
| --- | --- | --- | --- |
| `add(T value)` | O(1) amortised | O(n) when the backing array doubles | `structures/DynamicArray.java` |
| `get(int index)` | O(1) | O(1) | `structures/DynamicArray.java` |
| `remove(int index)` | O(n) | O(n) | `structures/DynamicArray.java` |
| `size()` | O(1) | O(1) | `structures/DynamicArray.java` |

Space: O(n). One backing `Object[]`, 10 slots at construction, doubled when full, halved when size falls to a quarter of capacity and never below 10.

### Stack

| Operation | Average | Worst case | Source |
| --- | --- | --- | --- |
| `push(T value)` | O(1) | O(1) | `structures/Stack.java` |
| `pop()` | O(1) | O(1) | `structures/Stack.java` |
| `peek()` | O(1) | O(1) | `structures/Stack.java` |
| `isEmpty()` | O(1) | O(1) | `structures/Stack.java` |
| `size()` | O(1) | O(1) | `structures/Stack.java` |

Space: O(n). One linked node per pushed value.

### Queue

| Operation | Average | Worst case | Source |
| --- | --- | --- | --- |
| `enqueue(T value)` | O(1) | O(1) | `structures/Queue.java` |
| `dequeue()` | O(1) | O(1) | `structures/Queue.java` |
| `peek()` | O(1) | O(1) | `structures/Queue.java` |
| `isEmpty()` | O(1) | O(1) | `structures/Queue.java` |
| `size()` | O(1) | O(1) | `structures/Queue.java` |

Space: O(n). Linked nodes with `first` and `last` pointers.

### Bag

| Operation | Average | Worst case | Source |
| --- | --- | --- | --- |
| `add(T item)` | O(1) | O(1) | `structures/Bag.java` |
| `isEmpty()` | O(1) | O(1) | `structures/Bag.java` |
| `size()` | O(1) | O(1) | `structures/Bag.java` |
| `iterator()`, `hasNext()`, `next()` | O(1) per step | O(1) per step | `structures/Bag.java` |
| full traversal | O(n) | O(n) | `structures/Bag.java` |

Space: O(n). Singly linked list; no removal operation.

### HashTable

| Operation | Average | Worst case | Source |
| --- | --- | --- | --- |
| `put(K key, V value)` | O(1) | O(n) | `structures/HashTable.java` |
| `get(K key)` | O(1) | O(n) | `structures/HashTable.java` |
| `remove(K key)` | O(1) | O(n) | `structures/HashTable.java` |
| `contains(K key)` | O(1) | O(n) | `structures/HashTable.java` |
| `hash(K key)` | O(1) | O(1) | `structures/HashTable.java` |
| `size()` | O(1) | O(1) | `structures/HashTable.java` |
| `keys()` | O(n) | O(n) | `structures/HashTable.java` |

Space: O(n). Bucket array starts at 10, doubles at load factor 0.75; one node per key.

### BST

| Operation | Average | Worst case | Source |
| --- | --- | --- | --- |
| `put(K key, V value)` | O(log n) | O(n) | `structures/BST.java` |
| `get(K key)` | O(log n) | O(n) | `structures/BST.java` |
| `delete(K key)` | O(log n) | O(n) | `structures/BST.java` |
| `min()`, `max()` | O(log n) | O(n) | `structures/BST.java` |
| `rangeKeys(K from, K to)` | O(log n + k) | O(n) | `structures/BST.java` |
| `inOrder(DynamicArray<K>)`, `printInOrder()` | O(n) | O(n) | `structures/BST.java` |
| `size()` | O(1) | O(1) | `structures/BST.java` |

Space: O(n) nodes plus O(h) recursion depth: O(log n) average, O(n) worst.

### LLRB

| Operation | Average | Worst case | Source |
| --- | --- | --- | --- |
| `put(K key, V value)` | O(log n) | O(log n) | `structures/LLRB.java` |
| `search(K key)` | O(log n) | O(log n) | `structures/LLRB.java` |
| `contains(K key)` | O(log n) | O(log n) | `structures/LLRB.java` |
| `min()`, `max()` | O(log n) | O(log n) | `structures/LLRB.java` |
| `inOrderKeys(K[] result)` | O(n) | O(n) | `structures/LLRB.java` |
| `rangeKeys(K low, K high, K[] result)` | O(log n + k) | O(log n + k) | `structures/LLRB.java` |
| `size()` | O(1) | O(1) | `structures/LLRB.java` |

Space: O(n) nodes, each caching its subtree size, plus O(log n) recursion depth.

### MinHeap

| Operation | Average | Worst case | Source |
| --- | --- | --- | --- |
| `insert(T value)` | O(log n) amortised | O(n) on the resize copy | `structures/MinHeap.java` |
| `deleteMin()` | O(log n) amortised | O(n) on the shrink copy | `structures/MinHeap.java` |
| `peekMin()` | O(1) | O(1) | `structures/MinHeap.java` |
| `isEmpty()` | O(1) | O(1) | `structures/MinHeap.java` |
| `size()` | O(1) | O(1) | `structures/MinHeap.java` |

Space: O(n). 1-indexed array, doubled when full and halved when a quarter full.

### IndexMinPQ

| Operation | Average | Worst case | Source |
| --- | --- | --- | --- |
| `insert(int index, T key)` | O(log n) | O(log n) | `structures/IndexMinPQ.java` |
| `delMin()` | O(log n) | O(log n) | `structures/IndexMinPQ.java` |
| `decreaseKey(int index, T key)` | O(log n) | O(log n) | `structures/IndexMinPQ.java` |
| `changeKey(int index, T key)` | O(log n) | O(log n) | `structures/IndexMinPQ.java` |
| `contains(int index)` | O(1) | O(1) | `structures/IndexMinPQ.java` |
| `minIndex()` | O(1) | O(1) | `structures/IndexMinPQ.java` |
| `isEmpty()`, `size()` | O(1) | O(1) | `structures/IndexMinPQ.java` |

Space: O(capacity). Three arrays fixed at construction (`pq`, `qp`, `keys`); no resizing.

### UnionFind

| Operation | Average | Worst case | Source |
| --- | --- | --- | --- |
| `find(int item)` | O(α(n)) amortised | O(log n) | `structures/UnionFind.java` |
| `union(int first, int second)` | O(α(n)) amortised | O(log n) | `structures/UnionFind.java` |
| `connected(int first, int second)` | O(α(n)) amortised | O(log n) | `structures/UnionFind.java` |
| `count()` | O(1) | O(1) | `structures/UnionFind.java` |

Space: O(n). Two int arrays, `parent` and `size`.

### UndirectedWeightedGraph

| Operation | Average | Worst case | Source |
| --- | --- | --- | --- |
| `addEdge(Edge edge)` | O(1) | O(1) | `structures/UndirectedWeightedGraph.java` |
| `adj(int vertex)` | O(1) | O(1) | `structures/UndirectedWeightedGraph.java` |
| `degree(int vertex)` | O(1) | O(1) | `structures/UndirectedWeightedGraph.java` |
| `neighbors(int vertex)` | O(deg v) | O(deg v) | `structures/UndirectedWeightedGraph.java` |
| `edges()` | O(V + E) | O(V + E) | `structures/UndirectedWeightedGraph.java` |
| `vertexCount()`, `edgesCount()` | O(1) | O(1) | `structures/UndirectedWeightedGraph.java` |

Space: O(V + E). Array of `Bag<Edge>` adjacency lists; each edge is stored twice, once per endpoint.

### DirectedWeightedGraph

| Operation | Average | Worst case | Source |
| --- | --- | --- | --- |
| `addEdge(Edge edge)` | O(1) | O(1) | `structures/DirectedWeightedGraph.java` |
| `adj(int vertex)` | O(1) | O(1) | `structures/DirectedWeightedGraph.java` |
| `outDegree(int vertex)` | O(1) | O(1) | `structures/DirectedWeightedGraph.java` |
| `neighbors(int vertex)` | O(outdeg v) | O(outdeg v) | `structures/DirectedWeightedGraph.java` |
| `edges()` | O(V + E) | O(V + E) | `structures/DirectedWeightedGraph.java` |
| `vertexCount()`, `edgesCount()` | O(1) | O(1) | `structures/DirectedWeightedGraph.java` |

Space: O(V + E). Array of `Bag<Edge>` adjacency lists; each edge is stored once, at its tail.

### Edge

| Operation | Average | Worst case | Source |
| --- | --- | --- | --- |
| `from()`, `to()`, `either()`, `other(int)` | O(1) | O(1) | `structures/Edge.java` |
| `weight()` | O(1) | O(1) | `structures/Edge.java` |
| `compareTo(Edge that)` | O(1) | O(1) | `structures/Edge.java` |

Space: O(1). Three immutable fields.

## Algorithms

### InsertionSort

| Method | Best | Average | Worst | Space | Source |
| --- | --- | --- | --- | --- | --- |
| `sort(T[] values)` | O(n) | O(n²) | O(n²) | O(1) | `algorithms/InsertionSort.java` |

In place. The inner loop breaks as soon as the pair is in order, which is why already-sorted input is linear.

### MergeSort

| Method | Best | Average | Worst | Space | Source |
| --- | --- | --- | --- | --- | --- |
| `sort(T[] values)` | O(n log n) | O(n log n) | O(n log n) | O(n) | `algorithms/MergeSort.java` |

Top-down, one auxiliary array of size n allocated per call, recursion depth O(log n).

### HeapSort

| Method | Best | Average | Worst | Space | Source |
| --- | --- | --- | --- | --- | --- |
| `sort(T[] values)` | O(n log n) | O(n log n) | O(n log n) | O(n) | `algorithms/HeapSort.java` |

n inserts into a `MinHeap` followed by n `deleteMin` calls.

### DoublingRatio

| Method | Time | Space | Source |
| --- | --- | --- | --- |
| `compute(long[] timings)` | O(k) for k timings | O(k) | `algorithms/DoublingRatio.java` |
| `SortingBenchmark.main` (driver) | O(n²) overall, dominated by InsertionSort | O(n) per array | `algorithms/SortingBenchmark.java` |

`compute` only divides consecutive timings. The timed runs live in `SortingBenchmark.main` (n = 1000, 2000, 4000, 8000) and in `PerformanceAnalysisService.sortTimings`.

### BFS

| Method | Best | Average | Worst | Space | Source |
| --- | --- | --- | --- | --- | --- |
| `BFS(UndirectedWeightedGraph graph, int source)` | O(V + E) | O(V + E) | O(V + E) | O(V) | `algorithms/BFS.java` |
| `distTo(int)`, `hasPathTo(int)` | O(1) | O(1) | O(1) | O(1) | `algorithms/BFS.java` |
| `pathTo(int)` | O(V) | O(V) | O(V) | O(V) | `algorithms/BFS.java` |

`distTo` counts roads, not weight: BFS ignores edge weights. `pathTo` walks `edgeTo` back from the target, so it costs the path length.

### DFS

| Method | Best | Average | Worst | Space | Source |
| --- | --- | --- | --- | --- | --- |
| `DFS(UndirectedWeightedGraph graph, int source)` | O(V + E) | O(V + E) | O(V + E) | O(V) | `algorithms/DFS.java` |
| `visitedVertices()` | O(V) | O(V) | O(V) | O(V) | `algorithms/DFS.java` |
| `hasPathTo(int)` | O(1) | O(1) | O(1) | O(1) | `algorithms/DFS.java` |
| `pathTo(int)` | O(V) | O(V) | O(V) | O(V) | `algorithms/DFS.java` |
| `DirectedDFS(DirectedWeightedGraph graph, int source)` | O(V + E) | O(V + E) | O(V + E) | O(V) | `algorithms/DirectedDFS.java` |
| `DirectedDFS.visited(int)`, `pathTo(int)` | O(1) / O(V) | O(1) / O(V) | O(1) / O(V) | O(V) | `algorithms/DirectedDFS.java` |

Recursive: space is O(V) for `marked`, `edgeTo` and `visitedVertices`, plus recursion depth O(V) worst case (a path graph), O(log V) only on a balanced tree.

### ConnectedComponents

| Method | Best | Average | Worst | Space | Source |
| --- | --- | --- | --- | --- | --- |
| `components(UndirectedWeightedGraph graph)` | O(C·V + V + E) | O(C·V + V + E) | O(C·V + V + E) | O(V) | `algorithms/ConnectedComponents.java` |
| `count()`, `id(int)`, `connected(int, int)` | O(1) | O(1) | O(1) | O(1) | `algorithms/ConnectedComponents.java` |

One DFS per component; see the notes for why the V-sized arrays make this O(C·V + V + E) rather than O(V + E).

### Dijkstra

| Method | Best | Average | Worst | Space | Source |
| --- | --- | --- | --- | --- | --- |
| `Dijkstra(UndirectedWeightedGraph graph, int source)` | O((V + E) log V) | O((V + E) log V) | O((V + E) log V) | O(V) | `algorithms/Dijkstra.java` |
| `distTo(int)`, `hasPathTo(int)` | O(1) | O(1) | O(1) | O(1) | `algorithms/Dijkstra.java` |
| `pathTo(int)` | O(V) | O(V) | O(V) | O(V) | `algorithms/Dijkstra.java` |

The constructor first scans every adjacency list to reject negative weights (O(V + E)), then relaxes from both endpoints of every edge, so 2E relaxations, with an indexed priority queue: O(log V) per `delMin`, `insert` and `decreaseKey`. Each query in `CampusNavigationService` builds a new `Dijkstra` from the start building, so a single query is O((V + E) log V), not O(1) after a one-time precomputation.

### Kruskal

| Method | Best | Average | Worst | Space | Source |
| --- | --- | --- | --- | --- | --- |
| `Kruskal(UndirectedWeightedGraph graph)` | O(E log E) | O(E log E) | O(E log E) | O(V + E) | `algorithms/Kruskal.java` |
| `weight()`, `edges()` | O(1) | O(1) | O(1) | O(1) | `algorithms/Kruskal.java` |

E inserts and up to E `deleteMin` calls on a `MinHeap` give O(E log E); the UnionFind work is O(E α(V)) and does not change the bound. Space: the `MinHeap` holds E edges, `graph.edges()` allocates an E-element array, UnionFind holds 2V ints.

### TopologicalSort

| Method | Best | Average | Worst | Space | Source |
| --- | --- | --- | --- | --- | --- |
| `sort(DirectedWeightedGraph graph)` | O(V + E) | O(V + E) | O(V + E) | O(V) | `algorithms/TopologicalSort.java` |

Depth-first with an `onStack` array; throws `IllegalArgumentException` when a directed cycle is found. Recursion depth O(V).

### CycleDetection

| Method | Best | Average | Worst | Space | Source |
| --- | --- | --- | --- | --- | --- |
| `hasCycle(DirectedWeightedGraph graph)` | O(V + E) | O(V + E) | O(V + E) | O(V) | `algorithms/CycleDetection.java` |

Depth-first over all vertices, `onStack` marks the current recursion path. Recursion depth O(V).

## Notes: where this implementation differs from the textbook

- **Kruskal orders edges with `MinHeap`, not `MergeSort`.** The constructor copies `graph.edges()` into a `MinHeap<Edge>` and repeatedly calls `deleteMin`, so the ordering cost is O(E log E) from heap operations rather than from a comparison sort. The bound is the same; the sorting algorithm named in the design document is not what the code runs.
- **`Kruskal` throws on a disconnected graph.** It loops until `mst.size() == V - 1` and throws `IllegalArgumentException` when the heap empties first, so it returns a spanning tree and never a spanning forest. `CampusNavigationService.minimumSpanningTree` short-circuits `V <= 1` before calling it.
- **`HeapSort` is not in place.** It copies every element into a `MinHeap` and reads them back, so it costs O(n) extra space. It also builds the heap with n `insert` calls, which is O(n log n), instead of the bottom-up heapify that would build it in O(n); the total stays O(n log n).
- **`ConnectedComponents` runs a fresh `DFS` per component.** Each `DFS` constructor allocates and initialises `marked` and `edgeTo`, both sized V, plus the loop that sets every `edgeTo` entry to -1, and starts an empty `DynamicArray` that grows to the size of the component, so the initialisation is paid C times: the whole run is O(C·V + V + E). On a connected campus graph (C = 1) that collapses to O(V + E). A single traversal filling `id[]` would be O(V + E) for any C.
- **`LLRB` has no delete.** It offers `put`, `search`, `contains`, `min`, `max`, `size`, `inOrderKeys` and `rangeKeys`, and no `delete`, `deleteMin`, `floor` or `ceiling`. The comparison with `BST` and `HashTable` in `PerformanceAnalysisService.structureComparison` therefore covers insertion and search only.
- **`HashTable` resizes instead of using a fixed bucket count.** It starts at 10 buckets, doubles when `size / buckets.length >= 0.75`, and rehashes every key into the new length; the array never shrinks. Average O(1) holds because of the resize, and the worst case stays O(n) when every key lands in one bucket.
- **`BST` is unbalanced, so its worst case is real.** There is no balancing step, so keys inserted in ascending or descending order form a chain and every operation becomes O(n). `PerformanceAnalysisService.structureComparison` inserts `0..n-1` in ascending order, which means the BST timings it reports are the worst case, not the average.
- **`MergeSort` is not stable.** `merge` takes from the right half when two keys compare equal (`compareTo(...) < 0` rather than `<= 0`), so equal keys can come out in a different order. Textbook merge sort is stable.
- **`IndexMinPQ` has a fixed capacity.** The three arrays are sized from the constructor argument (`Dijkstra` passes V) and never grow; inserting an index that is already present throws, and `decreaseKey` rejects a key that is not strictly smaller.
- **`UnionFind` uses path halving, not full path compression.** `find` sets `parent[x] = parent[parent[x]]` on the way up and `union` links by subtree size, which gives O(log n) worst case per operation and O(α(n)) amortised. There is no `delete`.
- **`MinHeap` has no `decreaseKey`.** Dijkstra therefore uses `IndexMinPQ`; `MinHeap` is used only where keys are inserted once and removed in order (Kruskal's edge ordering, HeapSort).
- **"No path" has two conventions.** `BFS.pathTo` and `DFS.pathTo` return `null`, `Dijkstra.pathTo` returns an empty `int[]`. `CampusNavigationService` passes both conventions through unchanged, and `CampusNavigationView` checks for `null` and for an empty array.
- **Each undirected edge is stored twice.** `UndirectedWeightedGraph.adj(v)` returns both endpoints' copies, so BFS, DFS and Dijkstra relax 2E edges, while `edges()` returns each edge once (it keeps only the copies where `v <= w`). Kruskal therefore sees E edges.
- **The graph classes share no base class.** `DirectedWeightedGraph` and `UndirectedWeightedGraph` are independent classes over `Bag<Edge>`; there is no common `Graph` superclass in the code.
