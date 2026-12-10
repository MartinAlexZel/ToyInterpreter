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
        if (!isDefined(key)) {
            throw new ADTException("variable " + key + " is not defined");
        }
        return dictionary.get(key);
    }

    @Override
    public void put(K key, V value) {
        dictionary.put(key, value);
    }

    @Override
    public void update(K key, V value) throws ADTException {
        if (!isDefined(key)) {
            throw new ADTException("variable " + key + " is not defined for update");
        }
        dictionary.put(key, value);
    }

    @Override
    public Map<K, V> getContent() {
        return dictionary;
    }

    @Override
    public IDictionary<K, V> copy() {
        IDictionary<K, V> copyDict = new MyDictionary<>();
        for (Map.Entry<K, V> entry : dictionary.entrySet()) {
            copyDict.put(entry.getKey(), entry.getValue());
        }
        return copyDict;
    }

    @Override
    public String toString() {
        return dictionary.toString();
    }
}
