package eg.edu.benha.ele331.structures;

public class Edge implements Comparable<Edge> {

    private final int from;
    private final int to;
    private final double weight;

    public Edge(int from, int to, double weight) {
        if (from < 0) {
            throw new IllegalArgumentException("Vertex 'from' must be a non-negative integer");
        }
        if (to < 0) {
            throw new IllegalArgumentException("Vertex 'to' must be a non-negative integer");
        }
        if (Double.isNaN(weight) || Double.isInfinite(weight)) {
            throw new IllegalArgumentException("Weight must be a valid finite number");
        }

        this.from = from;
        this.to = to;
        this.weight = weight;
    }

    public int from() {
        return from;
    }

    public int to() {
        return to;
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
        if (that == null) {
            throw new IllegalArgumentException("Can't compare to a null edge");
        }
        return Double.compare(this.weight, that.weight);
    }
}