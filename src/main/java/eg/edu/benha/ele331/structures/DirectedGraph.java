package eg.edu.benha.ele331.structures;

/**
 * Data structure written from scratch; no java.util collections here.
 */
public class DirectedGraph {

    private final int V;
    private final Node[] adj;
    private final Node[] reverseAdj;
    private final int[] outDegree;
    private final int[] inDegree;

    private static class Node {
        int vertex;
        Node next;

        Node(int vertex, Node next) {
            this.vertex = vertex;
            this.next = next;
        }
    }

    public DirectedGraph(int vertexCount) {
        if (vertexCount < 0) {
            throw new IllegalArgumentException("Number of vertices must be non-negative");
        }
        this.V = vertexCount;
        this.adj = new Node[V];
        this.reverseAdj = new Node[V];
        this.outDegree = new int[V];
        this.inDegree = new int[V];
    }

    public void addEdge(int from, int to) {
        validateVertex(from);
        validateVertex(to);
        adj[from] = new Node(to, adj[from]);
        outDegree[from]++;

        reverseAdj[to] = new Node(from, reverseAdj[to]);
        inDegree[to]++;
    }

    public int[] neighbors(int vertex) {
        validateVertex(vertex);
        int[] result = new int[outDegree[vertex]];
        int i = 0;
        for (Node curr = adj[vertex]; curr != null; curr = curr.next) {
            result[i++] = curr.vertex;
        }
        return result;
    }

    public int[] reverseNeighbors(int vertex) {
        validateVertex(vertex);
        int[] result = new int[inDegree[vertex]];
        int i = 0;
        for (Node curr = reverseAdj[vertex]; curr != null; curr = curr.next) {
            result[i++] = curr.vertex;
        }
        return result;
    }

    public int vertexCount() {
        return V;
    }

    private void validateVertex(int v) {
        if (v < 0 || v >= V) {
            throw new IllegalArgumentException("Vertex " + v + " is not between 0 and " + (V - 1));
        }
    }
}