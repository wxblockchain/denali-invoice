package com.wxbc.denali.invoice.bean.response.invoice.item;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author xiangchaolei
 */
@Data
public class InvoiceCheckItem {

    private String rowNo;
    private String commodityName;
    private String amount;
    private String taxClassifyCode;

}
