package structures;

import java.util.ArrayList;
import java.util.List;

public class LinkedStack<T> {

    private static class Node<T> {
        final T value;
        final Node<T> next;
        Node(T value, Node<T> next) { this.value = value; this.next = next; }
    }

    private Node<T> top;
    private int size;
    private final int limit;

    public LinkedStack() { this(0); }

    public LinkedStack(int limit) { this.limit = limit; }

    public void push(T value) {
        top = new Node<>(value, top);
        size++;
        if (limit > 0 && size > limit) dropBottom();
    }

    public T pop() {
        if (top == null) return null;
        T v = top.value;
        top = top.next;
        size--;
        return v;
    }

    public T peek() { return top == null ? null : top.value; }

    public boolean isEmpty() { return top == null; }

    public int size() { return size; }

    public void clear() { top = null; size = 0; }

    private void dropBottom() {
        if (top == null || top.next == null) return;
        List<T> items = new ArrayList<>();
        for (Node<T> n = top; n != null; n = n.next) items.add(n.value);
        items.remove(items.size() - 1);
        top = null; size = 0;
        for (int i = items.size() - 1; i >= 0; i--) { top = new Node<>(items.get(i), top); size++; }
    }
}
