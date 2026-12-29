package com.wxbc.denali.vo.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * @author xiangchaolei
 */
@Data
@ApiModel(description = "发票验真参数")
public class InvoiceHeheCheckRequest {

    @NotBlank(message = "invoiceCode（发票代码）不能为空")
    @Size(min = 10, max = 12, message = "10或12位的发票代码")
    @ApiModelProperty(value = "发票代码", required = true, example = "10或12位的发票代码")
    private String invoiceCode;

    @NotBlank(message = "invoiceNumber（发票号码）不能为空")
    @Size(min = 8, max = 8, message = "8位数字的发票号码")
    @ApiModelProperty(value = "发票号码", required = true, example = "8位数字的发票号码")
    private String invoiceNo;

    @NotBlank(message = "billingDate（开票日期）不能为空")
    @ApiModelProperty(value = "开票日期", required = true, example = "格式为YYYY-MM-DD")
    private String invoiceDate;

    @ApiModelProperty(value = "发票金额", example = "发票类型为 01、03、15时不可为空；01、03填写发票不含税金额；15填写发票车价合计。")
    private String invoiceSum;

    @ApiModelProperty(value = "校验码", example = "发票校验码后6位。发票类型为04、10、11、14时此项不可为空。")
    private String verifyCode;

}
