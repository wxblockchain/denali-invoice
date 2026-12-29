package com.wxbc.denali.invoice.service;

import com.wxbc.denali.vo.Response;
import com.wxbc.denali.invoice.bean.entity.AccessKey;
import com.wxbc.denali.invoice.bean.request.AccessKeyCreateRequest;
import com.wxbc.denali.invoice.bean.request.AccessKeyDeleteRequest;
import com.wxbc.denali.invoice.bean.response.AccessKeyCreateResponse;
import com.wxbc.denali.invoice.bean.response.AccessKeyListResponse;
import com.wxbc.denali.invoice.mapper.AccessMapper;
import com.wxbc.denali.invoice.mapper.InvoiceMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author xiangchaolei
 */
@Service
@RequiredArgsConstructor
public class AccessService {

    @Value("${wx.denali.invoice-check.key.size}")
    private Integer keySize;

    private final AccessMapper accessMapper;
    private final InvoiceMapper invoiceMapper;

    public Response<List<AccessKeyListResponse>> list(){
        return Response.success(invoiceMapper.selectAccessKeyList());
    }

    public Response<AccessKeyCreateResponse> create(AccessKeyCreateRequest request){
        AccessKey accessKey = accessMapper.selectActiveAccessKeyByServiceName(request.getServiceName());
        if(null!= accessKey){
            return Response.fail("已为该服务创建Access Key");
        }
        AccessKeyCreateResponse response = new AccessKeyCreateResponse();
        String key = RandomStringUtils.randomAlphanumeric(keySize);
        response.setServiceName(request.getServiceName());
        response.setKey(key);
        accessMapper.insertAccessKey(AccessKey.builder().accessKey(key).status("1").serviceName(request.getServiceName()).build());
        return Response.success(response);
    }

    public Response<Void> delete(AccessKeyDeleteRequest request){
        AccessKey accessKey = accessMapper.selectAccessKeyById(request.getId());
        if(null== accessKey){
            return Response.success();
        }
        accessKey.setStatus("0");
        accessMapper.updateAccessKeyById(accessKey);
        return Response.success();
    }
}
