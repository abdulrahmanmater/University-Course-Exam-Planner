
package eg.edu.benha.ele331.algorithms;

import java.util.Random;
import java.util.Arrays;

public class SortingBenchmark {

    public static void main(String[] args) {
        int N = 1000;
        int[] sizes = {N, 2 * N, 4 * N, 8 * N};

        long[] insertionTimes = new long[sizes.length];
        long[] mergeTimes = new long[sizes.length];
        long[] heapTimes = new long[sizes.length];

        Random random = new Random();

        System.out.println("Sorting Benchmark Results");
        System.out.println("=========================");

        for (int index = 0; index < sizes.length; index++) {

            int size = sizes[index];

            Integer[] original = new Integer[size];

            for (int i = 0; i < size; i++) {
                original[i] = random.nextInt(100000);
            }

            Integer[] insertionArray = original.clone();
            Integer[] mergeArray = original.clone();
            Integer[] heapArray = original.clone();

            long start = System.nanoTime();
            InsertionSort.sort(insertionArray);
            long end = System.nanoTime();
            long insertionTime = end - start;

            start = System.nanoTime();
            MergeSort.sort(mergeArray);
            end = System.nanoTime();
            long mergeTime = end - start;

            start = System.nanoTime();
            HeapSort.sort(heapArray);
            end = System.nanoTime();
            long heapTime = end - start;

            insertionTimes[index] = insertionTime;
            mergeTimes[index] = mergeTime;
            heapTimes[index] = heapTime;

            System.out.println("\nInput size: " + size);
            System.out.println("Insertion Sort: " + insertionTime + " ns");
            System.out.println("Merge Sort: " + mergeTime + " ns");
            System.out.println("Heap Sort: " + heapTime + " ns");
        }

        // Calculate doubling ratios
        double[] insertionRatios = DoublingRatio.compute(insertionTimes);
        double[] mergeRatios = DoublingRatio.compute(mergeTimes);
        double[] heapRatios = DoublingRatio.compute(heapTimes);

        // Print doubling ratios
        System.out.println("\nDoubling Ratios:");

        System.out.println("InsertionSort: " +
                Arrays.toString(insertionRatios));

        System.out.println("MergeSort: " +
                Arrays.toString(mergeRatios));

        System.out.println("HeapSort: " +
                Arrays.toString(heapRatios));
    }
}
