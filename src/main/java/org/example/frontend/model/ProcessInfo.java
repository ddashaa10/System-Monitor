package org.example.frontend.model;

import javafx.beans.property.*;

public class ProcessInfo {

    private final LongProperty pid = new SimpleLongProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final DoubleProperty cpu = new SimpleDoubleProperty(0);
    private final DoubleProperty ram = new SimpleDoubleProperty(0);

    public double getCpu() { return cpu.get(); }
    public void setCpu(double value) { cpu.set(value); }
    public DoubleProperty cpuProperty() { return cpu; }

    public double getRam() { return ram.get(); }
    public void setRam(double value) { ram.set(value); }
    public DoubleProperty ramProperty() { return ram; }

    public ProcessInfo(long pid, String name) {
        this.pid.set(pid);
        this.name.set(name);
    }

    public long getPid() {
        return pid.get();
    }

    public void setPid(long pid) {
        this.pid.set(pid);
    }

    public LongProperty pidProperty() {
        return pid;
    }

    public String getName() {
        return name.get();
    }

    public void setName(String name) {
        this.name.set(name);
    }

    public StringProperty nameProperty() {
        return name;
    }
}

