package eg.edu.benha.ele331.structures;

/**
 * Data structure written from scratch; no java.util collections here.
 */

public class HashTable<K, V> {

    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
            this.next = null;
        }
    }

    private Node<K, V>[] buckets;
    private int size;

    @SuppressWarnings("unchecked")
    public HashTable() {
        buckets = (Node<K, V>[]) new Node[10];
        size = 0;
    }

    public int hash(K key) {
        return Math.floorMod(key.hashCode(), buckets.length);
    }

    // ============= put ============

    public void put(K key, V value) {
        int index = hash(key);
        Node<K, V> current = buckets[index];

        while (current != null) {
            if (current.key.equals(key)) {
                current.value = value;
                return;
            }
            current = current.next;
        }

        Node<K, V> newNode = new Node<>(key, value);
        newNode.next = buckets[index];
        buckets[index] = newNode;
        size++;

        if ((double) size / buckets.length >= 0.75) {
            resize();
        }
    }

    // ================= get ==============

    public V get(K key) {
        int index = hash(key);
        Node<K, V> current = buckets[index];

        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }

        return null;
    }

    // =================== remove ==============

    public V remove(K key) {
        int index = hash(key);
        Node<K, V> current = buckets[index];
        Node<K, V> prev = null;

        while (current != null) {
            if (current.key.equals(key)) {
                if (prev == null) {
                    buckets[index] = current.next;
                } else {
                    prev.next = current.next;
                }

                size--;
                return current.value;
            }

            prev = current;
            current = current.next;
        }

        return null;
    }

    // ================ contains ==============

    public boolean contains(K key) {
        int index = hash(key);
        Node<K, V> current = buckets[index];

        while (current != null) {
            if (current.key.equals(key)) {
                return true;
            }
            current = current.next;
        }

        return false;
    }

    // ==================== size ===============

    public int size() {
        return size;
    }

    // ========= keys ============

    public DynamicArray<K> keys() {
        DynamicArray<K> result = new DynamicArray<>();

        for (int i = 0; i < buckets.length; i++) {
            Node<K, V> current = buckets[i];

            while (current != null) {
                result.add(current.key);
                current = current.next;
            }
        }

        return result;
    }

    // ============= resize ============

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<K, V>[] oldBuckets = buckets;

        buckets = (Node<K, V>[]) new Node[oldBuckets.length * 2];

        size = 0;

        for (int i = 0; i < oldBuckets.length; i++) {
            Node<K, V> current = oldBuckets[i];

            while (current != null) {
                put(current.key, current.value);
                current = current.next;
            }
        }
    }
}
