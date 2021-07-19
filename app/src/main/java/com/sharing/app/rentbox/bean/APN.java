package com.sharing.app.rentbox.bean;

public class APN {
    private String id;
    private String name;//apn中文描述
    private String apn;//apn名称
    private String type;//apn类型
    private String numeric;//SIM信息
    private String mcc;//截取SIM 0-3的信息
    private String mnc;//截取SIM 3-到最后一条的信息
    private String proxy;//代理""
    private String port;//端口""
    private String mmsproxy;//彩信代理""
    private String mmsport;//彩信端口""
    private String user;//用户名""
    private String server;//服务器""
    private String password;//密码""
    private String mmsc;//MMSC""

    public String getId() {
        return id+"";
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name+"";
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getApn() {
        return apn+"";
    }

    public void setApn(String apn) {
        this.apn = apn;
    }

    public String getType() {
        return type+"";
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getNumeric() {
        return numeric+"";
    }

    public void setNumeric(String numeric) {
        this.numeric = numeric;
    }

    public String getMcc() {
        return mcc+"";
    }

    public void setMcc(String mcc) {
        this.mcc = mcc;
    }

    public String getMnc() {
        return mnc+"";
    }

    public void setMnc(String mnc) {
        this.mnc = mnc;
    }

    public String getProxy() {
        return proxy+"";
    }

    public void setProxy(String proxy) {
        this.proxy = proxy;
    }

    public String getPort() {
        return port+"";
    }

    public void setPort(String port) {
        this.port = port;
    }

    public String getMmsproxy() {
        return mmsproxy+"";
    }

    public void setMmsproxy(String mmsproxy) {
        this.mmsproxy = mmsproxy;
    }

    public String getMmsport() {
        return mmsport+"";
    }

    public void setMmsport(String mmsport) {
        this.mmsport = mmsport;
    }

    public String getUser() {
        return user+"";
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getServer() {
        return server+"";
    }

    public void setServer(String server) {
        this.server = server;
    }

    public String getPassword() {
        return password+"";
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMmsc() {
        return mmsc+"";
    }

    public void setMmsc(String mmsc) {
        this.mmsc = mmsc;
    }
}
