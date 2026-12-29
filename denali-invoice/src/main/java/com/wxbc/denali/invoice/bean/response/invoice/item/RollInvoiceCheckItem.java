package com.wxbc.denali.invoice.bean.response.invoice.item;

import lombok.Data;

/**
 * @author xiangchaolei
 */
@Data
public class RollInvoiceCheckItem extends InvoiceCheckItem {
    private String quantity;
    private String unitPrice;
}
