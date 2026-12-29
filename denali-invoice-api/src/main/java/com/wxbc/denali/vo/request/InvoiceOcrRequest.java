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
@ApiModel(description = "发票识别参数")
public class InvoiceOcrRequest {

    @NotBlank(message = "invoiceBase64Str（发票文件）不能为空")
    @Size(min =1)
    @ApiModelProperty(value = "发票文件的base64Str", required = true)
    private String invoiceBase64Str;

    @NotBlank(message = "fileName（发票名称）不能为空")
    @Size(min = 1)
    @ApiModelProperty(value = "发票文件名称", required = true)
    private String fileName;

    @ApiModelProperty(value = "Access Key")
    private String accessKey;
}
