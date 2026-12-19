package eg.edu.benha.ele331.structures;

public class DynamicArray<T> {

    private int size = 0;
    private T[] array;

    @SuppressWarnings("unchecked")
    public DynamicArray() {
        array = (T[]) new Object[10];
    }

    @SuppressWarnings("unchecked")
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

    @SuppressWarnings("unchecked")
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

        if (array.length > 10 && size == array.length / 4) {
            int newCapacity = Math.max(10, array.length / 2);
            T[] newArray = (T[]) new Object[newCapacity];

            for (int i = 0; i < size; i++) {
                newArray[i] = array[i];
            }

            array = newArray;
        }

        return removedValue;
    }

    public int size() {
        return size;
    }
}