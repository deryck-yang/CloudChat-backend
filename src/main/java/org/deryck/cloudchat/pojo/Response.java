package org.deryck.cloudchat.pojo;

/**
 * @author Deryck
 * 用于返回给客户端的数据
 */

public class Response {

    private Integer code;

    private String tips;

    private String openId;

    private Object data;

    public Response(Integer code, String tips) {
        this.code = code;
        this.tips = tips;
    }

    public Response(Integer code, String tips, Object data) {
        this.code = code;
        this.tips = tips;
        this.data = data;
    }

    public Response(Integer code, String tips, String openId, Object data) {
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

    public String gettips() {
        return tips;
    }

    public void settips(String tips) {
        this.tips = tips;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public String getOpenId() {
        return openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }
}
