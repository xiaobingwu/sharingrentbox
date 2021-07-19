package com.sharing.app.rentbox.update.bean;

public class DataBean2 {
    String data;
    String fileName;
    String length;
    String url;

    public DataBean2(String data) {
        this.data = data;
        String[] split = data.split(",");
        this.fileName = split[0];
        this.length = split[1];
        this.url = split[2];
    }

    public String getFileName() {
        return fileName;
    }

    public String getLength() {
        return length;
    }

    public String getUrl() {
        return url;
    }
}
