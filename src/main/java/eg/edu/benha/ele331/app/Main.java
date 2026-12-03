package eg.edu.benha.ele331.app;
import eg.edu.benha.ele331.structures.IndexMinPQ;
import eg.edu.benha.ele331.structures.LLRB;
import eg.edu.benha.ele331.structures.UnionFind;


public class Main {
    public static void main(String[] args) {
        
//        LLRB<Integer, String> tree = new LLRB<>();
//
//        tree.put(50, "A");
//        tree.put(30, "B");
//        tree.put(70, "C");
//
//        System.out.println(tree.size()); // 3
//
//        tree.put(50, "Updated");
//
//        System.out.println(tree.size()); // 3
//        System.out.println(tree.search(50)); // Updated
//
//        tree.put(20, "D");
//
//        System.out.println(tree.size()); // 4
//        System.out.println(tree.contains(20)); // true
//        System.out.println(tree.contains(100)); // false
//        

//        IndexMinPQ<Integer> pq = new IndexMinPQ<>(10);
//
//        pq.insert(5, 20);
//        pq.insert(2, 10);
//        pq.insert(8, 30);
//        pq.insert(4, 15);
//
//        System.out.println(pq.minIndex()); // 2
//
//        pq.decreaseKey(8, 5);
//
//        System.out.println(pq.minIndex()); // 8
//
//        System.out.println(pq.contains(5)); // true
//        System.out.println(pq.isEmpty());   // false
//
//        System.out.println(pq.delMin()); // 8
//        System.out.println(pq.delMin()); // 2
//        System.out.println(pq.delMin()); // 4
//        System.out.println(pq.delMin()); // 5
//
//        System.out.println(pq.isEmpty()); // true

//        UnionFind uf = new UnionFind(6);
//
//        System.out.println("Initial count: " + uf.count()); // 6
//
//        // First unions
//        uf.union(0, 1);
//        uf.union(2, 3);
//        uf.union(0, 2);
//
//        System.out.println("Count after unions: " + uf.count()); // 3
//
//        // Connected tests
//        System.out.println("0 and 3 connected: " + uf.connected(0, 3)); // true
//        System.out.println("0 and 4 connected: " + uf.connected(0, 4)); // false
//
//        // Union using a non-root element
//        uf.union(1, 4);
//
//        System.out.println("1 and 4 connected: " + uf.connected(1, 4)); // true
//        System.out.println("0 and 4 connected: " + uf.connected(0, 4)); // true
//        System.out.println("Count: " + uf.count()); // 2
//
//        // Repeated union
//        uf.union(0, 4);
//
//        System.out.println("Count after repeated union: " + uf.count()); // 2
//
//        // Final union
//        uf.union(4, 5);
//
//        System.out.println("All connected: " + uf.connected(0, 5)); // true
//        System.out.println("Final count: " + uf.count()); // 1
//
//        // Find tests
//        System.out.println("Root of 5: " + uf.find(5));
//        System.out.println("Root of 2: " + uf.find(2));
//
//        // Invalid index test
//        try {
//            uf.find(10);
//        } catch (IllegalArgumentException e) {
//            System.out.println("Invalid index handled correctly!");
//        }
    }

    
}
