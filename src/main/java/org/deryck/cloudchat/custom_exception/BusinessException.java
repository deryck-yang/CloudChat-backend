package org.deryck.cloudchat.custom_exception;

public class BusinessException extends Exception{

    private String tips;

    public String getTips() {
        return tips;
    }

    public void setTips(String tips) {
        this.tips = tips;
    }

    public BusinessException(String tips) {
        super(tips);
        this.tips = tips;
    }
}
