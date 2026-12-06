package eg.edu.benha.ele331.structures;
public class Queue<T> {

    private Node first;
    private Node last;
    private int N = 0;

    private class Node {
        T item;
        Node next;
    }

    public void enqueue(T value) {
        Node oldlast = last;
        last = new Node();
        last.item = value;
        last.next = null;
        if (isEmpty()) first = last;
        else oldlast.next = last;
        N++;
    }

    public T dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty");
        }
        T item = first.item;
        first = first.next;
        if (isEmpty()) last = null;
        N--;
        return item;
    }

    public T peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty");
        }
        return first.item;
    }

    public boolean isEmpty() {
        return first == null;
    }

    public int size() {
        return N;
    }
}
