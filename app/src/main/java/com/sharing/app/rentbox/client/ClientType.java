package com.sharing.app.rentbox.client;

public enum ClientType {

    DUDU_RELEASE("嘟嘟正式", "dudu.release.properties");
    private final String name;
    private final String fileName;

    ClientType(String name, String fileName) {
        this.name = name;
        this.fileName = fileName;
    }

    public String getName() {
        return name;
    }

    public String getFileName() {
        return fileName;
    }
}