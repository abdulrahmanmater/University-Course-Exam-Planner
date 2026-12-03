package eg.edu.benha.ele331.structures;


public class UnionFind {

    
    private final int[] parent;
    private final int[] size;
    private int count;
    
    public UnionFind(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Number of elements cannot be negative");
        }
        parent = new int[n];
        size = new int[n];
        count = n;
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }
    }

    public int find(int item) {
        validate(item);
        
        while (item != parent[item]) {
            parent[item] = parent[parent[item]];
            item = parent[item];
        }

    return item;
    }

    public void union(int first, int second) {
        validate(first);
        validate(second);

        int firstRoot = find(first);
        int secondRoot = find(second);
        
        if (firstRoot == secondRoot) return;
        
        if (size[firstRoot] > size[secondRoot]){
            parent[secondRoot] = firstRoot;
            size[firstRoot] += size[secondRoot];
        }
        else{
            parent[firstRoot] = secondRoot;
            size[secondRoot] += size[firstRoot];
        }
        
        count --;
    }
    
    public int count() {
        return count;
    }

    public boolean connected(int first, int second) {
        validate(first);
        validate(second);
        return find(first) == find(second);
    }
    
    private void validate(int p) {
        if (p < 0 || p >= parent.length) {
            throw new IllegalArgumentException("Index out of bounds");
        }
    }
}
