package freshmart.datastructure;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Custom generic singly-linked list data structure built from scratch.
 * Demonstrates manual memory reference management, traversal algorithms,
 * node linking, and the Iterable interface for LO2 data structure requirements.
 *
 * @param <E> the type of elements held in this list
 * @author Student ID: 2703047
 */
public class K2703047_CustomLinkedList<E> implements Iterable<E>, Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Inner node representation.
     */
    private static class Node<E> implements Serializable {
        private static final long serialVersionUID = 1L;
        E data;
        Node<E> next;

        Node(E data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node<E> head;
    private Node<E> tail;
    private int size;

    public K2703047_CustomLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    /**
     * Appends an element to the end of the list in O(1) time.
     */
    public synchronized void add(E element) {
        Node<E> newNode = new Node<>(element);
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    /**
     * Inserts an element at the beginning of the list in O(1) time.
     */
    public synchronized void addFirst(E element) {
        Node<E> newNode = new Node<>(element);
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            newNode.next = head;
            head = newNode;
        }
        size++;
    }

    /**
     * Retrieves element at specified zero-based index in O(n) time.
     */
    public synchronized E get(int index) {
        checkElementIndex(index);
        Node<E> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.data;
    }

    /**
     * Removes the first occurrence of the specified element.
     */
    public synchronized boolean remove(E element) {
        if (head == null) return false;

        if ((element == null && head.data == null) || (element != null && element.equals(head.data))) {
            head = head.next;
            if (head == null) {
                tail = null;
            }
            size--;
            return true;
        }

        Node<E> current = head;
        while (current.next != null) {
            if ((element == null && current.next.data == null) ||
                (element != null && element.equals(current.next.data))) {
                if (current.next == tail) {
                    tail = current;
                }
                current.next = current.next.next;
                size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /**
     * Removes and returns the head element in O(1) time.
     */
    public synchronized E removeFirst() {
        if (head == null) {
            throw new NoSuchElementException("Cannot remove from empty linked list");
        }
        E data = head.data;
        head = head.next;
        if (head == null) {
            tail = null;
        }
        size--;
        return data;
    }

    public synchronized int size() {
        return size;
    }

    public synchronized boolean isEmpty() {
        return size == 0;
    }

    public synchronized void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    public synchronized List<E> toList() {
        List<E> list = new ArrayList<>(size);
        Node<E> current = head;
        while (current != null) {
            list.add(current.data);
            current = current.next;
        }
        return list;
    }

    private void checkElementIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public E next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                E data = current.data;
                current = current.next;
                return data;
            }
        };
    }
}
