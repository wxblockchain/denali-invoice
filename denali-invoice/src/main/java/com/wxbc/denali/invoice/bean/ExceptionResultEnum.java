package com.wxbc.denali.invoice.bean;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.EnumSet;

/**
 * @author xiangchaolei
 */
public enum ExceptionResultEnum {
    CheckInvoiceNotExistence("CheckInvoiceNotExistence", "所查发票不存在", "请确认发票是否上传到税局或该发票是否为假票", true),
    CheckInvoiceNotStandard("CheckInvoiceNotStandard", "查询发票不规范", "请核对四要素是否符合发票规范", true),
    CheckInvoiceNotSame("CheckInvoiceNotSame", "查验成功发票不一致", "请检查四要素是否与真实票面一致，传入金额是否为不含税金额（非二手车）", true),
    IllegalParameter("IllegalParameter", "参数错误", "", false),
    IllegalParameter_IllegalInvoiceCode("IllegalParameter.IllegalInvoiceCode", "参数\"invoiceCode\"的格式或取值范围错误\t", "", false),
    IllegalParameter_IllegalTotalAmount("IllegalParameter.IllegalTotalAmount", "参数\"totalAmount\"的格式或取值范围错误\t", "", false),
    IllegalParameter_IllegalCheckCode("IllegalParameter.IllegalCheckCode", "参数\"checkCode\"的格式或取值范围错误\t", "", false),
    IllegalParameter_IllegalInvoiceNumber("IllegalParameter.IllegalInvoiceNumber", "参数\"invoiceNumber\"的格式或取值范围错误\t", "", false),
    IllegalParameter_IllegalCheckCodeLength("IllegalParameter.IllegalCheckCodeLength", "校验码不正确，应为后六位", "", false),
    CheckInvoiceMoreOneYear("CheckInvoiceMoreOneYear", "开票超过一年该张发票开票日期已经超过1年，无法查验", "", false),
    CheckInvoiceMoreFiveTimes("CheckInvoiceMoreFiveTimes", "超过该张票当天查验次数", "请确认在调用接口前是否已经通过官方平台查验超过5次（默认查验异常情况下系统自动查验1次，如需关闭，请与运营负责人联系）", true),
    InternalServerError("InternalServerError", "服务遇到未知错误，请稍后重试", "", true),
    ServiceUnavailable("ServiceUnavailable", "税局服务暂时不可", "税局正在升级、停机维护，请于升级维护后重新调用", true),
    CheckInvoiceMoreAccountTimes("CheckInvoiceMoreAccountTimes", "超过该账户查验次数", "", true),
    CheckInvoiceMoreServiceTimes("CheckInvoiceMoreServiceTimes", "超过服务器最大请求数", "", true),
    CheckInvoiceRequestIllegal("CheckInvoiceRequestIllegal", "请求不合法", "", true),
    CheckInvoiceMoreCheckTimes("CheckInvoiceMoreCheckTimes", "已超过最大查验量", "", true),
    CheckInvoiceException("CheckInvoiceException", "查验异常", "税局服务异常，建议15-20分钟后重试", true),
    CheckInvoiceRequestNonStandard("CheckInvoiceRequestNonStandard", "请求不规范", "税局服务异常，建议15-20分钟后重试", true),
    RemoteResultFail("RemoteResultFail", "http远程调用失败", "税局服务异常，建议15-20分钟后重试", false),
    CheckIPOverAround("CheckIPOverAround", "不在查询IP地址范围内", "", true),
    PeriodValidityExceedingLimit("PeriodValidityExceedingLimit", "超过服务有效期限限制", "当前查验API类型已过期，请与运营负责人沟通确认", false),
    CheckExceedingLimit("CheckExceedingLimit", "查验发票张数超过限制", "发票剩余查验量不足，请与运营负责人沟通确认", false);

    private String code;
    private String message;
    private String desc;
    @Getter
    private boolean billable;
    ExceptionResultEnum(String code, String message, String desc, boolean billable){
        this.code = code;
        this.message = message;
        this.desc = desc;
        this.billable = billable;
    }

    public static ExceptionResultEnum byCode(String code){
        EnumSet<ExceptionResultEnum> set = EnumSet.allOf(ExceptionResultEnum.class);
        for(ExceptionResultEnum exceptionResultEnum : set){
            if(StringUtils.equals(exceptionResultEnum.code, code)){
                return exceptionResultEnum;
            }
        }
        return null;
    }
}
