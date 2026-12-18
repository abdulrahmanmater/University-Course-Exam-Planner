package eg.edu.benha.ele331.services;

import java.util.Random;

import eg.edu.benha.ele331.algorithms.InsertionSort;
import eg.edu.benha.ele331.algorithms.MergeSort;
import eg.edu.benha.ele331.algorithms.HeapSort;
import eg.edu.benha.ele331.algorithms.DoublingRatio;

import eg.edu.benha.ele331.structures.BST;
import eg.edu.benha.ele331.structures.HashTable;
import eg.edu.benha.ele331.structures.LLRB;

public class PerformanceAnalysisService {

    public long[] sortTimings(int n) {

        if (n <= 0) {
            throw new IllegalArgumentException("n must be positive");
        }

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

        if (timings == null) {
            throw new IllegalArgumentException("Timings cannot be null");
        }

        return DoublingRatio.compute(timings);
    }

    public String[] structureComparison(int n) {

        if (n <= 0) {
            throw new IllegalArgumentException("n must be positive");
        }

        BST<Integer, Integer> bst = new BST<>();
        LLRB<Integer, Integer> llrb = new LLRB<>();
        HashTable<Integer, Integer> hashTable = new HashTable<>();

        long start = System.nanoTime();

        for (int i = 0; i < n; i++) {
            bst.put(i, i);
        }

        long bstInsertTime = System.nanoTime() - start;

        start = System.nanoTime();

        for (int i = 0; i < n; i++) {
            llrb.put(i, i);
        }

        long llrbInsertTime = System.nanoTime() - start;

        start = System.nanoTime();

        for (int i = 0; i < n; i++) {
            hashTable.put(i, i);
        }

        long hashInsertTime = System.nanoTime() - start;

        start = System.nanoTime();

        for (int i = 0; i < n; i++) {
            bst.get(i);
        }

        long bstSearchTime = System.nanoTime() - start;

        start = System.nanoTime();

        for (int i = 0; i < n; i++) {
            llrb.search(i);
        }

        long llrbSearchTime = System.nanoTime() - start;

        start = System.nanoTime();

        for (int i = 0; i < n; i++) {
            hashTable.get(i);
        }

        long hashSearchTime = System.nanoTime() - start;

        return new String[] {
            "BST Insertion: " + bstInsertTime + " ns",
            "LLRB Insertion: " + llrbInsertTime + " ns",
            "HashTable Insertion: " + hashInsertTime + " ns",
            "BST Search: " + bstSearchTime + " ns",
            "LLRB Search: " + llrbSearchTime + " ns",
            "HashTable Search: " + hashSearchTime + " ns"
        };
    }
}
