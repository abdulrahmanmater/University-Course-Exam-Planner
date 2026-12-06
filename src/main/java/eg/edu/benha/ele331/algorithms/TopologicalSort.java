package eg.edu.benha.ele331.algorithms;

import eg.edu.benha.ele331.structures.DirectedGraph;
import eg.edu.benha.ele331.structures.Stack;

/**
 * Static algorithm over our structures; no JavaFX, no file access.
 */
public class TopologicalSort {

    public static int[] sort(DirectedGraph graph) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null");
        }

        int V = graph.vertexCount();
        boolean[] marked = new boolean[V];
        boolean[] onStack = new boolean[V];
        Stack<Integer> reversePostorder = new Stack<>();

        for (int v = 0; v < V; v++) {
            if (!marked[v]) {
                dfs(graph, v, marked, onStack, reversePostorder);
            }
        }

        int[] order = new int[V];
        for (int i = 0; i < V; i++) {
            order[i] = reversePostorder.pop();
        }
        return order;
    }

    private static void dfs(DirectedGraph graph, int v, boolean[] marked,
                            boolean[] onStack, Stack<Integer> reversePostorder) {
        onStack[v] = true;
        marked[v] = true;

        for (int w : graph.neighbors(v)) {
            if (onStack[w]) {
                throw new IllegalArgumentException("Graph contains a directed cycle; topological sort is impossible.");
            }
            if (!marked[w]) {
                dfs(graph, w, marked, onStack, reversePostorder);
            }
        }

        onStack[v] = false;
        reversePostorder.push(v);
    }
}