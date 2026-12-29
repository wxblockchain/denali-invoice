package com.wxbc.denali.invoice.controller;

import com.wxbc.denali.vo.Response;
import com.wxbc.denali.vo.request.InvoiceCheckRequest;
import com.wxbc.denali.invoice.bean.response.statistics.DashboardResponse;
import com.wxbc.denali.invoice.service.StatisticsService;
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
@RequestMapping(value = "/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @RequestMapping(value = "/index",
            method = RequestMethod.GET)
    public String index(){
        return "statistics/index";
    }

    @ResponseBody
    @RequestMapping(value = "/billable/dashboard",
            method = RequestMethod.POST)
    public Response<List<DashboardResponse>> billableDashboard(){
        return Response.success(statisticsService.billableDashboard());
    }

    @ResponseBody
    @RequestMapping(value = "/count/dashboard",
            method = RequestMethod.POST)
    public Response<List<DashboardResponse>> countDashboard(){
        return Response.success(statisticsService.countDashboard());
    }

    @ResponseBody
    @RequestMapping(value = "/daily/list",
            method = RequestMethod.GET)
    public String dailyList(@RequestBody InvoiceCheckRequest request){
        return "statistics/index";
    }

    @ResponseBody
    @RequestMapping(value = "/monthly/list",
            method = RequestMethod.GET)
    public String monthlyList(@RequestBody InvoiceCheckRequest request){
        return "statistics/index";
    }

    @ResponseBody
    @RequestMapping(value = "/yearly/list",
            method = RequestMethod.GET)
    public String yearlyList(@RequestBody InvoiceCheckRequest request){
        return "statistics/index";
    }
}
