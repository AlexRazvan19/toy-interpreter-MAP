package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

import static interpreter.controller.GarbageCollector.getAddrFromSymTable;
import static interpreter.controller.GarbageCollector.safeGarbageCollector;


public class Controller {
    private final IRepository repo;
    private final boolean displayFlag;
    private ExecutorService executor;

    public Controller(IRepository repo) {
        this(repo, false);
    }

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    List<PrgState> removeCompletedPrg(List<PrgState> inPrgList) {
        return inPrgList.stream().filter(PrgState::isNotCompleted)
            .collect(Collectors.toList()); // a mutable list
    }

    void oneStepForAllPrg(List<PrgState> prgList) throws MyException, InterruptedException {
        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg); // before the step
        }

        List<Callable<Optional<PrgState>>> callList = prgList.stream()
                .map(p -> (Callable<Optional<PrgState>>) p::oneStep)
                .toList();
        List<PrgState> newPrgList = new ArrayList<>();

        for (Future<Optional<PrgState>> future : executor.invokeAll(callList)) {
            try {
                future.get().ifPresent(newPrgList::add); // a new thread?
            } catch (ExecutionException e) { // a statement failed
                if (e.getCause() instanceof MyException me) {
                    throw me;
                }
                throw new MyException("unexpected error: " + e.getCause());
            }
        }

        prgList.addAll(newPrgList); // the new threads
        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg); // after the step
        }
        repo.setPrgList(prgList);
    }


    public Optional<PrgState> oneStep(PrgState state) throws MyException {
        var stack = state.getExeStack();

        if (stack.isEmpty()) {
            throw new StatementException("program state stack is empty");
        }

        IStmt currentStatement = stack.pop();
        return currentStatement.execute(state);
    }

    /*public void allStep() throws MyException {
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
    }*/

    public void allStep() throws MyException {
        executor = Executors.newFixedThreadPool(2);
        try {
            List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());
            while (!prgList.isEmpty()) {
                collectGarbage(prgList); // section 2.7
                oneStepForAllPrg(prgList);
                prgList = removeCompletedPrg(repo.getPrgList());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new MyException("program execution was interrupted");
        } finally {
            executor.shutdownNow(); // also after an error
        }
    }

    /*private void collectGarbage(List<PrgState> programs) {
        Set<Integer> roots = new HashSet<>();
        for (PrgState program : programs) {
            roots.addAll(GarbageCollector.getAddrFromSymTable(
                    program.getSymTable().toMap().values()));
        }

        for (PrgState program : programs) {
            program.getHeap().setContent(GarbageCollector.safeGarbageCollector(
                    roots, program.getHeap().getContent()));
        }
    }*/

    private void collectGarbage(List<PrgState> prgList) {
        Set<Integer> roots = getAddrFromSymTable(prgList.stream()
            .flatMap(p -> p.getSymTable().toMap().values().stream())
                .toList()); // the values of ALL SymTables
        IHeap heap = prgList.getFirst().getHeap(); // shared by all threads
        heap.setContent(safeGarbageCollector(roots, heap.getContent()));
    }

    private void display(PrgState program) {
        System.out.println(program);
    }
}
