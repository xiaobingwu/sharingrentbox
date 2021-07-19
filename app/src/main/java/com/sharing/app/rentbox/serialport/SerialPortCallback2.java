package com.sharing.app.rentbox.serialport;

public interface SerialPortCallback2 {
    void sendMessage(byte[] bytes) throws SerialPortVerifyException2;

    void getMessage(byte[] bytes);

    void messageArrived(byte[] bytes) throws SerialPortVerifyException2;

    void error(byte[] bytes, String message, Exception e);
}
