package eg.edu.benha.ele331.algorithms;

import eg.edu.benha.ele331.structures.DirectedWeightedGraph;
import eg.edu.benha.ele331.structures.Edge;
import eg.edu.benha.ele331.structures.Stack;

public class TopologicalSort {

    public static int[] sort(DirectedWeightedGraph graph) {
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

    private static void dfs(DirectedWeightedGraph graph, int v, boolean[] marked,
                            boolean[] onStack, Stack<Integer> reversePostorder) {
        onStack[v] = true;
        marked[v] = true;

        for (Edge edge : graph.adj(v)) {
            int w = edge.to();

            if (!marked[w]) {
                dfs(graph, w, marked, onStack, reversePostorder);
            } else if (onStack[w]) {
                throw new IllegalArgumentException("Graph contains a directed cycle; topological sort is impossible.");
            }
        }

        onStack[v] = false;
        reversePostorder.push(v);
    }
}