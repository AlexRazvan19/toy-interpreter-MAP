package interpreter.model.stmt;

import java.util.Optional;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.IValue;

public record PrintStmt(IExp exp) implements IStmt {
    
    @Override 
    public Optional<PrgState> execute(PrgState state) throws MyException{
        IValue value = exp.eval(state.getSymTable(), state.getHeap());
        state.getOut().add(value);
        return Optional.empty();
    }

    @Override 
    public String toString(){
        return "print(" + exp + ")";
    }
}
