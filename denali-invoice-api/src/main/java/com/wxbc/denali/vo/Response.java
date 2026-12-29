package com.wxbc.denali.vo;


import lombok.Data;


/**
 * @author xiangchaolei
 */
@Data
public class Response<T> {
    private String returnCode;
    private String returnDesc;
    private T data;

    public Response(){}


    public Response(String returnCode, String returnDesc, T data) {
        this.returnCode = returnCode;
        this.returnDesc = returnDesc;
        this.data = data;
    }

    public static <T> Response<T> of(ReturnCode returnCode){
        return of(returnCode, null);
    }

    public static <T> Response<T> of(ReturnCode returnCode, T data){
        return of(returnCode.getValue(), returnCode.getDesc(), data);
    }

    public static <T> Response<T> of(String code, String msg, T data) {
        return new Response<T>(code, msg, data);
    }

    public static <T> Response<T> of(String code, String msg) {
        return new Response<T>(code, msg, null);
    }

    public static <T> Response<T> fail(){
        return of(ReturnCode.REQUEST_FAILED);
    }

    public static <T> Response<T> fail(String msg){
        return of(ReturnCode.REQUEST_FAILED.getValue(), msg);
    }

    public static <T> Response<T> success(){
        return success(null);
    }

    public static <T> Response<T> success(T data){
        return of(ReturnCode.REQUEST_SUCCESS, data);
    }

    public void setReturnDesc(String returnDesc) {
        this.returnDesc = returnDesc;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
