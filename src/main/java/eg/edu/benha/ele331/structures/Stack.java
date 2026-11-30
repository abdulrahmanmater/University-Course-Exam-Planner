package eg.edu.benha.ele331.structures;
 
/**
 * Data structure written from scratch; no java.util collections here.
 */
public class Stack<T> {
 
    private static class Node<T> {
        T data;
        Node<T> next;
 
        Node(T data) {
            this.data = data;
            this.next = null;
        }
    }
 
    private Node<T> top;
    private int size;
 
    public Stack() {
        top = null;
        size = 0;
    }
 
    public void push(T value) {
        Node<T> newNode = new Node<>(value);
        newNode.next = top;
        top = newNode;
        size++;
    }
 
    public T pop() {
        if (top == null) {
            throw new IllegalStateException("Stack is empty");
        }
        T topData = top.data;
        top = top.next;
        size--;
        return topData;
    }
 
    public T peek() {
        if (top == null) {
            throw new IllegalStateException("Stack is empty");
        }
        return top.data;
    }
 
    public boolean isEmpty() {
        return top == null;
    }
 
    public int size() {
        return size;
    }
}
 