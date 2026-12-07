
package eg.edu.benha.ele331.algorithms;

import eg.edu.benha.ele331.structures.Bag;
import eg.edu.benha.ele331.structures.Edge;
import eg.edu.benha.ele331.structures.MinHeap;
import eg.edu.benha.ele331.structures.UndirectedWeightedGraph;
import eg.edu.benha.ele331.structures.UnionFind;

public class Kruskal implements MST {

    private final Bag<Edge> mst = new Bag<>();
    private double totalWeight;

    public Kruskal(UndirectedWeightedGraph graph) {

        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null");
        }

        int E = graph.edgesCount();
        int V = graph.vertexCount();

        MinHeap<Edge> pq = new MinHeap<>(E);
        UnionFind uf = new UnionFind(V);

        Edge[] edges = graph.edges();

        for (int i = 0; i < E; i++) {
            pq.insert(edges[i]);
        }

        while (mst.size() < V - 1) {

            if (pq.isEmpty()) {
                throw new IllegalArgumentException(
                    "Graph must be connected to have an MST"
                );
            }

            Edge e = pq.deleteMin();

            int v = e.either();
            int w = e.other(v);

            if (uf.find(v) == uf.find(w)) {
                continue;
            }

            uf.union(v, w);
            mst.add(e);
            totalWeight += e.weight();
        }
    }

    @Override
    public double weight() {
        return totalWeight;
    }

    @Override
    public Iterable<Edge> edges() {
        return mst;
    }
}
