package com.sharing.app.rentbox.bean.log;

import java.util.ArrayList;
import java.util.List;

public class BankLogBean {

    private String log;
    private List<DateBean> bankLogBeans = new ArrayList<>();

    public BankLogBean(String log) {
        this.log = log;
        bankLogBeans.add(new DateBean(log));
    }

    public String getLog() {
        return log;
    }

    public List<DateBean> getBankLogBeans() {
        return bankLogBeans;
    }
}
