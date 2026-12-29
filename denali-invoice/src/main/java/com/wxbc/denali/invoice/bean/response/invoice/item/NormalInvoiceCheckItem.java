package com.wxbc.denali.invoice.bean.response.invoice.item;

import lombok.Data;

/**
 * @author xiangchaolei
 */
@Data
public class NormalInvoiceCheckItem extends InvoiceCheckItem {

    private String specificationModel;
    private String unit;
    private String quantity;
    private String unitPrice;
    private String taxRate;
    private String tax;
    private String specialPolicySign;
    private String realTaxRate;
    private String realTax;

}
