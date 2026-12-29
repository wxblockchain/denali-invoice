package com.wxbc.denali.invoice.bean.entity;

import lombok.Data;

/**
 * @company: 万向区块链
 * @description
 * @author: lixingxing
 * @create: 2020-12-01 10:59
 **/
@Data
public class GoodsOcrInfo {

    //货物或应税劳务，服务名称
    private String goodsName;
    //规格型号
    private String model;
    //单位
    private String units;
    //数量
    private String quantity;
    //单价
    private String unitPrice;
    //金额
    private String amountExcludeTax;
    //税率,类似返回6 代表6%
    private String taxRate;
    //税额
    private String tax;
    //货物序列号
    private String detailNumber;
    //税收分类编码
    private String taxClassifyCode;
    //特殊政策标识
    private String specialPolicySign;
    //实际税率
    private String realTaxRate;
    //实际税额
    private String realTax;
}
