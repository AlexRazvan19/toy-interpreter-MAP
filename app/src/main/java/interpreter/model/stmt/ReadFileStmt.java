package interpreter.model.stmt;

import java.util.Optional;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.IOException;

public record ReadFileStmt(IExp exp, String varName) implements IStmt {

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();

        if (!symTable.isDefined(varName)) {
            throw new StatementException(
                    "variable " + varName + " was not declared"
            );
        }

        if (!symTable.lookup(varName).getType().equals(new IntType())) {
            throw new StatementException(
                    "variable " + varName + " is not of type int"
            );
        }

        if (!(exp.eval(symTable, state.getHeap()) instanceof StringValue fileName)) {
            throw new StatementException(
                    "readFile: " + exp + " is not a string"
            );
        }

        var fileTable = state.getFileTable();

        if (!fileTable.isDefined(fileName)) {
            throw new StatementException(
                    "file " + fileName + " is not open"
            );
        }

        try {
            BufferedReader reader = fileTable.lookup(fileName);
            String line = reader.readLine();
            int value = line == null ? 0 : Integer.parseInt(line.strip());

            symTable.update(varName, new IntValue(value));
        } catch (IOException | NumberFormatException e) {
            throw new StatementException(
                    "readFile: cannot read from " + fileName + ": " + e.getMessage()
            );
        }

        return Optional.empty();
    }

    @Override
    public String toString() {
        return "readFile(" + exp + ", " + varName + ")";
    }
}