// Each bucket uses the class MyLinkedList for separate chaining.
public class MyHashMap<K, V> implements MyMap<K, V> {
    private static final int DEFAULT_INITIAL_CAPACITY = 2;
    private static final int MAXIMUM_CAPACITY = 1 << 30;
    private static final float DEFAULT_MAX_LOAD_FACTOR = 0.75f;
    private int capacity;
    private float loadFactorThreshold;
    private int size = 0;
    private MyLinkedList<MyMap.Entry<K, V>>[] table;

    //PRE: none
    //POST: creates an empty map with the default capacity and load factor
    public MyHashMap() {
        this(DEFAULT_INITIAL_CAPACITY, DEFAULT_MAX_LOAD_FACTOR);
    }

    //PRE: initialCapacity is positive
    //POST: creates an empty map with a power-of-two capacity
    public MyHashMap(int initialCapacity) {
        this(initialCapacity, DEFAULT_MAX_LOAD_FACTOR);
    }

    //PRE: capacity is positive and load factor is positive and finite
    //POST: creates an empty bucket table, or rejects invalid arguments
    @SuppressWarnings("unchecked")
    public MyHashMap(int initialCapacity, float loadFactorThreshold) {
        if (initialCapacity <= 0 || !Float.isFinite(loadFactorThreshold)
                || loadFactorThreshold <= 0)
            throw new IllegalArgumentException("Invalid capacity or load factor.");
        capacity = trimToPowerOf2(Math.min(initialCapacity, MAXIMUM_CAPACITY));
        this.loadFactorThreshold = loadFactorThreshold;
        table = (MyLinkedList<MyMap.Entry<K, V>>[]) new MyLinkedList<?>[capacity];
    }

    //PRE: none
    //POST: removes every entry; size becomes zero
    @Override
    public void clear() {
        for (int i = 0; i < capacity; i++) table[i] = null;
        size = 0;
    }

    //PRE: accepts a key, including null
    //POST: returns whether the key has an entry, even when its value is null
    @Override
    public boolean containsKey(K key) {
        MyLinkedList<Entry<K, V>> bucket = table[hash(key == null ? 0 : key.hashCode())];
        if (bucket != null) {
            for (Entry<K, V> entry : bucket)
                if (java.util.Objects.equals(entry.getKey(), key)) return true;
        }
        return false;
    }

    //PRE: accepts a value, including null
    //POST: checks every bucket and returns whether the value is present
    @Override
    public boolean containsValue(V value) {
        for (int i = 0; i < capacity; i++) {
            if (table[i] != null) {
                for (Entry<K, V> entry : table[i])
                    if (java.util.Objects.equals(entry.getValue(), value)) return true;
            }
        }
        return false;
    }

    //PRE: none
    //POST: returns a snapshot set containing every current entry
    @Override
    public java.util.Set<MyMap.Entry<K, V>> entrySet() {
        java.util.Set<MyMap.Entry<K, V>> set = new java.util.HashSet<>();
        for (int i = 0; i < capacity; i++) {
            if (table[i] != null) {
                for (Entry<K, V> entry : table[i]) set.add(entry);
            }
        }
        return set;
    }

    //PRE: accepts a key, including null
    //POST: returns its associated value, or null if absent
    @Override
    public V get(K key) {
        MyLinkedList<Entry<K, V>> bucket = table[hash(key == null ? 0 : key.hashCode())];
        if (bucket != null) {
            for (Entry<K, V> entry : bucket)
                if (java.util.Objects.equals(entry.getKey(), key)) return entry.getValue();
        }
        return null;
    }

    //PRE: none
    //POST: returns true when the map has no entries
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    //PRE: none
    //POST: returns a snapshot set containing every current key
    @Override
    public java.util.Set<K> keySet() {
        java.util.Set<K> set = new java.util.HashSet<>();
        for (int i = 0; i < capacity; i++) {
            if (table[i] != null) {
                for (Entry<K, V> entry : table[i]) set.add(entry.getKey());
            }
        }
        return set;
    }

    //PRE: accepts a key and value
    //POST: inserts or replaces the value; returns the old value, or null if new
    @Override
    public V put(K key, V value) {
        int bucketIndex = hash(key == null ? 0 : key.hashCode());
        MyLinkedList<Entry<K, V>> bucket = table[bucketIndex];
        if (bucket != null) {
            for (Entry<K, V> entry : bucket) {
                if (java.util.Objects.equals(entry.getKey(), key)) {
                    V oldValue = entry.getValue();
                    entry.value = value;
                    return oldValue;
                }
            }
        }
        if (size >= capacity * loadFactorThreshold) {
            if (capacity == MAXIMUM_CAPACITY)
                throw new IllegalStateException("Exceeding maximum capacity.");
            rehash();
            bucketIndex = hash(key == null ? 0 : key.hashCode());
        }
        if (table[bucketIndex] == null) table[bucketIndex] = new MyLinkedList<>();
        // Add to an existing bucket too so collisions never discard an entry.
        table[bucketIndex].add(new MyMap.Entry<>(key, value));
        size++;
        return null;
    }

    //PRE: accepts a key
    //POST: removes its entry if found; leaves other entries and collisions intact
    @Override
    public void remove(K key) {
        int bucketIndex = hash(key == null ? 0 : key.hashCode());
        MyLinkedList<Entry<K, V>> bucket = table[bucketIndex];
        if (bucket == null) return;
        for (Entry<K, V> entry : bucket) {
            if (java.util.Objects.equals(entry.getKey(), key)) {
                bucket.remove(entry);
                size--;
                if (bucket.isEmpty()) table[bucketIndex] = null;
                return;
            }
        }
    }

    //PRE: none
    //POST: returns the number of distinct keys
    @Override
    public int size() {
        return size;
    }

    //PRE: capacity is a power of two
    //POST: returns a valid bucket index for the given hash code
    private int hash(int hashCode) {
        return supplementalHash(hashCode) & (capacity - 1);
    }

    //PRE: accepts any integer hash code
    //POST: mixes the bits to distribute entries across buckets
    private static int supplementalHash(int h) {
        h ^= (h >>> 20) ^ (h >>> 12);
        return h ^ (h >>> 7) ^ (h >>> 4);
    }

    //PRE: 1 <= initialCapacity <= MAXIMUM_CAPACITY
    //POST: returns the smallest power of two at least initialCapacity
    private int trimToPowerOf2(int initialCapacity) {
        int result = 1;
        while (result < initialCapacity) result <<= 1;
        return result;
    }

    //PRE: capacity can be doubled
    //POST: doubles the bucket table and restores every existing key/value
    @SuppressWarnings("unchecked")
    private void rehash() {
        java.util.Set<Entry<K, V>> entries = entrySet();
        capacity <<= 1;
        table = (MyLinkedList<MyMap.Entry<K, V>>[]) new MyLinkedList<?>[capacity];
        size = 0;
        for (Entry<K, V> entry : entries) put(entry.getKey(), entry.getValue());
    }

    //PRE: none
    //POST: returns a snapshot set of the map's values (equal values occur once)
    @Override
    public java.util.Set<V> values() {
        java.util.Set<V> set = new java.util.HashSet<>();
        for (int i = 0; i < capacity; i++) {
            if (table[i] != null) {
                for (Entry<K, V> entry : table[i]) set.add(entry.getValue());
            }
        }
        return set;
    }

    //PRE: none
    //POST: returns a readable string of all entries
    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("[");
        boolean first = true;
        for (Entry<K, V> entry : entrySet()) {
            if (!first) result.append(", ");
            result.append(entry);
            first = false;
        }
        return result.append("]").toString();
    }
}
