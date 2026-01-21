package org.example.frontend.service;

import java.io.File;

public class DiskService {

    public long getTotalDiskSpace() {
        return new File("/").getTotalSpace();
    }

    public long getFreeDiskSpace() {
        return new File("/").getFreeSpace();
    }
}

