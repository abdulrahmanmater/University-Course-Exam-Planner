
package eg.edu.benha.ele331.services;

import java.util.Random;

import eg.edu.benha.ele331.algorithms.InsertionSort;
import eg.edu.benha.ele331.algorithms.MergeSort;
import eg.edu.benha.ele331.algorithms.HeapSort;
import eg.edu.benha.ele331.algorithms.DoublingRatio;

import eg.edu.benha.ele331.structures.BST;
import eg.edu.benha.ele331.structures.HashTable;

public class PerformanceAnalysisService {

    public long[] sortTimings(int n) {

        Integer[] original = new Integer[n];

        Random random = new Random();

        for (int i = 0; i < n; i++) {
            original[i] = random.nextInt(100000);
        }

        Integer[] insertionArray = original.clone();
        Integer[] mergeArray = original.clone();
        Integer[] heapArray = original.clone();

        long[] timings = new long[3];

        long start = System.nanoTime();
        InsertionSort.sort(insertionArray);
        timings[0] = System.nanoTime() - start;

        start = System.nanoTime();
        MergeSort.sort(mergeArray);
        timings[1] = System.nanoTime() - start;

        start = System.nanoTime();
        HeapSort.sort(heapArray);
        timings[2] = System.nanoTime() - start;

        return timings;
    }

    public double[] doublingRatios(long[] timings) {
        return DoublingRatio.compute(timings);
    }

    public String[] structureComparison(int n) {

        BST<Integer, Integer> bst = new BST<>();
        HashTable<Integer, Integer> hashTable = new HashTable<>();

        Random random = new Random();

        Integer[] keys = new Integer[n];

        for (int i = 0; i < n; i++) {
            keys[i] = random.nextInt(100000);
        }

        long start = System.nanoTime();

        for (int i = 0; i < n; i++) {
            bst.put(keys[i], keys[i]);
        }

        long bstInsertTime = System.nanoTime() - start;

        start = System.nanoTime();

        for (int i = 0; i < n; i++) {
            hashTable.put(keys[i], keys[i]);
        }

        long hashInsertTime = System.nanoTime() - start;

        start = System.nanoTime();

        for (int i = 0; i < n; i++) {
            bst.get(keys[i]);
        }

        long bstSearchTime = System.nanoTime() - start;

        start = System.nanoTime();

        for (int i = 0; i < n; i++) {
            hashTable.get(keys[i]);
        }

        long hashSearchTime = System.nanoTime() - start;

        return new String[] {
                "BST Insertion: " + bstInsertTime + " ns",
                "HashTable Insertion: " + hashInsertTime + " ns",
                "BST Search: " + bstSearchTime + " ns",
                "HashTable Search: " + hashSearchTime + " ns"
        };
    }
}
