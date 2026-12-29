package com.wxbc.denali.invoice.bean.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * denali-invoice
 *
 * @author : chen cheng
 * Date         : 2023/7/5 19:12
 * Jdk          : 1.8
 * Description  :
 */
@Data
public class OcrRecordEntity {

    private Long id;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer status;

    private String invoiceData;
}
