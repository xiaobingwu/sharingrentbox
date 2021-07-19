package com.sharing.app.rentbox.update.updateevent;

import com.sharing.app.rentbox.update.bean.UpdateSuccessBean;

public class UpdateEvent {

    private String log;
    private int version;

    private UpdateSuccessBean updateSuccessBean;

    public UpdateEvent(int version, String log, UpdateSuccessBean updateSuccessBean) {
        this.log = log;
        this.version = version;
        this.updateSuccessBean = updateSuccessBean;
    }

    public String getLog() {
        return log;
    }

    public int getVersion() {
        return version;
    }

    public UpdateSuccessBean getUpdateSuccessBean() {
        return updateSuccessBean;
    }
}
