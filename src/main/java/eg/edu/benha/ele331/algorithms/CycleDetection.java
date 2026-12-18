package eg.edu.benha.ele331.algorithms;

import eg.edu.benha.ele331.structures.DirectedWeightedGraph;
import eg.edu.benha.ele331.structures.Edge;

/**
 * Static algorithm over our structures; no JavaFX, no file access.
 */
public class CycleDetection {

    public static boolean hasCycle(DirectedWeightedGraph graph) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null");
        }

        int V = graph.vertexCount();
        boolean[] marked = new boolean[V];
        boolean[] onStack = new boolean[V];

        for (int v = 0; v < V; v++) {
            if (!marked[v]) {
                if (dfs(graph, v, marked, onStack)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean dfs(DirectedWeightedGraph graph, int v, boolean[] marked, boolean[] onStack) {
        onStack[v] = true;
        marked[v] = true;

        for (Edge edge : graph.adj(v)) {
            int w = edge.to();

            if (!marked[w]) { 
                if (dfs(graph, w, marked, onStack)) {
                    return true;
                }
            } else if (onStack[w]) { //marked and on stack means cycle 
                return true;
            }
        }

        onStack[v] = false; //marked and backtracking, so we remove it from the stack
        return false;
    }
}