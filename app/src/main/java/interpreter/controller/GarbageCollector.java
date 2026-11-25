package interpreter.controller;

import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class GarbageCollector {
    private GarbageCollector() {}

    /** The addresses that occur in the RefValues of the SymTable. */
    public static Set<Integer> getAddrFromSymTable(Collection<IValue> symTableValues) {
        return symTableValues.stream()
                .filter(v -> v instanceof RefValue)
                .map(v -> ((RefValue) v).address())
                .collect(Collectors.toSet());
    }

    /** UNSAFE: keeps only the heap entries referred to directly from the SymTable. */
    public static Map<Integer, IValue> unsafeGarbageCollector(
            Set<Integer> symTableAddr,
            Map<Integer, IValue> heap
    ) {
        return heap.entrySet().stream()
                .filter(e -> symTableAddr.contains(e.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    /** All heap addresses reachable transitively starting from roots. */
    public static Set<Integer> reachableAddresses(Set<Integer> roots, Map<Integer, IValue> heap) {
        Set<Integer> reachable = new HashSet<>(roots);
        boolean changed;
        do {
            changed = false;
            Set<Integer> nextAddresses = new HashSet<>();
            for (Integer addr : reachable) {
                IValue value = heap.get(addr);
                if (value instanceof RefValue ref) {
                    int target = ref.address();
                    if (target != 0 && heap.containsKey(target) && !reachable.contains(target)) {
                        nextAddresses.add(target);
                    }
                }
            }
            if (!nextAddresses.isEmpty()) {
                reachable.addAll(nextAddresses);
                changed = true;
            }
        } while (changed);
        return reachable;
    }

    /** SAFE: keeps heap entries reachable directly from SymTable or transitively through Heap. */
    public static Map<Integer, IValue> safeGarbageCollector(
            Set<Integer> symTableAddr,
            Map<Integer, IValue> heap
    ) {
        Set<Integer> keep = reachableAddresses(symTableAddr, heap);
        return heap.entrySet().stream()
                .filter(e -> keep.contains(e.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}