package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import java.util.Optional;
import interpreter.model.adt.MyStack;


public record ForkStmt(IStmt stmt) implements IStmt { // S14
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        PrgState child = new PrgState(new MyStack<>(),
        state.getSymTable().copy(), // a copy: not shared
        state.getOut(), // shared
        stmt, // the program of the child
        state.getFileTable(), // shared
        state.getHeap() // shared
        ); 
        return Optional.of(child);
    }

    @Override 
    public String toString() { 
        return "fork(" + stmt + ")"; 
    }
}

