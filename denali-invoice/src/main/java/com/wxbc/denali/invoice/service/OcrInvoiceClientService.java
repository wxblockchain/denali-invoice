package com.wxbc.denali.invoice.service;

import com.fapiao.neon.client.in.impl.OcrInvoiceClientImpl;
import com.fapiao.neon.config.NeonConfiguration;
import com.fapiao.neon.config.Profile;
import com.fapiao.neon.model.CallResult;
import com.fapiao.neon.model.Entity;
import com.fapiao.neon.model.in.OcrResultInfo;
import com.fapiao.neon.param.MultiParamBody;
import com.fapiao.neon.param.in.CommonParamBody;
import com.wxbc.denali.invoice.bean.constants.NacosConfigPara;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.environment.EnvironmentChangeEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;

/**
 * @company: 万向区块链
 * @description
 * @author: lixingxing
 * @create: 2020-12-10 14:42
 **/
@Service
public class OcrInvoiceClientService {

    @Autowired
    private NacosConfigPara configPara;

    private OcrInvoiceClientImpl ocrInvoiceClientImpl;

    @PostConstruct
    public void init(){
        NeonConfiguration configuration = new NeonConfiguration();
        configuration.setProfile(Profile.PRODUCT);
        configuration.setClientId(configPara.getClientId());
        configuration.setClientSecret(configPara.getSecret());
        this.ocrInvoiceClientImpl=new OcrInvoiceClientImpl(configuration);
    }

    public CallResult<Entity> recognizeTickets(MultiParamBody multiParamBody){
        return ocrInvoiceClientImpl.recognizeTickets(multiParamBody);
    }

    public CallResult<OcrResultInfo> recognizeResult(CommonParamBody commonParamBody){
        return ocrInvoiceClientImpl.recognizeResult(commonParamBody);
    }

    /**
     * 加上此方法就可以在nacos更新配置后重新刷新相应的方法
     * @param event
     */
    @EventListener
    public void onRefreshScopeRefreshed(final EnvironmentChangeEvent event) {
        for(String key:event.getKeys()){
            if(key.equals("denali.invoice.clientId")
                    ||key.equals("denali.invoice.secret")){
                  init();
            }
        }
    }


}
