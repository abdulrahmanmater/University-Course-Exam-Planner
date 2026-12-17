package eg.edu.benha.ele331.algorithms;

import eg.edu.benha.ele331.structures.DirectedWeightedGraph;
import eg.edu.benha.ele331.structures.Edge;

public class DirectedDFS {

    private final boolean[] marked;
    private final int[] edgeTo;
    private final int source;

    public DirectedDFS(DirectedWeightedGraph graph, int source) {

        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null");
        }

        validateSource(graph, source);

        this.source = source;

        int V = graph.vertexCount();

        marked = new boolean[V];
        edgeTo = new int[V];

        for (int v = 0; v < V; v++) {
            edgeTo[v] = -1;
        }

        dfs(graph, source);
    }

    private void dfs(DirectedWeightedGraph graph, int v) {

        marked[v] = true;

        for (Edge edge : graph.adj(v)) {

            int w = edge.to();

            if (!marked[w]) {

                edgeTo[w] = v;

                dfs(graph, w);
            }
        }
    }

    public boolean visited(int vertex) {
        validate(vertex);
        return marked[vertex];
    }

    public boolean hasPathTo(int vertex) {
        validate(vertex);
        return marked[vertex];
    }

    public int[] pathTo(int vertex) {

        validate(vertex);

        if (!hasPathTo(vertex)) {
            return null;
        }

        int length = 1;
        int current = vertex;

        while (current != source) {
            length++;
            current = edgeTo[current];
        }

        int[] path = new int[length];

        current = vertex;

        for (int i = length - 1; i >= 0; i--) {
            path[i] = current;
            current = edgeTo[current];
        }

        return path;
    }

    private void validate(int vertex) {

        if (vertex < 0 || vertex >= marked.length) {
            throw new IllegalArgumentException("Invalid vertex");
        }
    }

    private void validateSource(DirectedWeightedGraph graph, int source) {

        if (source < 0 || source >= graph.vertexCount()) {
            throw new IllegalArgumentException("Invalid source");
        }
    }
}