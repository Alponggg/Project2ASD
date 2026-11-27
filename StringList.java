public class StringList {
    public static class Node {
        public String data;
        public Node next;

        public Node(String data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    public StringList() {
        head = null;
        tail = null;
        size = 0;
    }

    public void add(String data) {
        if (contains(data)) return; // Mencegah duplikasi data
        Node newNode = new Node(data);
        if (head == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    public boolean contains(String data) {
        Node current = head;
        while (current != null) {
            if (current.data.equalsIgnoreCase(data)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    public int size() {
        return size;
    }

    public Node getHead() {
        return head;
    }
}