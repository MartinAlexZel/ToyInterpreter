package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.*;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {

    private PrgState run(IStmt program, Path tempDir) throws MyException, InterruptedException {
        String logFilePath = tempDir.resolve("test_log.txt").toString();

        PrgState state = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new FileTable(), new MyHeap(), program);
        new Controller(new Repository(state, logFilePath), false).allStep();
        return state;
    }

    @Test
    void example1PrintsTwo(@TempDir Path tempDir) throws MyException, InterruptedException {
        PrgState state = run(Examples.EX1, tempDir);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example2PrintsEighteen(@TempDir Path tempDir) throws MyException, InterruptedException {
        PrgState state = run(Examples.EX2, tempDir);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void example3PrintsTwo(@TempDir Path tempDir) throws MyException, InterruptedException {
        PrgState state = run(Examples.EX3, tempDir);
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void oneStepOnEmptyStackThrows(@TempDir Path tempDir) {
        PrgState state = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new FileTable(), new MyHeap(), Examples.EX1);
        try {
            state.getExeStack().pop();
        } catch (Exception ignored) {}

        var ex = assertThrows(StatementException.class, state::oneStep);
        assertEquals("program state stack is empty", ex.getMessage());
    }
}