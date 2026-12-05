package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Repository implements IRepository {
    private final List<PrgState> programs;
    private final String logFilePath;

    public Repository(PrgState program, String logFilePath) {
        this.programs = new ArrayList<>();
        this.programs.add(program);
        this.logFilePath = logFilePath;
    }

    public Repository(PrgState program) {
        this(program, "log.txt");
    }

    @Override
    public List<PrgState> getPrgList() {
        if (programs.isEmpty()) {
            throw new IllegalStateException("repository contains no program states");
        }

        return List.copyOf(programs);
    }

    @Override 
    public void setPrgList(List<PrgState> prgList) {
        if (prgList == null) {
            throw new IllegalArgumentException("program list cannot be null");
        }

        this.programs.clear();
        this.programs.addAll(prgList);
    }

    /*public void addProgram(PrgState program) {
        if (program == null) {
            throw new IllegalArgumentException("program state cannot be null");
        }

        programs.add(program);
    }*/

    @Override
    public void logPrgStateExec(PrgState state) throws MyException {
        if (state == null) {
            throw new IllegalArgumentException("program state cannot be null");
        }

        try (var logFile = new BufferedWriter(new FileWriter(logFilePath, true))) {
            logFile.write(state.toLogString());
            logFile.newLine();
        } catch (IOException e) {
            throw new RepositoryException("cannot write the log file " + logFilePath
                + ": " + e.getMessage());
        }
    }
}
