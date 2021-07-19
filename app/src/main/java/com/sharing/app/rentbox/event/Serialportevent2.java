package com.sharing.app.rentbox.event;


import com.sharing.app.rentbox.bean.serialportdata.ReceiveUpload;

public class Serialportevent2 {

    private ReceiveUpload receiveUpload;

    public Serialportevent2(ReceiveUpload receiveUpload) {
        this.receiveUpload = receiveUpload;
    }

    public ReceiveUpload getReceiveUpload() {
        return receiveUpload;
    }
}
