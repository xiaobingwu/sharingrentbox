package com.sharing.app.rentbox.bean.config;

public class ConfigBean {

    private String dRotationRefer;
    private String dHeadConfig;
    private String dRotationNumber;
    private String dRotationEnable;
    private String dMotorEnable;
    private String dAreaConfig;


    public ConfigBean(String dRotationRefer, String dHeadConfig, String dRotationNumber, String dRotationEnable, String dMotorEnable, String dAreaConfig) {
        this.dRotationRefer = dRotationRefer;
        this.dHeadConfig = dHeadConfig;
        this.dRotationNumber = dRotationNumber;
        this.dRotationEnable = dRotationEnable;
        this.dMotorEnable = dMotorEnable;
        this.dAreaConfig = dAreaConfig;
    }

    public String getdRotationRefer() {
        return dRotationRefer;
    }

    public String getdHeadConfig() {
        return dHeadConfig;
    }

    public String getdRotationNumber() {
        return dRotationNumber;
    }

    public String getdRotationEnable() {
        return dRotationEnable;
    }

    public String getdMotorEnable() {
        return dMotorEnable;
    }

    public String getdAreaConfig() {
        return dAreaConfig;
    }
}
