package com.wxbc.denali.invoice.service;

import com.wxbc.denali.invoice.constants.AsyncConstants;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * denali-invoice
 *
 * @author : chen cheng
 * Date         : 2023/7/5 19:22
 * Jdk          : 1.8
 * Description  :
 */
@Service
public class AsyncService {


    @Async(AsyncConstants.ThreadPoolName)
    public void asyncExecute(Func func) {
        func.execute();
    }
}



interface Func {
    void execute();
}