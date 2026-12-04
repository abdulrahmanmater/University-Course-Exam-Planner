package eg.edu.benha.ele331.algorithms;

/**
 * Static algorithm over our structures; no JavaFX, no file access.
 */
public class InsertionSort {

    public static <T extends Comparable<T>> void exch(T[] arr, int i, int j) {
        T temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
    public static <T extends Comparable<T>> void sort(T[] values) {
        for (int i = 1; i < values.length; i++) {
            for (int j = i; j > 0; j--) {
                if (values[j].compareTo(values[j - 1]) < 0) {
                    exch(values, j, j - 1);
                }
                else break;
            }
        }
    }
}