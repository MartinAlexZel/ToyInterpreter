package interpreter.model.stmt;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.*;
import interpreter.model.exp.ArithExp;
import interpreter.model.exp.ArithOp;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.RelationalOp;
import interpreter.model.exp.RelationalExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.view.Examples;
import jdk.jfr.Relational;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeapStmtTest {
    private PrgState state;

    @BeforeEach
    void setUp() throws MyException {
        state = new PrgState(new MyStack<>(),new MyDictionary<>(),
                new MyList<>(),new FileTable(),new MyHeap(), new NopStmt());
        new VarDeclStmt("v", new RefType(new IntType())).execute(state); // Ref int v

    }

    @Test
    void newAllocatesAtAddressOneAndUpdatesTheVariable() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new IntValue(20), state.getHeap().get(1));
    }

    @Test
    void newWithUndeclaredOrNonReferenceVariableThrows() {
        assertThrows(StatementException.class,
                () -> new NewStmt("missing", new ValueExp(new IntValue(1))).execute(state));

        assertThrows(StatementException.class, () -> {
            new VarDeclStmt("x", new IntType()).execute(state);
            new NewStmt("x", new ValueExp(new IntValue(1))).execute(state);
        });
    }

    @Test
    void newWithAValueOfTheWrongTypeThrows() {
        var exp = new ValueExp(new BoolValue(true));
        assertThrows(StatementException.class, () -> new NewStmt("v", exp).execute(state));
    }

    @Test
    void readHeapReadsValueAndThrowsOnInvalidCases() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        var readExp = new ReadHeapExp(new VarExp("v"));
        assertEquals(new IntValue(20), readExp.eval(state.getSymTable(), state.getHeap()));

        assertThrows(ExpressionException.class,
                () -> new ReadHeapExp(new ValueExp(new IntValue(5)))
                        .eval(state.getSymTable(), state.getHeap()));

        assertThrows(ExpressionException.class,
                () -> new ReadHeapExp(new ValueExp(new RefValue(99, new IntType())))
                        .eval(state.getSymTable(), state.getHeap()));
    }

    @Test
    void writeHeapUpdatesValueAndThrowsOnInvalidCases() throws MyException {
        new NewStmt("v", new ValueExp(new IntValue(20))).execute(state);
        new WriteHeapStmt("v", new ValueExp(new IntValue(30))).execute(state);
        assertEquals(new IntValue(30), state.getHeap().get(1));

        assertThrows(StatementException.class,
                () -> new WriteHeapStmt("v", new ValueExp(new BoolValue(false))).execute(state));

        assertThrows(StatementException.class, () -> {
            new VarDeclStmt("n", new IntType()).execute(state);
            new WriteHeapStmt("n", new ValueExp(new IntValue(1))).execute(state);
        });

        assertThrows(StatementException.class, () -> {
            state.getSymTable().update("v", new RefValue(99, new IntType()));
            new WriteHeapStmt("v", new ValueExp(new IntValue(1))).execute(state);
        });
    }

    @Test
    void whileRunsZeroOneAndMultipleTimes() throws MyException {
        new VarDeclStmt("c", new IntType()).execute(state);
        new AssignStmt("c", new ValueExp(new IntValue(0))).execute(state);

        // 0 times: condition false initially
        var zeroLoop = new WhileStmt(
                new RelationalExp(RelationalOp.LESS, new VarExp("c"), new ValueExp(new IntValue(0))),
                new AssignStmt("c", new ValueExp(new IntValue(99)))
        );
        state.getExeStack().push(zeroLoop);
        zeroLoop.execute(state);
        while(!state.getExeStack().isEmpty())
        {
            IStmt aux = state.getExeStack().pop();
            aux.execute(state);
        }
        assertTrue(state.getExeStack().isEmpty());
        assertEquals(new IntValue(0), state.getSymTable().lookup("c"));

        // 1 time: condition true once (c < 1 when c == 0)
        var oneLoop = new WhileStmt(
                new RelationalExp(RelationalOp.LESS, new VarExp("c"), new ValueExp(new IntValue(1))),
                new AssignStmt("c", new ArithExp(ArithOp.ADD, new VarExp("c"), new ValueExp(new IntValue(1))))
        );
        state.getExeStack().push(oneLoop);
        while (!state.getExeStack().isEmpty()) {
            IStmt stmt = state.getExeStack().pop();
            stmt.execute(state);
        }
        assertEquals(new IntValue(1), state.getSymTable().lookup("c"));

        // Several times: loop until c == 4
        new AssignStmt("c", new ValueExp(new IntValue(1))).execute(state);
        var multiLoop = new WhileStmt(
                new RelationalExp(RelationalOp.LESS, new VarExp("c"), new ValueExp(new IntValue(4))),
                new AssignStmt("c", new ArithExp(ArithOp.ADD, new VarExp("c"), new ValueExp(new IntValue(1))))
        );
        state.getExeStack().push(multiLoop);
        while (!state.getExeStack().isEmpty()) {
            IStmt stmt = state.getExeStack().pop();
            stmt.execute(state);
        }
        assertEquals(new IntValue(4), state.getSymTable().lookup("c"));
    }

    @Test
    void whileWithANonBooleanConditionThrows() {
        var loop = new WhileStmt(new ValueExp(new IntValue(1)), new NopStmt());
        assertThrows(StatementException.class, () -> loop.execute(state));
    }
}