package eg.edu.benha.ele331.structures;


public class IndexMinPQ<T extends Comparable<T>> {

    private final int capacity;
    private int n;

    private final int[] pq;
    private final int[] qp;
    private final T[] keys;

    public IndexMinPQ(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity cannot be negative");
        }
        this.capacity = capacity;
        this.n = 0;

        pq = new int[capacity + 1];
        qp = new int[capacity];

        keys = (T[]) new Comparable[capacity];

        for (int i = 0; i < capacity; i++) {
            qp[i] = -1;
        }
    }

   
    public boolean isEmpty() {
        return n == 0;
    }

    
    public boolean contains(int index) {
        validateIndex(index);
        return qp[index] != -1;
    }

    public int minIndex() {
        if (isEmpty()) {
            throw new IllegalStateException("Priority Queue is empty");
        }

        return pq[1];
    }

    public void insert(int index, T key) {
        validateIndex(index);

        if (contains(index)) {
            throw new IllegalArgumentException("Index already exists");
        }

        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }

        n++;

        keys[index] = key;
        pq[n] = index;
        qp[index] = n;

        swim(n);
    }

    public int delMin() {
        if (isEmpty()) {
            throw new IllegalStateException("Priority Queue is empty");
        }

        int min = pq[1];

        exchange(1, n);
        n--;

        sink(1);

        qp[min] = -1;
        keys[min] = null;
        pq[n + 1] = -1;

        return min;
    }

    public void decreaseKey(int index, T key) {
        validateIndex(index);

        if (!contains(index)) {
            throw new IllegalArgumentException("Index not found");
        }

        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }

        if (keys[index].compareTo(key) <= 0) {
            throw new IllegalArgumentException(
                "New key must be strictly smaller"
            );
        }

        keys[index] = key;

        swim(qp[index]);
    }
    
    public void changeKey(int index, T key) {
        validateIndex(index);

        if (!contains(index)) {
            throw new IllegalArgumentException("Index not found");
        }

        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null");
        }

        int comparison = key.compareTo(keys[index]);

        if (comparison == 0) {
            return;
        }

        keys[index] = key;

        if (comparison < 0) {
            swim(qp[index]);
        } else {
            sink(qp[index]);
        }
    }

    public int size(){
        return n;
    }

    private void swim(int k) {
        while (k > 1 && greater(k / 2, k)) {
            exchange(k, k / 2);
            k = k / 2;
        }
    }

    private void sink(int k) {
        while (2 * k <= n) {
            int j = 2 * k;

            if (j < n && greater(j, j + 1)) {
                j++;
            }

            if (!greater(k, j)) {
                break;
            }

            exchange(k, j);
            k = j;
        }
    }

    private boolean greater(int i, int j) {
        return keys[pq[i]].compareTo(keys[pq[j]]) > 0;
    }

    private void exchange(int i, int j) {
        int temp = pq[i];
        pq[i] = pq[j];
        pq[j] = temp;

        qp[pq[i]] = i;
        qp[pq[j]] = j;
    }

    private void validateIndex(int index) {
        if (index < 0 || index >= capacity) {
            throw new IllegalArgumentException("Invalid index");
        }
    }
    
    
}
