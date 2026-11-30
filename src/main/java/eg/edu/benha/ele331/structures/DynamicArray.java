package eg.edu.benha.ele331.structures;

/**
 * Data structure written from scratch; no java.util collections here.
 */
public class DynamicArray<T> {
    int size = 0;
    T[] array;

    public DynamicArray() {
        array = (T[]) new Object[10]; // Initial capacity
    }

    public void add(T value) {
        if (size == array.length) {
            T[] newArray = (T[]) new Object[array.length * 2];
            for (int i = 0; i < size; i++) {
                newArray[i] = array[i];
            }
            array = newArray;
        }
        array[size] = value;
        size++;
    }

    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index out of bounds: " + index);
        }
        return array[index];
    }

    public T remove(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index out of bounds: " + index);
        }
        T removedValue = array[index];
        for (int i = index; i < size - 1; i++) {
            array[i] = array[i + 1];
        }
        array[size - 1] = null;
        size--;
        return removedValue;
    }

    public int size() {
        return size;
    }
}
