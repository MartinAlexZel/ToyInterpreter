package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.*;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ForkStmtTest {

    @Test
    void nonForkStatementsReturnOptionalEmpty() throws MyException {
        PrgState state = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new FileTable(), new MyHeap(), new NopStmt());

        assertEquals(Optional.empty(), new NopStmt().execute(state));
        assertEquals(Optional.empty(), new VarDeclStmt("x", new IntType()).execute(state));
        assertEquals(Optional.empty(), new AssignStmt("x", new ValueExp(new IntValue(5))).execute(state));
        assertEquals(Optional.empty(), new PrintStmt(new ValueExp(new IntValue(5))).execute(state));
        assertEquals(Optional.empty(), new CompStmt(new NopStmt(), new NopStmt()).execute(state));
    }

    @Test
    void forkCreatesIndependentChildWithSharedStructures() throws MyException {
        PrgState parent = new PrgState(new MyStack<>(), new MyDictionary<>(), new MyList<>(), new FileTable(), new MyHeap(), new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);
        new AssignStmt("v", new ValueExp(new IntValue(10))).execute(parent);

        IStmt childBody = new AssignStmt("v", new ValueExp(new IntValue(99)));
        Optional<PrgState> result = new ForkStmt(childBody).execute(parent);

        assertTrue(result.isPresent());
        PrgState child = result.get();

        // Distinct id and non-empty stack with childBody
        assertNotEquals(parent.getId(), child.getId());
        assertTrue(child.isNotCompleted());

        // Shared structures are the exact same instances
        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getFileTable(), child.getFileTable());
        assertSame(parent.getOut(), child.getOut());

        // SymTable is a copy, not the same reference
        assertNotSame(parent.getSymTable(), child.getSymTable());
        assertEquals(new IntValue(10), child.getSymTable().lookup("v"));

        // Modifying variable in child does not affect parent
        child.oneStep();
        assertEquals(new IntValue(99), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(10), parent.getSymTable().lookup("v"));
    }
}