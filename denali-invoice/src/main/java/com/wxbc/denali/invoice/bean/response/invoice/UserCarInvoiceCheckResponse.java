package com.wxbc.denali.invoice.bean.response.invoice;

import com.wxbc.denali.vo.reponse.InvoiceCheckResponse;
import lombok.Data;

/**
 * @author xiangchaolei
 */
@Data
public class UserCarInvoiceCheckResponse extends InvoiceCheckResponse {
    private String purchaserAddress;
    private String purchaserPhone;
    private String carNumber;
    private String registration;
    private String goodType;
    private String vehicleNo;
    private String brandModel;
    private String transferVehicle;
    private String salesAddress;
    private String salesPhone;
    private String auctionUnit;
    private String auctionUnitAddress;
    private String auctionUnitTaxNo;
    private String auctionBankAndNo;
    private String auctionUnitPhone;
    private String usedCarMarket;
    private String usedCarMarketTaxNo;
    private String usedCarMarketAddress;
    private String usedCarBankAndNo;
    private String usedCarPhone;
    private String remarks;
}
