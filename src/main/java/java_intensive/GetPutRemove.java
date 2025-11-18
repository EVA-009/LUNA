package java_intensive;

import java.util.Objects;

public class GetPutRemove<K, V> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final double DEFAULT_LOAD_FACTOR = 0.75;

    private final double loadFactor;
    private Entry<K, V>[] carTest;
    private int size;
    private int threshold;

    static class Entry<K, V> {
        final int hash;
        final K key;
        V value;
        Entry<K, V> next;

        Entry(int hash, K key, V value, Entry<K, V> next) {
            this.hash = hash;
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    public GetPutRemove() {
        this(DEFAULT_CAPACITY, DEFAULT_LOAD_FACTOR);
    }

    public GetPutRemove(int initialCapacity) {
        this(initialCapacity, DEFAULT_LOAD_FACTOR);
    }

    @SuppressWarnings("unchecked")
    public GetPutRemove(int initialCapacity, double loadFactor) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("Illegal initial capacity: " + initialCapacity);
        }

        if (loadFactor <= 0 || Double.isNaN(loadFactor)) {
            throw new IllegalArgumentException("Illegal load factor: " + loadFactor);
        }

        int capacity = carTestSizeFor(initialCapacity);

        this.loadFactor = loadFactor;
        this.carTest = new Entry[capacity];
        this.threshold = (int)(capacity * loadFactor);
    }

    private int carTestSizeFor(int cap) {
        int n = cap - 1;
        n |= n >>> 1;
        n |= n >>> 2;
        n |= n >>> 4;
        n |= n >>> 8;
        n |= n >>> 16;
        return (n < 0) ? 1 : (n >= 1 << 30) ? 1 << 30 : n + 1;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;

        for (Entry<K, V> e : carTest) {
            for (; e != null; e = e.next) {
                if (!first) {
                    sb.append(", ");
                }
                sb.append(e.key).append("=").append(e.value);
                first = false;
            }
        }

        sb.append("}");
        return sb.toString();
    }

    private int hash(Object key) {
        if (key == null) return 0;
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    private int indexFor(int hash) {
        return hash & (carTest.length - 1);
    }

    public V put(K key, V value) {
        int hash = hash(key);
        int i = indexFor(hash);
        Entry<K, V> head = carTest[i];

        for (Entry<K, V> e = head; e != null; e = e.next) {
            if (e.hash == hash && Objects.equals(e.key, key)) {
                V oldValue = e.value;
                e.value = value;
                return oldValue;
            }
        }

        carTest[i] = new Entry<>(hash, key, value, head);
        size++;

        if (size > threshold) {
            resize();
        }

        return null;
    }

    public V get(Object key) {
        int hash = hash(key);
        int i = indexFor(hash);

        for (Entry<K, V> e = carTest[i]; e != null; e = e.next) {
            if (e.hash == hash && Objects.equals(e.key, key)) {
                return e.value;
            }
        }
        return null;
    }

    public V remove(Object key) {
        int hash = hash(key);
        int i = indexFor(hash);

        Entry<K, V> prev = null;
        Entry<K, V> curr = carTest[i];

        while (curr != null) {
            if (curr.hash == hash && Objects.equals(curr.key, key)) {
                if (prev == null) {
                    carTest[i] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                size--;
                return curr.value;
            }

            prev = curr;
            curr = curr.next;
        }

        return null;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Entry<K, V>[] oldCarTest = carTest;
        int newCapacity = oldCarTest.length * 2;

        Entry<K, V>[] newCarTest = new Entry[newCapacity];
        carTest = newCarTest;
        threshold = (int)(newCapacity * loadFactor);

        for (Entry<K, V> head : oldCarTest) {
            while (head != null) {
                Entry<K, V> next = head.next;

                int i = head.hash & (newCapacity - 1);
                head.next = newCarTest[i];
                newCarTest[i] = head;

                head = next;
            }
        }
    }

    public int size() {
        return size;
    }

    public static void main(String[] args) {
        GetPutRemove<String, String> map = new GetPutRemove<>();

        map.put("Car1", "TIGO 8");
        map.put("Car2", "OMODA");
        map.put("Car3", "CHANGAN");
        map.put("Car4", "TANK");

        System.out.println("Map: " + map);

        System.out.println("Car2 = " + map.get("Car2"));

        map.remove("Car3");

        System.out.println("After remove(Car3): " + map);
    }
}
