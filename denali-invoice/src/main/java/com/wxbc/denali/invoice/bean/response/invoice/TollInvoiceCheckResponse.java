package com.wxbc.denali.invoice.bean.response.invoice;

import com.wxbc.denali.invoice.bean.response.invoice.item.TollInvoiceCheckItem;
import com.wxbc.denali.vo.reponse.InvoiceCheckResponse;
import lombok.Data;

import java.util.List;

/**
 * @author xiangchaolei
 */
@Data
public class TollInvoiceCheckResponse extends InvoiceCheckResponse {
    private String salesAddressPhone;
    private String salesBank;
    private String purchaserAddressPhone;
    private String purchaserBank;
    private String totalTax;
    private String remarks;
    private String tollSign;
    private List<TollInvoiceCheckItem> items;
}
