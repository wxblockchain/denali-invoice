package com.wxbc.denali.invoice.bean.constants;

import lombok.Data;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

@Data
@Component
@RefreshScope
public class NacosConfigPara {

    @Value("${denali.invoice.clientId:}")
    private String clientId;

    @Value("${denali.invoice.secret:}")
    private String secret;

    @Value("${denali.hehe.ocr.url:}")
    private String ocrUrl;

    @Value("${denali.hehe.chk.url:}")
    private String chkUrl;

    @Value("${denali.hehe.appId:}")
    private String appId;

    @Value("${denali.hehe.secretCode:}")
    private String secretCode;

    @Value("${ocr.wait.retry.count:3}")
    private int ocrWaitRetryCount;

    @Value("${ocr.wait.time.millsecond:1500}")
    private long ocrWaitTimeMillSecond;

}
