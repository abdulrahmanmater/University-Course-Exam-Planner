package eg.edu.benha.ele331.structures;
 
/**
 * Data structure written from scratch; no java.util collections here.
 */
public class BST<K extends Comparable<K>, V> {
 
    private static class BSTNode<K, V> {
        K key;
        V value;
        BSTNode<K, V> left;
        BSTNode<K, V> right;
 
        BSTNode(K key, V value) {
            this.key = key;
            this.value = value;
            this.left = null;
            this.right = null;
        }
    }
 
    private BSTNode<K, V> root;
    private int size;
 
    public BST() {
        this.root = null;
        this.size = 0;
    }
 
    // ---------- put ----------
 
    public void put(K key, V value) {
        root = put(root, key, value);
    }
 
    private BSTNode<K, V> put(BSTNode<K, V> current, K key, V value) {
        if (current == null) {
            size++;
            return new BSTNode<>(key, value);
        }
        int cmp = key.compareTo(current.key);
        if (cmp < 0) {
            current.left = put(current.left, key, value);
        } else if (cmp > 0) {
            current.right = put(current.right, key, value);
        } else {
            current.value = value;
        }
        return current;
    }
 
    // ---------- get ----------
 
    public V get(K key) {
        return get(root, key);
    }
 
    private V get(BSTNode<K, V> current, K key) {
        if (current == null) return null;
        int cmp = key.compareTo(current.key);
        if (cmp == 0) return current.value;
        if (cmp < 0) return get(current.left, key);
        return get(current.right, key);
    }
 
    // ---------- rangeKeys ----------
 
    public K[] rangeKeys(K from, K to) {
        DynamicArray<K> found = new DynamicArray<>();
        rangeKeys(root, from, to, found);
        K[] result = (K[]) new Comparable[found.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = found.get(i);
        }
        return result;
    }
 
    private void rangeKeys(BSTNode<K, V> current, K from, K to, DynamicArray<K> out) {
        if (current == null) return;
        if (from.compareTo(current.key) < 0) {
            rangeKeys(current.left, from, to, out);
        }
        if (from.compareTo(current.key) <= 0 && to.compareTo(current.key) >= 0) {
            out.add(current.key);
        }
        if (to.compareTo(current.key) > 0) {
            rangeKeys(current.right, from, to, out);
        }
    }
 
    // ---------- inOrder ----------
 
    public void inOrder(DynamicArray<K> output) {
        inOrder(root, output);
    }
 
    private void inOrder(BSTNode<K, V> current, DynamicArray<K> output) {
        if (current == null) return;
        inOrder(current.left, output);
        output.add(current.key);
        inOrder(current.right, output);
    }
 
    public void printInOrder() {
        printInOrder(root);
    }
 
    private void printInOrder(BSTNode<K, V> current) {
        if (current == null) return;
        printInOrder(current.left);
        System.out.println(current.value);
        printInOrder(current.right);
    }
 
    // ---------- size ----------
 
    public int size() {
        return size;
    }
 
    // ---------- delete ----------
 
    public void delete(K key) {
        root = delete(root, key);
    }
 
    private BSTNode<K, V> delete(BSTNode<K, V> current, K key) {
        if (current == null) return null;
 
        int cmp = key.compareTo(current.key);
        if (cmp < 0) {
            current.left = delete(current.left, key);
        } else if (cmp > 0) {
            current.right = delete(current.right, key);
        } else {
            if (current.left == null) {
                size--;
                return current.right;
            } else if (current.right == null) {
                size--;
                return current.left;
            }
 
            BSTNode<K, V> temp = min(current.right);
            current.key = temp.key;
            current.value = temp.value;
            current.right = delete(current.right, temp.key);
        }
        return current;
    }
 
    // ---------- min / max ----------
 
    private BSTNode<K, V> min(BSTNode<K, V> current) {
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }
 
    public K min() {
        if (root == null) return null;
        return min(root).key;
    }
 
    private BSTNode<K, V> max(BSTNode<K, V> current) {
        while (current.right != null) {
            current = current.right;
        }
        return current;
    }
 
    public K max() {
        if (root == null) return null;
        return max(root).key;
    }
}
 