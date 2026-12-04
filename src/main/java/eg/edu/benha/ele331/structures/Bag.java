
package eg.edu.benha.ele331.structures;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class Bag<T> implements Iterable<T> {

    private Node<T> first;
    private int n;

    private static class Node<T> {
        T item;
        Node<T> next;
    }

    public Bag() {
        first = null;
        n = 0;
    }

    public void add(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }

        Node<T> oldFirst = first;

        first = new Node<>();
        first.item = item;
        first.next = oldFirst;

        n++;
    }

    public boolean isEmpty() {
        return n == 0;
    }

    public int size() {
        return n;
    }

    @Override
    public Iterator<T> iterator() {
        return new BagIterator();
    }

    private class BagIterator implements Iterator<T> {

        private Node<T> current = first;

        @Override
        public boolean hasNext() {
            return current != null;
        }

        @Override
        public T next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }

            T item = current.item;
            current = current.next;

            return item;
        }
    }
}
