package com.wxbc.denali.invoice.bean.response.statistics;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * @author xiangchaolei
 */
@Data
public class DashboardResponse {
    private String serviceName;
    private Integer yearlySuccess;
    private Integer yearlyFailure;
    private Integer monthlySuccess;
    private Integer monthlyFailure;
    private Integer weeklySuccess;
    private Integer weeklyFailure;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date lastCheckTime;
}
