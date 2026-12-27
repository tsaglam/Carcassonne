package carcassonne.util;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * least recently used cache based on a {@link LinkedHashMap}.
 * @author Timur Saglam
 * @param <K> the key.
 * @param <V> the value.
 */
public final class LRUHashMap<K, V> extends LinkedHashMap<K, V> {

    private static final float LOAD_FACTOR = 0.75f; // default for LinkedHashMap
    private static final int INITIAL_CAPACITY = 100;
    private static final long serialVersionUID = -7078586519346306608L;
    private final int maximumSize;

    /**
     * Creates the hash map.
     * @param maximumSize is the maximum number of entries before the least recently used entry is evicted.
     */
    public LRUHashMap(int maximumSize) {
        super(INITIAL_CAPACITY, LOAD_FACTOR, true);
        this.maximumSize = maximumSize;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > maximumSize;
    }
}
