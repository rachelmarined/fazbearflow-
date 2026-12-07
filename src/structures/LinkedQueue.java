package structures;

public class LinkedQueue<T> {

    private static class Node<T> {
        final T value;
        Node<T> next;
        Node(T value) { this.value = value; }
    }

    private Node<T> head, tail;
    private int size;

    public void enqueue(T value) {
        Node<T> n = new Node<>(value);
        if (tail == null) { head = tail = n; }
        else { tail.next = n; tail = n; }
        size++;
    }

    public T dequeue() {
        if (head == null) return null;
        T v = head.value;
        head = head.next;
        if (head == null) tail = null;
        size--;
        return v;
    }

    public T peek() { return head == null ? null : head.value; }

    public boolean isEmpty() { return head == null; }

    public int size() { return size; }

    public void clear() { head = tail = null; size = 0; }
}
