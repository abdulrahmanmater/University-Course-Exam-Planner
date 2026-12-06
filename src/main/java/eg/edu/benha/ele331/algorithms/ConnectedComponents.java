
package eg.edu.benha.ele331.algorithms;

import eg.edu.benha.ele331.structures.UndirectedWeightedGraph;

public class ConnectedComponents {

    private boolean[] marked;
    private int[] id;
    private int count;

    public int[] components(UndirectedWeightedGraph graph) {

        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null");
        }

        int V = graph.vertexCount();

        marked = new boolean[V];
        id = new int[V];
        count = 0;

        for (int i = 0; i < V; i++) {

            if (!marked[i]) {

                DFS dfs = new DFS(graph, i);

                for (int j = 0; j < V; j++) {

                    if (dfs.hasPathTo(j)) {
                        marked[j] = true;
                        id[j] = count;
                    }
                }
                count++;
            }
        }

        return id;
    }

    public int count() {
        return count;
    }

    public int id(int vertex) {

        if (vertex < 0 || vertex >= id.length) {
            throw new IllegalArgumentException("Invalid vertex");
        }

        return id[vertex];
    }

    public boolean connected(int v, int w) {
        return id(v) == id(w);
    }
}
