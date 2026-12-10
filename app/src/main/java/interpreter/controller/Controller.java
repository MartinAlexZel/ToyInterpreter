package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.repository.IRepository;

public class Controller {
    private final IRepository repo;
    private final boolean displayFlag;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public void allStep() throws MyException {
        PrgState prg = repo.getPrgList().get(0);
        repo.logPrgStateExec(prg);
        while (prg.isNotCompleted()) {
            prg.oneStep();
            repo.logPrgStateExec(prg);
            prg.getHeap().setContent(
                    GarbageCollector.safeGarbageCollector(
                            GarbageCollector.getAddrFromSymTable(prg.getSymTable().getContent().values()),
                            prg.getHeap().getContent()
                    )
            );
            repo.logPrgStateExec(prg);
        }
    }
}