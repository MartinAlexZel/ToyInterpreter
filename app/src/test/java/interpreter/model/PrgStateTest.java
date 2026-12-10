package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.adt.*;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest {

    @Test
    void testPrgStateInitializationAndDistinctIds() {
        NopStmt program = new NopStmt();
        PrgState state1 = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new FileTable(), new MyHeap(), program);
        PrgState state2 = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new FileTable(), new MyHeap(), program);

        assertNotNull(state1.getExeStack());
        assertNotNull(state1.getSymTable());
        assertNotNull(state1.getOut());
        assertEquals(program, state1.getOriginalProgram());

        assertNotEquals(state1.getId(), state2.getId());
        assertTrue(state1.isNotCompleted());
    }

    @Test
    void testIsNotCompletedAndOneStepOnEmptyStackThrows() throws MyException {
        PrgState state = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new FileTable(), new MyHeap(), new NopStmt());
        assertTrue(state.isNotCompleted());

        assertTrue(state.oneStep().isEmpty());
        assertFalse(state.isNotCompleted());

        var ex = assertThrows(StatementException.class, state::oneStep);
        assertEquals("program state stack is empty", ex.getMessage());
    }
}