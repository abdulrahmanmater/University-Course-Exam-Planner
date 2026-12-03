package eg.edu.benha.ele331.app;
import eg.edu.benha.ele331.structures.IndexMinPQ;
import eg.edu.benha.ele331.structures.LLRB;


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

        IndexMinPQ<Integer> pq = new IndexMinPQ<>(10);

        pq.insert(5, 20);
        pq.insert(2, 10);
        pq.insert(8, 30);
        pq.insert(4, 15);

        System.out.println(pq.minIndex()); // 2

        pq.decreaseKey(8, 5);

        System.out.println(pq.minIndex()); // 8

        System.out.println(pq.contains(5)); // true
        System.out.println(pq.isEmpty());   // false

        System.out.println(pq.delMin()); // 8
        System.out.println(pq.delMin()); // 2
        System.out.println(pq.delMin()); // 4
        System.out.println(pq.delMin()); // 5

        System.out.println(pq.isEmpty()); // true
    }

    
}
