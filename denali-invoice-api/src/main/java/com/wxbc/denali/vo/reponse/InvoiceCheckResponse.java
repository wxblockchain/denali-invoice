package com.wxbc.denali.vo.reponse;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author xiangchaolei
 */
@Data
@ApiModel(description = "发票验真返回参数")
public class InvoiceCheckResponse {

    @ApiModelProperty(value = "请求路径")
    private String hostId;

    @ApiModelProperty(value = "请求接口名")
    private String code;

    @ApiModelProperty(value = "请求唯一ID")
    private String requestId;

    @ApiModelProperty(value = "发票代码")
    private String invoiceCode;

    @ApiModelProperty(value = "发票号码")
    private String invoiceNumber;

    @ApiModelProperty(value = "开票日期：YYYY-MM-DD")
    private String billingDate;

    @ApiModelProperty(value = "发票类型", example = "01 专票\n" +
            "02 货运运输业增值税专用票\n" +
            "03 机动车销售统一发票\n" +
            "04 普票\n" +
            "10 电子票\n" +
            "11 增值税普通发票（卷式）\n" +
            "14 增值税普通发票（通行费）\n" +
            "15 二手车发票")
    private String invoiceType;

    @ApiModelProperty(value = "发票金额")
    private String totalAmount;

    @ApiModelProperty(value = "校验码")
    private String checkCode;

    @ApiModelProperty(value = "购方税号")
    private String purchaserTaxNo;

    @ApiModelProperty(value = "购方名称")
    private String purchaserName;

    @ApiModelProperty(value = "销方税号")
    private String salesTaxNo;

    @ApiModelProperty(value = "销方名称")
    private String salesName;

    @ApiModelProperty(value = "价税合计")
    private String amountTax;;

    @ApiModelProperty(value = "发票状态（0 正常，2 作废，3 红冲)")
    private String state;

    @ApiModelProperty(value = "机器编码")
    private String machineCode;

    @ApiModelProperty(value = "查验时间")
    private String checkTime;
}
