package com.wxbc.denali.invoice.service;

import com.wxbc.denali.invoice.bean.response.statistics.DashboardResponse;
import com.wxbc.denali.invoice.mapper.InvoiceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author xiangchaolei
 */
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final InvoiceMapper invoiceMapper;

    public List<DashboardResponse> billableDashboard(){
        return invoiceMapper.selectBillableDashboard();
    }

    public List<DashboardResponse> countDashboard(){
        return invoiceMapper.selectCountDashboard();
    }
}
