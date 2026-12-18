
package eg.edu.benha.ele331.algorithms;

import eg.edu.benha.ele331.structures.UndirectedWeightedGraph;
import eg.edu.benha.ele331.structures.Edge;
import eg.edu.benha.ele331.structures.Queue;

public class BFS {

    private final boolean[] marked;
    private final int[] edgeTo;
    private final int[] distTo;

    public BFS(
            UndirectedWeightedGraph graph, int source) {

        if (source < 0 || source >= graph.vertexCount()) {
            throw new IllegalArgumentException("Invalid source");
        }

        int V = graph.vertexCount();

        marked = new boolean[V];
        edgeTo = new int[V];
        distTo = new int[V];

        for (int v = 0; v < V; v++) {
            edgeTo[v] = -1;
            distTo[v] = -1;
        }

        bfs(graph, source);
    }

    private void bfs(UndirectedWeightedGraph graph, int source) {

       Queue<Integer> queue = new Queue<>();

       marked[source] = true;
       distTo[source] = 0;

       queue.enqueue(source);

       while (!queue.isEmpty()) {

           int v = queue.dequeue();

           for (Edge edge : graph.adj(v)) {

               int w = edge.other(v);

               if (!marked[w]) {

                   marked[w] = true;

                   edgeTo[w] = v;
                   distTo[w] = distTo[v] + 1;

                   queue.enqueue(w);
               }
           }
       }
   }

    public boolean hasPathTo(int vertex) {
        validate(vertex);
        return marked[vertex];
    }

    public int distTo(int vertex) {
        validate(vertex);
        return distTo[vertex];
    }

    public int[] pathTo(int vertex) {

        validate(vertex);

        if (!hasPathTo(vertex)) {
            return null;
        }

        int length = distTo[vertex] + 1;
        int[] path = new int[length];

        int current = vertex;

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
}
