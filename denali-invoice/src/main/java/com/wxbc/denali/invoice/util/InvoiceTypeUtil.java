package com.wxbc.denali.invoice.util;

import com.google.common.collect.ImmutableList;

/**
 * @author xiangchaolei
 */
public class InvoiceTypeUtil {
    private static ImmutableList<String> specialInvoiceTypeList;
    private static ImmutableList<String> normalInvoiceTypeList;

    static{
        specialInvoiceTypeList = ImmutableList.of("01","02","03");
        normalInvoiceTypeList = ImmutableList.of("04","10","11","14","15");
    }

    public static boolean isSpecialInvoice(String invoiceType){
        return specialInvoiceTypeList.contains(invoiceType);
    }

    public static boolean isNormalInvoice(String invoiceType){
        return normalInvoiceTypeList.contains(invoiceType);
    }
}
