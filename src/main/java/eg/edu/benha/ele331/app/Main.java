package eg.edu.benha.ele331.app;
import eg.edu.benha.ele331.structures.LLRB;


public class Main {
    public static void main(String[] args) {
        
        LLRB<Integer, String> tree = new LLRB<>();

        tree.put(50, "A");
        tree.put(30, "B");
        tree.put(70, "C");

        System.out.println(tree.size()); // 3

        tree.put(50, "Updated");

        System.out.println(tree.size()); // 3
        System.out.println(tree.search(50)); // Updated

        tree.put(20, "D");

        System.out.println(tree.size()); // 4
        System.out.println(tree.contains(20)); // true
        System.out.println(tree.contains(100)); // false
        
    }
}
