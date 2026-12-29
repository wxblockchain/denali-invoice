package com.wxbc.denali.invoice.bean.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xiangchaolei
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccessKey {
    private Integer id;
    private String accessKey;
    private String serviceName;
    private String status;
}
