package eg.edu.benha.ele331.structures;

public class MinHeap<T extends Comparable<T>> {

    private T[] pq;
    private int N;

    @SuppressWarnings("unchecked")
    public MinHeap() {
        pq = (T[]) new Comparable[2];
        N = 0;
    }

    @SuppressWarnings("unchecked")
    public MinHeap(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity cannot be negative");
        }
        pq = (T[]) new Comparable[capacity + 1];
        N = 0;
    }

    public void insert(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Value cannot be null");
        }
        if (N == pq.length - 1) {
            resize(2 * pq.length);
        }
        pq[++N] = value;
        swim(N);
    }

    public T deleteMin() {
        if (isEmpty()) {
            throw new IllegalStateException("Heap is empty");
        }
        T min = pq[1];
        exch(1, N--);
        sink(1);
        pq[N + 1] = null;
        if (N > 0 && N == (pq.length - 1) / 4) {
            resize(pq.length / 2);
        }
        return min;
    }

    public T peekMin() {
        if (isEmpty()) {
            throw new IllegalStateException("Heap is empty");
        }
        return pq[1];
    }

    public boolean isEmpty() {
        return N == 0;
    }

    public int size() {
        return N;
    }

    private void swim(int k) {
        while (k > 1 && greater(k / 2, k)) {
            exch(k, k / 2);
            k = k / 2;
        }
    }

    private void sink(int k) {
        while (2 * k <= N) {
            int j = 2 * k;
            if (j < N && greater(j, j + 1)) j++;
            if (!greater(k, j)) break;
            exch(k, j);
            k = j;
        }
    }

    private boolean greater(int i, int j) {
        return pq[i].compareTo(pq[j]) > 0;
    }

    private void exch(int i, int j) {
        T t = pq[i];
        pq[i] = pq[j];
        pq[j] = t;
    }

    @SuppressWarnings("unchecked")
    private void resize(int capacity) {
        T[] copy = (T[]) new Comparable[capacity];
        for (int i = 1; i <= N; i++) {
            copy[i] = pq[i];
        }
        pq = copy;
    }
}