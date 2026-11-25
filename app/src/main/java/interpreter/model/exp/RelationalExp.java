package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;

public record RelationalExp(RelationalOp op, IExp left, IExp right) implements IExp {
    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        IValue v1 = left.eval(symTable,heap);
        if (!(v1 instanceof IntValue(int n1))) {
            throw new ExpressionException("first operand is not an integer");
        }

        IValue v2 = right.eval(symTable,heap);
        if (!(v2 instanceof IntValue(int n2))) {
            throw new ExpressionException("second operand is not an integer");
        }

        return switch (op) {
            case LESS -> new BoolValue(n1 < n2);
            case LESS_EQUAL -> new BoolValue(n1 <= n2);
            case EQUAL -> new BoolValue(n1 == n2);
            case NOT_EQUAL -> new BoolValue(n1 != n2);
            case GREATER -> new BoolValue(n1 > n2);
            case GREATER_EQUAL -> new BoolValue(n1 >= n2);
        };
    }

    @Override
    public String toString() {
        return "(" + left + " " + op + " " + right + ")";
    }
}
