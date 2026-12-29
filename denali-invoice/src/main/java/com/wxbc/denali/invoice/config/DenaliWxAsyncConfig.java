package com.wxbc.denali.invoice.config;


import com.wxbc.denali.invoice.constants.AsyncConstants;
import com.wxbc.denali.invoice.constants.RejectPolicy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * scaffold description
 * ProjectName  : scaffold
 * Date         : 2021/8/23 下午5:35
 * Jdk          : 1.8
 *
 * @author : chen cheng
 */
@Component
@Slf4j
public class DenaliWxAsyncConfig {

    @Autowired
    private DenaliAsyncSettings denaliAsyncSettings;


    @Bean(AsyncConstants.ThreadPoolName)
    public Executor wxAsyncExecutor() {
        log.info("create wxbase thread pool, core:{}, max:{}, queue:{}", denaliAsyncSettings.getCoreSize(),
                denaliAsyncSettings.getMaxPoolSize(), denaliAsyncSettings.getQueueCapacity());
        int coreSize = Math.min(denaliAsyncSettings.getCoreSize(), denaliAsyncSettings.getMaxPoolSize());

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        //核心线程数
        executor.setCorePoolSize(coreSize);
        //最大线程数
        executor.setMaxPoolSize(denaliAsyncSettings.getMaxPoolSize());
        //队列大小
        executor.setQueueCapacity(denaliAsyncSettings.getQueueCapacity());
        //活跃检测时间
        executor.setKeepAliveSeconds(60);
        //线程名前缀
        executor.setThreadNamePrefix(AsyncConstants.ThreadPoolName);
        switch (RejectPolicy.of(denaliAsyncSettings.getRejectPolicy())) {
            case DISCARD:
                executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardPolicy());
                break;
            case DISCARD_OLD:
                executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardOldestPolicy());
                break;
            case CALLER_RUN:
                executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
                break;
            case REJECT:
            default:
                executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
                break;
        }
        //等待所有任务结束再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        //执行初始化
        executor.initialize();
        return executor;
    }
}
