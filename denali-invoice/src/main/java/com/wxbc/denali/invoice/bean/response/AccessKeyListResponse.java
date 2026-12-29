package com.wxbc.denali.invoice.bean.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author xiangchaolei
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccessKeyListResponse {
    private Integer id;
    private String accessKey;
    private String serviceName;
    private String status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date lastCheckTime;
}
