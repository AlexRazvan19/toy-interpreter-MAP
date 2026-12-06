package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrgStateTest {
    @Test
    void programStatesReceiveDistinctIds() {
        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void oneStepExecutesTheLastStatementAndCompletesTheState() throws MyException {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.isNotCompleted());
        assertTrue(state.oneStep().isEmpty());
        assertFalse(state.isNotCompleted());
    }

    @Test
    void oneStepOnAnEmptyStackThrows() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        state.getExeStack().pop();

        assertThrows(StatementException.class, state::oneStep);
    }
}
