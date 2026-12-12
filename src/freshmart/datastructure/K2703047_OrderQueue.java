package freshmart.datastructure;

import freshmart.model.K2703047_Order;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Custom First-In, First-Out (FIFO) queue data structure designed specifically
 * for dispatching and processing FreshMart grocery delivery orders.
 * Employs linked-node mechanics to achieve O(1) enqueue and dequeue time complexity.
 *
 * @author Student ID: 2703047
 */
public class K2703047_OrderQueue implements Serializable {
    private static final long serialVersionUID = 1L;

    private static class QueueNode implements Serializable {
        private static final long serialVersionUID = 1L;
        K2703047_Order order;
        QueueNode next;

        QueueNode(K2703047_Order order) {
            this.order = order;
            this.next = null;
        }
    }

    private QueueNode front;
    private QueueNode rear;
    private int count;

    public K2703047_OrderQueue() {
        this.front = null;
        this.rear = null;
        this.count = 0;
    }

    /**
     * Enqueues an order to the back of the queue in O(1) time.
     *
     * @param order the order to be enqueued
     */
    public synchronized void enqueue(K2703047_Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Cannot enqueue null order");
        }
        QueueNode newNode = new QueueNode(order);
        if (rear == null) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        count++;
    }

    /**
     * Dequeues the order from the front of the queue in O(1) time.
     *
     * @return the front order
     * @throws NoSuchElementException if queue is empty
     */
    public synchronized K2703047_Order dequeue() {
        if (isEmpty()) {
            throw new NoSuchElementException("Order queue is empty");
        }
        K2703047_Order order = front.order;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        count--;
        return order;
    }

    /**
     * Inspects the front order without removing it.
     */
    public synchronized K2703047_Order peek() {
        if (isEmpty()) {
            return null;
        }
        return front.order;
    }

    public synchronized boolean isEmpty() {
        return front == null;
    }

    public synchronized int size() {
        return count;
    }

    /**
     * Returns a snapshot list of all orders currently queued in FIFO order.
     */
    public synchronized List<K2703047_Order> toList() {
        List<K2703047_Order> list = new ArrayList<>(count);
        QueueNode current = front;
        while (current != null) {
            list.add(current.order);
            current = current.next;
        }
        return list;
    }

    public synchronized void clear() {
        front = null;
        rear = null;
        count = 0;
    }
}
