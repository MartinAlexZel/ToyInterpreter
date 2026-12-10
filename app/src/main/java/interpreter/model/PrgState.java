package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.adt.*;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IValue;

import java.io.BufferedReader;
import java.util.Optional;
import java.util.TreeMap;

public class PrgState {
    private IStack<IStmt> exeStack;
    private IDictionary<String, IValue> symTable;
    private IList<IValue> out;
    private final IStmt originalProgram;
    private IFileTable<String, BufferedReader> fileTable;
    private IHeap heap;
    private final int id;

    private static int nextId = 1;

    private static synchronized int newId() {
        return nextId++;
    }

    public PrgState(IStack<IStmt> exeStack, IDictionary<String, IValue> symTable, IList<IValue> out,
                    IFileTable<String, BufferedReader> fileTable, IHeap heap, IStmt program) {
        this.exeStack = exeStack;
        this.symTable = symTable;
        this.out = out;
        this.originalProgram = program;
        this.exeStack.push(program);
        this.fileTable = fileTable;
        this.heap = heap;
        this.id = newId();
    }

    public static PrgState of(IStmt program) {
        return new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                new FileTable(),
                new MyHeap(),
                program
        );
    }

    public int getId() {
        return id;
    }

    public boolean isNotCompleted() {
        return !exeStack.isEmpty();
    }

    public Optional<PrgState> oneStep() throws MyException {
        if (exeStack.isEmpty()) {
            throw new StatementException("program state stack is empty");
        }
        IStmt crtStmt = exeStack.pop();
        return crtStmt.execute(this);
    }

    public IHeap getHeap() {
        return heap;
    }

    public IFileTable<String, BufferedReader> getFileTable() {
        return fileTable;
    }

    public IStack<IStmt> getExeStack() {
        return exeStack;
    }

    public void setExeStack(IStack<IStmt> exeStack) {
        this.exeStack = exeStack;
    }

    public IDictionary<String, IValue> getSymTable() {
        return symTable;
    }

    public void setSymTable(IDictionary<String, IValue> symTable) {
        this.symTable = symTable;
    }

    public IList<IValue> getOut() {
        return out;
    }

    public void setOut(IList<IValue> out) {
        this.out = out;
    }

    public IStmt getOriginalProgram() {
        return originalProgram;
    }

    public String toLogString() {
        StringBuilder sb = new StringBuilder();
        sb.append("---------------------------------------\n");
        sb.append("Id: ").append(id).append("\n");
        sb.append("ExeStack:\n").append(exeStack).append("\n");
        sb.append("SymTable:\n");
        new TreeMap<>(symTable.getContent()).forEach((name, val) ->
                sb.append(name).append(" --> ").append(val).append("\n")
        );
        sb.append("Out:\n").append(out).append("\n");
        sb.append("FileTable:\n").append(fileTable).append("\n");
        sb.append("Heap:\n");
        new TreeMap<>(heap.getContent()).forEach((addr, val) ->
                sb.append(addr).append(" --> ").append(val).append("\n")
        );
        return sb.toString();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("---------------------------------------\n");
        sb.append("Id: ").append(id).append("\n");
        sb.append("ExeStack:\n").append(exeStack).append("\n");
        sb.append("SymTable:\n");
        new TreeMap<>(symTable.getContent()).forEach((name, val) ->
                sb.append(name).append(" --> ").append(val).append("\n")
        );
        sb.append("Out:\n").append(out).append("\n");
        sb.append("Heap:\n");
        new TreeMap<>(heap.getContent()).forEach((addr, val) ->
                sb.append(addr).append(" --> ").append(val).append("\n")
        );
        return sb.toString();
    }
}