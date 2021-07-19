package com.sharing.app.rentbox.event;

import com.sharing.app.rentbox.bean.serialportdata.ReceiveUpload;

public class Serialportevent {

    private ReceiveUpload receiveUpload;


    public Serialportevent(ReceiveUpload receiveUpload) {
        this.receiveUpload = receiveUpload;
    }

    public ReceiveUpload getReceiveUpload() {
        return receiveUpload;
    }

}
