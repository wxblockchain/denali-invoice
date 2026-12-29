package com.wxbc.denali.vo.request;

import lombok.Data;

import java.util.List;

/**
 * denali-invoice
 *
 * @author : chen cheng
 * Date         : 2023/7/7 10:53
 * Jdk          : 1.8
 * Description  :
 */
@Data
public class InvoiceOcrResultRequest {

    private List<Long> taskIdList;
}
