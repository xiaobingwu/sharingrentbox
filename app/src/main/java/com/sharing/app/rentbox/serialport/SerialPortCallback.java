package com.sharing.app.rentbox.serialport;

public interface SerialPortCallback{
    void sendMessage(byte[] bytes) throws SerialPortVerifyException;

    void getMessage(byte[] bytes);

    void messageArrived(byte[] bytes) throws SerialPortVerifyException;

    void error(byte[] bytes, String message, Exception e);
}
