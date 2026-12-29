package com.wxbc.denali.invoice.bean.response.invoice;

import com.wxbc.denali.invoice.bean.response.invoice.item.SpecialInvoiceCheckItem;
import com.wxbc.denali.vo.reponse.InvoiceCheckResponse;
import lombok.Data;

import java.util.List;

/**
 * @author xiangchaolei
 */
@Data
public class SpecialInvoiceCheckResponse extends InvoiceCheckResponse {
    private String purchaserAddressPhone;
    private String purchaserBank;
    private String salesAddressPhone;
    private String salesBank;
    private String totalTax;
    private String remarks;
    private String refinedOilState;
    private List<SpecialInvoiceCheckItem> items;
}
