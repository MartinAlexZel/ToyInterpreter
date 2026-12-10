package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.*;
import interpreter.model.exp.ValueExp;
import interpreter.model.stmt.AssignStmt;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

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
    void oneStepOnEmptyStackThrows() {
        PrgState state = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new FileTable(), new MyHeap(), Examples.EX1);
        try {
            state.getExeStack().pop();
        } catch (Exception ignored) {}

        var ex = assertThrows(StatementException.class, state::oneStep);
        assertEquals("program state stack is empty", ex.getMessage());
    }

    @Test
    void removeCompletedPrgKeepsOnlyRunningStates(@TempDir Path tempDir) {
        PrgState running = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new FileTable(), new MyHeap(), new NopStmt());
        PrgState completed = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new FileTable(), new MyHeap(), new NopStmt());
        try {
            completed.getExeStack().pop();
        } catch (Exception ignored) {}

        Controller ctr = new Controller(new Repository(running, tempDir.resolve("log.txt").toString()), false);
        List<PrgState> filtered = ctr.removeCompletedPrg(new ArrayList<>(List.of(running, completed)));

        assertEquals(1, filtered.size());
        assertSame(running, filtered.getFirst());
    }

    @Test
    void example11ExecutesConcurrentlyAndProducesExpectedState(@TempDir Path tempDir) throws MyException, InterruptedException {
        PrgState mainState = run(Examples.EX11, tempDir);

        // Main SymTable: v -> 10, a -> (1, int)
        assertEquals(new IntValue(10), mainState.getSymTable().lookup("v"));
        assertEquals(new RefValue(1, new IntType()), mainState.getSymTable().lookup("a"));

        // Heap: 1 -> 30
        assertEquals(new IntValue(30), mainState.getHeap().get(1));

        // Out contains {10, 30, 32, 30} regardless of thread interleaving order
        List<IValue> out = mainState.getOut().getList();
        assertEquals(4, out.size());
        assertEquals(2, out.stream().filter(v -> v.equals(new IntValue(30))).count());
        assertTrue(out.contains(new IntValue(10)));
        assertTrue(out.contains(new IntValue(32)));
    }

    @Test
    void garbageCollectorKeepsLocationReachableOnlyFromChildThread(@TempDir Path tempDir) throws MyException, InterruptedException {
        // Ref int a; new(a, 22); fork(wH(a, 30); nop); a = defaultRef
        // After parent drops 'a', the child still references address 1, so GC must keep it during child's steps
        IStmt program = new interpreter.model.stmt.CompStmt(
                new VarDeclStmt("a", new RefType(new IntType())),
                new interpreter.model.stmt.CompStmt(
                        new NewStmt("a", new ValueExp(new IntValue(22))),
                        new interpreter.model.stmt.CompStmt(
                                new ForkStmt(new interpreter.model.stmt.CompStmt(
                                        new interpreter.model.stmt.WriteHeapStmt("a", new ValueExp(new IntValue(30))),
                                        new NopStmt()
                                )),
                                new AssignStmt("a", new ValueExp(new RefValue(0, new IntType())))
                        )
                )
        );

        PrgState mainState = run(program, tempDir);
        assertEquals(new IntValue(30), mainState.getHeap().get(1));
    }
}