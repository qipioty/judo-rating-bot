package com.github.qipioty.judobot.command;

public interface CallbackHandler {

    String prefix();

    Reply handle(String data);
}