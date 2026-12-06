package interpreter.model.adt;

import interpreter.exceptions.ADTException;

import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> dictionary = new HashMap<>();

    @Override
    public boolean isDefined(K key) {
        return dictionary.containsKey(key);
    }

    @Override
    public V lookup(K key) throws ADTException {
        if (!dictionary.containsKey(key)) {
            throw new ADTException("key does not exist: " + key);
        }

        return dictionary.get(key);
    }

    @Override
    public void put(K key, V value) {
        dictionary.put(key, value);
    }

    @Override
    public void update(K key, V value) throws ADTException {
        if (!dictionary.containsKey(key)) {
            throw new ADTException("key does not exist: " + key);
        }

        dictionary.put(key, value);
    }

    @Override 
    public void remove(K key) throws ADTException {
        if (!dictionary.containsKey(key)){
            throw new ADTException("key does not exist: " + key);
        }
        dictionary.remove(key);
    }

    @Override 
    public IDictionary<K, V> copy() {
        MyDictionary<K, V> copy = new MyDictionary<>();
        for (Map.Entry<K, V> entry : dictionary.entrySet()) {
            copy.put(entry.getKey(), entry.getValue());
        }
        return copy;
    }
    
    @Override
    public Map<K, V> toMap() {
        return new HashMap<>(dictionary);
    }

    @Override
    public String toString() {
        return dictionary.toString();
    }
}