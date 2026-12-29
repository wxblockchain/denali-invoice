package com.wxbc.denali.vo;

/**
 * @author xiangchaolei
 */

public enum ReturnCode {

    //通用请求成功，失败(通用成功消息码) [17xxx]
    REQUEST_SUCCESS("17000", "success"),
    REQUEST_FAILED("17010", "failed"),


    // filter

    MISSING_CONFIG("20001", "配置缺失，请核对ruban配置信息")




    ;

    private String value;
    private String desc;

    ReturnCode(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public String getValue() {
        return value;
    }

    public String getDesc() {
        return desc;
    }
}
