package com.sharing.app.rentbox.event;

public class DownloadEvent2 {

    String log;
    int version;

    public DownloadEvent2(int version , String log) {
        this.log = log;
        this.version = version;
    }

    public String getLog() {
        return log;
    }

    public int getVersion() {
        return version;
    }
}
