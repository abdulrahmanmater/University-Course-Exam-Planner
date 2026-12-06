package eg.edu.benha.ele331.structures;

public class Edge implements Comparable<Edge> {

    private final int from;
    private final int to;
    private final double weight;

    public Edge(int from, int to, double weight) {
        this.from = from;
        this.to = to;
        this.weight = weight;
    }

    public int either() {
        return from;
    }

    public int other(int vertex) {
        if (vertex == from) return to;
        else if (vertex == to) return from;
        else throw new IllegalArgumentException("Inconsistent edge");
    }

    public double weight() {
        return weight;
    }

    @Override
    public int compareTo(Edge that) {
        return Double.compare(this.weight, that.weight);
    }
}