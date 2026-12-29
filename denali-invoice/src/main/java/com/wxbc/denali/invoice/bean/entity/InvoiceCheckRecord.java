package com.wxbc.denali.invoice.bean.entity;

import lombok.Data;

import java.util.Date;

/**
 * @author xiangchaolei
 */
@Data
public class InvoiceCheckRecord {
    private Integer id;
    private Boolean success;
    private String data;
    private String checkTime;
    private String serviceName;
    private Boolean billable;
    private String invoiceCode;
    private String invoiceNumber;
    private String billingDate;
}
