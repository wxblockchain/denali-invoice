package com.wxbc.denali.invoice.bean.response.invoice;

import com.wxbc.denali.invoice.bean.response.invoice.item.RollInvoiceCheckItem;
import com.wxbc.denali.vo.reponse.InvoiceCheckResponse;
import lombok.Data;

import java.util.List;

/**
 * @authoiangchaolei
 */
@Data
public class RollInvoiceCheckResponse extends InvoiceCheckResponse {
    private String totalTax;
    private String remarks;
    private String payee;
    private String refinedOilState;
    private List<RollInvoiceCheckItem> items;
}
