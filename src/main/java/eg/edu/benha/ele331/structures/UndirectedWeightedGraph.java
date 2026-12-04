package eg.edu.benha.ele331.structures;


public class UndirectedWeightedGraph {
    
    private int numberOfEdges;
    private final int numberOfVertices;
    private Bag<Edge>[] adj;
    

    public UndirectedWeightedGraph(int numberOfVertices) {
        
        if (numberOfVertices < 0){
            throw new IllegalArgumentException("Number of vertices cannot be negative");
        }
        
        this.numberOfVertices = numberOfVertices;
        this.numberOfEdges = 0;
        
        adj = new Bag[numberOfVertices];
        
        for (int i = 0; i < numberOfVertices; i++){
            adj[i] = new Bag<>();
        }
    }

    public void addEdge(Edge edge) {
    
        if (edge == null) {
            throw new IllegalArgumentException("Edge cannot be null");
        }
        int v = edge.either();
        int w = edge.other(v);
        
        validate(v);
        validate(w);
        
        adj[w].add(edge);
        if (v != w){
            adj[v].add(edge);
        }
        
        numberOfEdges++;
    }
    
    public Edge[] edges() {

        Edge[] allEdges = new Edge[numberOfEdges];
        int i = 0;

        for (int v = 0; v < numberOfVertices; v++) {
            for (Edge edge : adj[v]) {

                int w = edge.other(v);
                
                if (v <= w) {
                    
                    allEdges[i++] = edge;
                }
            }
        }

        return allEdges;
    }


    public DynamicArray<Integer> neighbors(int vertex) {

        validate(vertex);

        DynamicArray<Integer> neighbors = new DynamicArray<>();

        for (Edge edge : adj[vertex]) {

            int w = edge.other(vertex);

            if (vertex == w) {
                continue;
            }

            neighbors.add(w);
        }

        return neighbors;
    }
    
    public Iterable<Edge> adj(int vertex) {
        validate(vertex);
        return adj[vertex];
    }


    public int vertexCount() {
        return numberOfVertices;
    }
    public int edgesCount() {
        return numberOfEdges;
    }

    public int degree(int vertex) {
        validate(vertex);
        return adj[vertex].size();
    }

    private void validate(int v) {
        if (v < 0 || v >= numberOfVertices) {
            throw new IllegalArgumentException("Index out of bounds");
        }
    }
    

}
