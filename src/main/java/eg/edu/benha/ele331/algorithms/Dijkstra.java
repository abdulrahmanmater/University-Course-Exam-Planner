
package eg.edu.benha.ele331.algorithms;

import eg.edu.benha.ele331.structures.Edge;
import eg.edu.benha.ele331.structures.IndexMinPQ;
import eg.edu.benha.ele331.structures.UndirectedWeightedGraph;

public class Dijkstra {

    private final double[] distTo;
    private final int[] previous;

    public Dijkstra(UndirectedWeightedGraph graph, int source) {

        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null");
        }

        int V = graph.vertexCount();

        validateVertex(source, V);

        distTo = new double[V];
        previous = new int[V];

        for (int v = 0; v < V; v++) {
            for (Edge edge : graph.adj(v)) {
                if (edge.weight() < 0) {
                    throw new IllegalArgumentException(
                        "Negative edge weights are not allowed"
                    );
                }
            }
        }

        for (int v = 0; v < V; v++) {
            distTo[v] = Double.POSITIVE_INFINITY;
            previous[v] = -1;
        }

        IndexMinPQ<Double> pq = new IndexMinPQ<>(V);

        distTo[source] = 0.0;
        pq.insert(source, 0.0);

        while (!pq.isEmpty()) {

            int v = pq.delMin();

            for (Edge edge : graph.adj(v)) {

                int w = edge.other(v);

                double newDistance = distTo[v] + edge.weight();

                if (newDistance < distTo[w]) {

                    distTo[w] = newDistance;
                    previous[w] = v;

                    if (pq.contains(w)) {
                        pq.decreaseKey(w, newDistance);
                    } else {
                        pq.insert(w, newDistance);
                    }
                }
            }
        }
    }

    public double distTo(int v) {
        validateVertex(v, distTo.length);
        return distTo[v];
    }

    public boolean hasPathTo(int v) {
        validateVertex(v, distTo.length);
        return distTo[v] != Double.POSITIVE_INFINITY;
    }

    public int[] pathTo(int v) {

        validateVertex(v, distTo.length);

        if (!hasPathTo(v)) {
            return new int[0];
        }

        int count = 0;

        for (int x = v; x != -1; x = previous[x]) {
            count++;
        }

        int[] path = new int[count];

        int index = count - 1;

        for (int x = v; x != -1; x = previous[x]) {
            path[index--] = x;
        }

        return path;
    }

    private void validateVertex(int v, int V) {
        if (v < 0 || v >= V) {
            throw new IllegalArgumentException("Invalid vertex: " + v);
        }
    }
}
