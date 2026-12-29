package com.wxbc.denali.invoice.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * scaffold description
 * ProjectName  : scaffold
 * Date         : 2021/8/23 下午5:37
 * Jdk          : 1.8
 *
 * @author : chen cheng
 */
@Configuration
@ConfigurationProperties(prefix = "wx.async.pool")
@Slf4j
@Data
public class DenaliAsyncSettings {

    //核心线程数
    private int coreSize;

    //最大线程数
    private int maxPoolSize  = 20;

    //队列最大值
    private int queueCapacity = 100;

    //拒绝策略
    //0-ThreadPoolExecutor.AbortPolicy()
    //1-ThreadPoolExecutor.DiscardPolicy()
    //2-ThreadPoolExecutor.DiscardOldestPolicy()
    //3-ThreadPoolExecutor.CallerRunsPolicy()
    private int rejectPolicy;


    public DenaliAsyncSettings() {
        int cpus = Runtime.getRuntime().availableProcessors();
        log.info(">>cpu cores:{}<<", cpus);
        this.coreSize = cpus * 2;
    }

}
