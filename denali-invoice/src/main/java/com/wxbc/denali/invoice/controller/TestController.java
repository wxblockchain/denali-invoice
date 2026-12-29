package com.wxbc.denali.invoice.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * @author xiangchaolei
 */
@Controller
@RequestMapping(value = "/test")
public class TestController {

    @RequestMapping(value = "/index",
            method = RequestMethod.GET)
    public String index(){
        return "test/index";
    }

}
