package eg.edu.benha.ele331.structures;

public class LLRB<K extends Comparable<K>, V> {
    
    private static final boolean RED = true;
    private static final boolean BLACK = false;
    
    private Node<K, V> root = null;

    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> left, right;
        boolean color;
        int size;

        Node(K key, V value, boolean color, int size) {
            this.key = key;
            this.value = value;
            this.color = color;
            this.size = size;
        }
    }

    public void put(K key, V value) {
        if (key == null || value == null) {
            throw new IllegalArgumentException();
        }
        root = put(root, key, value);
        root.color = BLACK;
    }
    
    private Node<K, V> put(Node<K, V> h, K key, V value){
        
        if (h == null) return new Node<>(key, value, RED, 1);
        int com = key.compareTo(h.key);
        if (com < 0){
            h.left = put(h.left, key, value);
        }
        else if (com > 0){
            h.right = put(h.right, key, value);
        }
        else{
            h.value = value; 
        }
        if (isRed(h.right) && !isRed(h.left)) {
            h = rotateLeft(h);
        }
        if (isRed(h.left) && isRed(h.left.left)) {
            h = rotateRight(h);
        }
        if (isRed(h.left) && isRed(h.right)) {
            flipColors(h);
        }
        h.size = 1 + size(h.left) + size(h.right);
        return h;
    }
        
    public V search(K key) {
        if (key == null) {
            throw new IllegalArgumentException();
        }
        Node<K, V> x = root;
        while (x != null) {
            int cmp = key.compareTo(x.key);
            if (cmp < 0) {
                x = x.left;
            } else if (cmp > 0) {
                x = x.right;
            } else {
                return x.value;
            }
        }
        return null;
    }

    public boolean contains(K key) {
        return search(key) != null;
    }

    public int size() {
        return size(root);
    }
    private int size(Node<K, V> x) {
        if (x == null) return 0;
        return x.size;
    }
    
    public K min() {
        if (root == null) {
            throw new IllegalStateException("Tree is empty");
        }

        Node<K, V> x = root;

        while (x.left != null) {
            x = x.left;
        }

        return x.key;
    }
    
    public K max() {
        if (root == null) {
            throw new IllegalStateException("Tree is empty");
        }

        Node<K, V> x = root;

        while (x.right != null) {
            x = x.right;
        }

        return x.key;
    }
    
    public int inOrderKeys(K[] result) {
        if (result == null || result.length < size()) {
            throw new IllegalArgumentException("Invalid result array");
        }

        return inOrderKeys(root, result, 0);
    }

    private int inOrderKeys(Node<K, V> x, K[] result, int index) {
        if (x == null) {
            return index;
        }

        index = inOrderKeys(x.left, result, index);

        result[index++] = x.key;

        index = inOrderKeys(x.right, result, index);

        return index;
    }
    
    public int rangeKeys(K low, K high, K[] result) {

        if (low == null || high == null || result == null) {
            throw new IllegalArgumentException();
        }

        if (low.compareTo(high) > 0) {
            throw new IllegalArgumentException("Invalid range");
        }

        if (result.length < size()) {
            throw new IllegalArgumentException("Result array is too small");
        }

        return rangeKeys(root, low, high, result, 0);
    }

    private int rangeKeys(
            Node<K, V> x,
            K low,
            K high,
            K[] result,
            int index) {

        if (x == null) {
            return index;
        }

        int cmpLow = low.compareTo(x.key);
        int cmpHigh = high.compareTo(x.key);

        if (cmpLow < 0) {
            index = rangeKeys(x.left, low, high, result, index);
        }

        if (cmpLow <= 0 && cmpHigh >= 0) {
            result[index++] = x.key;
        }

        if (cmpHigh > 0) {
            index = rangeKeys(x.right, low, high, result, index);
        }

        return index;
    }
    
    private boolean isRed(Node<K, V> node) {
        if (node == null) return false;
        return node.color == RED;
    }
    
    private void flipColors(Node<K, V> h) {
        h.color = !h.color;
        h.left.color = !h.left.color;
        h.right.color = !h.right.color;
    }
    
    private Node<K, V> rotateLeft(Node<K, V> h) {
        Node<K, V> x = h.right;
        h.right = x.left;
        x.left = h;
        x.color = h.color;
        h.color = RED;
        x.size = h.size;
        h.size = 1 + size(h.left) + size(h.right);
        return x;
    }

    private Node<K, V> rotateRight(Node<K, V> h) {
        Node<K, V> x = h.left;
        h.left = x.right;
        x.right = h;
        x.color = h.color;
        h.color = RED;
        x.size = h.size;
        h.size = 1 + size(h.left) + size(h.right);
        return x;
    }    
}

