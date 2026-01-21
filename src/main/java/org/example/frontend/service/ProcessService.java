package org.example.frontend.service;

import org.example.frontend.model.ProcessInfo;

import java.util.List;
import java.util.stream.Collectors;

public class ProcessService {

    public List<ProcessInfo> getProcesses() {
        return ProcessHandle.allProcesses()
                .filter(p -> p.info().command().isPresent())
                .map(p -> {
                    ProcessInfo info = new ProcessInfo(p.pid(), p.info().command().get());
                    info.setCpu(Math.random() * 50); // заглушка
                    info.setRam(Math.random() * 50); // заглушка
                    return info;
                })
                .collect(Collectors.toList());
    }
}
