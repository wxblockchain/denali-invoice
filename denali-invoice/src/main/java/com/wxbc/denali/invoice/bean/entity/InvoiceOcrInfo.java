package com.wxbc.denali.invoice.bean.entity;

import lombok.Data;

import java.util.List;

/**
 * @company: 万向区块链
 * @description
 * @author: lixingxing
 * @create: 2020-12-01 10:36
 **/
@Data
public class InvoiceOcrInfo {

    //发票代码
    private String invoiceCode;
    //发票号码
    private String invoiceNumber;
    //开票⽇期 格式YYYYMMDD
    private String billingDate;
    //销方名称
    private String sellerTaxName;
    //销方税号
    private String sellerTaxNumber;
    //销方地址电话
    private String sellerAddressPhone;
    //销方开户行及账号
    private String sellerBankAccount;
    //购方名称
    private String buyerTaxName;
    //购方税号
    private String buyerTaxNumber;
    //购方地址电话
    private String buyerAddressPhone;
    //购方开户行及账号
    private String buyerBankAccount;
    //校验码
    private String checkCode;
    //合计税额
    private String tax;
    //价税合计
    private String amount;
    //备注
    private String invoiceRemark ;
    //机器编号
    private String machineCode;
    //金额合计
    private String amountExcludeTax;
    //作废标志 Y作废 N未作废
    private String invoiceStatus;
    //发票类型 01:增值税专⽤发票，04:增值税普通发票，03:机动⻋销售统⼀发票，10:增值税普 通发票(电⼦)，11:增值税普通发票(卷式)，14:增值税普通发票 (通⾏费), 15:⼆⼿⻋发票
    private String invoiceType;
    //是否有章 true/false     ofd格式不返回
    private String financialChapter;
    //收款⼈
    private String receiptName;
    //复核人
    private String reviewerName;
    //开票人
    private String operatorName;
    //显示发票是第几联
    private String formType;
    //发票联次
    private String formName;
    //发票消费类型
    private String kind;
    //密码区,四行密码,每行以逗号隔开 ofd格式时密码区不是以","隔开，而是换行符”\n”
    private String ciphertext;
    //服务类型  ofd格式返回空
    private String serviceName;
    //品名，每个以逗号隔开
    private String itemNames;
    //省
    private String province;
    //市
    private String city;
    //区块链标记（0：没有 1：有）   ofd格式返回空
    private String blockChain;
    //发票号码备选（如发现可能错号等情况）
    private List<String> numberOrderError;
    //商品明细
    private List<GoodsOcrInfo> goods;
}
