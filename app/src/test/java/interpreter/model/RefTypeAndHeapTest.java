package interpreter.model;

import interpreter.exceptions.ADTException;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RefTypeAndHeapTest {

    @Test
    void refTypeDefaultValueAndRecursiveEquals() {
        RefType refInt = new RefType(new IntType());
        RefType anotherRefInt = new RefType(new IntType());
        RefType refRefInt1 = new RefType(refInt);
        RefType refRefInt2 = new RefType(anotherRefInt);
        RefType refBool = new RefType(new BoolType());

        assertEquals(new RefValue(0, new IntType()), refInt.defaultValue());
        assertEquals(refInt, anotherRefInt);
        assertEquals(refRefInt1, refRefInt2);
        assertNotEquals(refInt, refRefInt1);
        assertNotEquals(refInt, refBool);
    }

    @Test
    void heapAllocatesSequentialAddressesAndChecksMembership() throws ADTException {
        IHeap heap = new MyHeap();

        int a1 = heap.allocate(new IntValue(20));
        int a2 = heap.allocate(new RefValue(1, new IntType()));
        int a3 = heap.allocate(new IntValue(30));

        assertEquals(1, a1);
        assertEquals(2, a2);
        assertEquals(3, a3);

        assertTrue(heap.isDefined(1));
        assertTrue(heap.isDefined(2));
        assertTrue(heap.isDefined(3));
        assertFalse(heap.isDefined(0));
        assertFalse(heap.isDefined(99));

        assertEquals(new IntValue(20), heap.get(1));
        assertEquals(new RefValue(1, new IntType()), heap.get(2));
        assertEquals(new IntValue(30), heap.get(3));
    }

    @Test
    void heapUpdateModifiesExistingAddress() throws ADTException {
        IHeap heap = new MyHeap();
        int addr = heap.allocate(new IntValue(10));

        heap.update(addr, new IntValue(42));

        assertEquals(new IntValue(42), heap.get(addr));
        assertEquals(Map.of(addr, new IntValue(42)), heap.getContent());
    }

    @Test
    void heapGetAndUpdateMissingAddressThrowADTException() {
        IHeap heap = new MyHeap();

        assertThrows(ADTException.class, () -> heap.get(1));
        assertThrows(ADTException.class, () -> heap.update(1, new IntValue(5)));
    }
}