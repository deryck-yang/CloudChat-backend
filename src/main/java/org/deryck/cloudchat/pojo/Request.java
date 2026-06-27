package org.deryck.cloudchat.pojo;

/**
 * @author deryck
 * 用于解析请求
 */

public class Request {

    private Integer code;

    private String tips;

    private String openId;

    private Object data;

    public Request(Integer code, String tips, String openId, Object data) {
        this.code = code;
        this.tips = tips;
        this.openId = openId;
        this.data = data;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getTips() {
        return tips;
    }

    public void setTips(String tips) {
        this.tips = tips;
    }

    public String getOpenId() {
        return openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
