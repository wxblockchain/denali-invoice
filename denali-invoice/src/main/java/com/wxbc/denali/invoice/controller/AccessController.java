package com.wxbc.denali.invoice.controller;

import com.wxbc.denali.vo.Response;
import com.wxbc.denali.invoice.bean.request.AccessKeyCreateRequest;
import com.wxbc.denali.invoice.bean.request.AccessKeyDeleteRequest;
import com.wxbc.denali.invoice.bean.response.AccessKeyCreateResponse;
import com.wxbc.denali.invoice.bean.response.AccessKeyListResponse;
import com.wxbc.denali.invoice.service.AccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * @author xiangchaolei
 */
@Controller
@RequestMapping("/access")
@RequiredArgsConstructor
public class AccessController {

    private final AccessService accessService;

    @RequestMapping(value = "/index",
            method = RequestMethod.GET)
    public String index(){
        return "access/index";
    }


    @ResponseBody
    @RequestMapping(value = "/key/list", method = RequestMethod.POST)
    public Response<List<AccessKeyListResponse>> list(){
        return accessService.list();
    }

    @ResponseBody
    @RequestMapping(value = "/key/create", method = RequestMethod.POST)
    public Response<AccessKeyCreateResponse> create(@RequestBody AccessKeyCreateRequest request){
        return accessService.create(request);
    }

    @ResponseBody
    @RequestMapping(value = "/key/delete", method = RequestMethod.POST)
    public Response<Void> delete(@RequestBody AccessKeyDeleteRequest request){
        return accessService.delete(request);
    }
}
