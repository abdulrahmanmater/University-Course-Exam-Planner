package eg.edu.benha.ele331.algorithms;
import eg.edu.benha.ele331.structures.MinHeap;

/**
 * Static algorithm over our structures; no JavaFX, no file access.
 */
public class HeapSort {

    public static <T extends Comparable<T>> void sort(T[] values) {
        MinHeap<T> heap = new MinHeap<>(values.length);
        for (T value : values) {
            heap.insert(value);
        }
    
        for (int i = 0; i < values.length; i++) {
            values[i] = heap.deleteMin();
        }
    }
}
