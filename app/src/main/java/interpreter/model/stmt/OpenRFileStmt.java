package interpreter.model.stmt;

import java.util.Optional;

import interpreter.model.PrgState;
import interpreter.exceptions.MyException;
import interpreter.model.value.StringValue;
import interpreter.model.exp.IExp;
import interpreter.exceptions.StatementException;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public record OpenRFileStmt(IExp exp) implements IStmt { // S8
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        if (!(exp.eval(state.getSymTable(), state.getHeap()) instanceof StringValue fileName))
            throw new StatementException("openRFile: " + exp + " is not a string");
        var fileTable = state.getFileTable();
        if (fileTable.isDefined(fileName))
            throw new StatementException("openRFile: " + fileName + " is already open");
        try {
        // no try-with-resources: the file must stay open until closeRFile
        var reader = new BufferedReader(new FileReader(fileName.val()));
        fileTable.put(fileName, reader);
        } catch (IOException e) {
            throw new StatementException("openRFile: cannot open " + fileName
            + ": " + e.getMessage());
        }
    return Optional.empty();
    }


    @Override 
    public String toString() { 
        return "openRFile(" + exp + ")"; 
    }
}

