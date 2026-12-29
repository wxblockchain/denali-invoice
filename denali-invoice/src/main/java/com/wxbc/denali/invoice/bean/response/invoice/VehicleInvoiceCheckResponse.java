package com.wxbc.denali.invoice.bean.response.invoice;

import com.wxbc.denali.vo.reponse.InvoiceCheckResponse;
import lombok.Data;

/**
 * @author xiangchaolei
 */
@Data
public class VehicleInvoiceCheckResponse extends InvoiceCheckResponse {
    private String idCardNo;
    private String vehicleType;
    private String brandModel;
    private String originPlace;
    private String certificateNo;
    private String inspectionListNo;
    private String engineNo;
    private String vehicleNo;
    private String importCertificateNo;
    private String salesPhone;
    private String salesBankNo;
    private String salesAddress;
    private String salesBank;
    private String taxRate;
    private String totalTax;
    private String taxAuthorityNo;
    private String paymentVoucherNo;
    private String tonnage;
    private String passengersLimited;
    private String taxAuthorityName;
    private String supplySign;
    private String specialPolicySign;
    private String realTaxRate;
    private String realTax;

}
