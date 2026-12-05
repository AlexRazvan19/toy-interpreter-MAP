package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;


public class Controller {
    private final IRepository repo;
    private final boolean displayFlag;

    public Controller(IRepository repo) {
        this(repo, false);
    }

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public Optional<PrgState> oneStep(PrgState state) throws MyException {
        var stack = state.getExeStack();

        if (stack.isEmpty()) {
            throw new StatementException("program state stack is empty");
        }

        IStmt currentStatement = stack.pop();
        return currentStatement.execute(state);
    }

    public void allStep() throws MyException {
        List<PrgState> programs = new ArrayList<>(repo.getPrgList());

        while (!programs.isEmpty()) {
            for (PrgState program : new ArrayList<>(programs)) {
                if (!program.isNotCompleted()) {
                    continue;
                }

                repo.logPrgStateExec(program);
                oneStep(program).ifPresent(programs::add);
                repo.logPrgStateExec(program);
                collectGarbage(programs);
                repo.logPrgStateExec(program);
                display(program);
            }

            programs.removeIf(program -> !program.isNotCompleted());
            repo.setPrgList(programs);
        }
    }

    private void collectGarbage(List<PrgState> programs) {
        Set<Integer> roots = new HashSet<>();
        for (PrgState program : programs) {
            roots.addAll(GarbageCollector.getAddrFromSymTable(
                    program.getSymTable().toMap().values()));
        }

        for (PrgState program : programs) {
            program.getHeap().setContent(GarbageCollector.safeGarbageCollector(
                    roots, program.getHeap().getContent()));
        }
    }

    private void display(PrgState program) {
        System.out.println(program);
    }
}
