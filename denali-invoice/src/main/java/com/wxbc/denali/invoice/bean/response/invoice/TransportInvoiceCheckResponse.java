package com.wxbc.denali.invoice.bean.response.invoice;

import com.wxbc.denali.invoice.bean.response.invoice.item.TransportInvoiceCheckItem;
import com.wxbc.denali.vo.reponse.InvoiceCheckResponse;
import lombok.Data;

import java.util.List;

/**
 * @author xiangchaolei
 */
@Data
public class TransportInvoiceCheckResponse extends InvoiceCheckResponse {
    private String receiverTaxNo;
    private String receiverName;
    private String senderTaxNo;
    private String senderName;
    private String goodsInfo;
    private String transportRoute;
    private String taxRate;
    private String totalTax;
    private String taxPanelNo;
    private String vehicleTypeNo;
    private String tonnage;
    private String taxAuthorityNo;
    private String taxAuthorityName;
    private String remarks;
    private List<TransportInvoiceCheckItem> items;
}
