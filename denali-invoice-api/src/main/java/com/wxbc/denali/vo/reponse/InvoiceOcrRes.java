package com.wxbc.denali.vo.reponse;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * service-vena
 *
 * @author : chen cheng
 * Date         : 2023/7/5 9:21
 * Jdk          : 1.8
 * Description  :
 */
@Data
public class InvoiceOcrRes {

    @ApiModelProperty("任务id")
    private Long taskId;

    @ApiModelProperty("任务状态,0-处理中,1-识别成功,2-识别失败")
    private int taskStatus;

    @ApiModelProperty("发票识别结果")
    private Map<String, Object> invoiceMap;
}
