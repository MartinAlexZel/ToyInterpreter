package interpreter.model.adt;

import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ThreadSafeAdtTest {

    @Test
    void concurrentAllocationsProduceDistinctAddresses() throws Exception {
        IHeap heap = new MyHeap();
        int totalAllocations = 500;
        ExecutorService pool = Executors.newFixedThreadPool(8);

        try {
            List<Callable<Integer>> tasks = new ArrayList<>();
            for (int i = 0; i < totalAllocations; i++) {
                final int val = i;
                tasks.add(() -> heap.allocate(new IntValue(val)));
            }

            Set<Integer> addresses = new HashSet<>();
            for (Future<Integer> future : pool.invokeAll(tasks)) {
                addresses.add(future.get());
            }

            assertEquals(totalAllocations, addresses.size());
            assertEquals(totalAllocations, heap.getContent().size());
        } finally {
            pool.shutdownNow();
        }
    }
}