package eg.edu.benha.ele331.algorithms;

/**
 * Static algorithm over our structures; no JavaFX, no file access.
 */
public class MergeSort {

    private static <T extends Comparable<T>> void merge(T[] values, T[] aux, int lo, int mid, int hi) {
        // copy to the aux array
        for (int k = lo; k <= hi; k++) {
            aux[k] = values[k];
        }

        int i = lo;
        int j = mid + 1;
        for (int k = lo; k <= hi; k++) {
            if (i > mid) values[k] = aux[j++];
            else if (j > hi) values[k] = aux[i++];
            else if (aux[i].compareTo(aux[j]) < 0) values[k] = aux[i++];
            else values[k] = aux[j++];
        }
    }

    private static <T extends Comparable<T>> void sort(T[] values, T[] aux, int lo, int hi) {
        if (hi <= lo) return;
        int mid = lo + (hi - lo) / 2;
        sort(values, aux, lo, mid);
        sort(values, aux, mid + 1, hi);
        merge(values, aux, lo, mid, hi);
    }

    @SuppressWarnings("unchecked")
    public static <T extends Comparable<T>> void sort(T[] values) {
        T[] aux = (T[]) new Comparable[values.length];
        sort(values, aux, 0, values.length - 1);
    }
}
