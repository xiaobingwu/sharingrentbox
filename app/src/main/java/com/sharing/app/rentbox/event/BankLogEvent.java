package com.sharing.app.rentbox.event;

import com.sharing.app.rentbox.bean.log.BankLogBean;

public class BankLogEvent {

   private BankLogBean bankLogBean;

    public BankLogEvent(BankLogBean bankLogBean) {
        this.bankLogBean = bankLogBean;
    }

    public BankLogBean getBankLogBean() {
        return bankLogBean;
    }
}
