package com.sharing.app.rentbox.event;

public class UploadVideoEvent {

    private String path;

    public UploadVideoEvent(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}
