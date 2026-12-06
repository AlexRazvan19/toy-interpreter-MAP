package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class StatementOptionalTest {
    @TempDir
    Path tempDir;

    @Test
    void nonForkStatementsReturnEmpty() throws Exception {
        PrgState state = PrgState.of(new NopStmt());

        assertNoChild(new NopStmt(), state);
        assertNoChild(new VarDeclStmt("x", new IntType()), state);
        assertNoChild(
                new AssignStmt("x", new ValueExp(new IntValue(5))),
                state
        );
        assertNoChild(new PrintStmt(new ValueExp(new IntValue(7))), state);
        assertNoChild(
                new CompStmt(new NopStmt(), new NopStmt()),
                state
        );
        assertNoChild(
                new IfStmt(
                        new ValueExp(new BoolValue(true)),
                        new NopStmt(),
                        new NopStmt()
                ),
                state
        );
        assertNoChild(
                new WhileStmt(new ValueExp(new BoolValue(false)), new NopStmt()),
                state
        );

        assertNoChild(
                new VarDeclStmt("ref", new RefType(new IntType())),
                state
        );
        assertNoChild(
                new NewStmt("ref", new ValueExp(new IntValue(1))),
                state
        );
        assertNoChild(
                new WriteHeapStmt("ref", new ValueExp(new IntValue(2))),
                state
        );

        Path input = tempDir.resolve("input.txt");
        Files.writeString(input, "19\n");
        ValueExp fileName = new ValueExp(new StringValue(input.toString()));

        assertNoChild(new OpenRFileStmt(fileName), state);
        assertNoChild(new ReadFileStmt(fileName, "x"), state);
        assertNoChild(new CloseRFileStmt(fileName), state);
    }

    private static void assertNoChild(IStmt statement, PrgState state)
            throws MyException {
        assertTrue(statement.execute(state).isEmpty(), statement.toString());
    }
}
