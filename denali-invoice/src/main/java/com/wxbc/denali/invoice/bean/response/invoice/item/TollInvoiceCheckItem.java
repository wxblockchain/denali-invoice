package com.wxbc.denali.invoice.bean.response.invoice.item;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author xiangchaolei
 */
@Data
@EqualsAndHashCode(callSuper=false)
public class TollInvoiceCheckItem extends InvoiceCheckItem {
    private String carNumber;
    private String goodType;
    private String startDate;
    private String endDate;
    private String taxRate;
    private String tax;
    private String specialPolicySign;
    private String realTaxRate;
    private String realTax;

}
