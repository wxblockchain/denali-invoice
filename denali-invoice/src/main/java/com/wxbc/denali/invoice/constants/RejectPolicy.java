package com.wxbc.denali.invoice.constants;

import lombok.AllArgsConstructor;

/**
 * scaffold
 * Date         : 2021/12/27 19:25
 * Jdk          : 1.8
 *
 * @author : chen cheng
 * Description  :
 */
@AllArgsConstructor
public enum RejectPolicy {
    /**
     * 拒绝-抛异常 默认 @see ThreadPoolExecutor.AbortPolicy()
     */
    REJECT(0),

    /**
     * 丢弃 @see ThreadPoolExecutor.DiscardPolicy()
     */
    DISCARD(1),

    /**
     * 丢弃最老 @see ThreadPoolExecutor.DiscardOldestPolicy()
     */
    DISCARD_OLD(2),

    /**
     * 调用者执行 @see ThreadPoolExecutor.CallerRunsPolicy()
     */
    CALLER_RUN(3),


    ;

    private int policy;

    public int value() {
        return this.policy;
    }

    public static RejectPolicy of(int value) {
        RejectPolicy[] policies = RejectPolicy.values();
        for(RejectPolicy policy : policies) {
            if(policy.value() == value) {
                return policy;
            }
        }
        return RejectPolicy.REJECT;
    }
}
