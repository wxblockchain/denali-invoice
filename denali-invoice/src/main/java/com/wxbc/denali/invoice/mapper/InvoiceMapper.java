package com.wxbc.denali.invoice.mapper;

import com.wxbc.denali.invoice.bean.entity.InvoiceCheckRecord;
import com.wxbc.denali.invoice.bean.response.AccessKeyListResponse;
import com.wxbc.denali.invoice.bean.response.statistics.DashboardResponse;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface InvoiceMapper {

    @Insert("INSERT INTO invoice_check_record\n" +
            "(\n" +
            "`success`, `data`, `check_time`, `service_name`, `billable`, `invoice_code`, `invoice_number`, `billing_date`)\n" +
            "VALUES\n" +
            "(\n" +
            "#{record.success}, #{record.data}, #{record.checkTime}, #{record.serviceName},\n" +
            "#{record.billable}, #{record.invoiceCode}, #{record.invoiceNumber}, #{record.billingDate})\n")
    void insertInvoiceCheckRecord(@Param("record")InvoiceCheckRecord record);

    @Select("select r.serviceName, \n" +
            "ys.yearlySuccess, yf.yearlyFailure,\n" +
            "ms.monthlySuccess, mf.monthlyFailure,\n" +
            "ws.weeklySuccess, wf.weeklyFailure,\n" +
            "ck.lastCheckTime\n" +
            "from \n" +
            "(select distinct service_name serviceName from access_key) r \n" +
            "left join\n" +
            "(SELECT \n" +
            "    service_name serviceName,\n" +
            "    SUM(success) yearlySuccess,\n" +
            "    max(check_time) lastCheckTime\n" +
            "FROM\n" +
            "    invoice_check_record\n" +
            "WHERE\n" +
            "    check_time >= DATE_SUB(CURDATE(), INTERVAL 1 YEAR) and success = 1\n" +
            "GROUP BY service_name ) ys on ys.serviceName = r.serviceName\n" +
            "left join \n" +
            "(SELECT \n" +
            "    service_name serviceName,\n" +
            "    SUM(NOT success) yearlyFailure\n" +
            "FROM\n" +
            "    invoice_check_record\n" +
            "WHERE\n" +
            "    check_time >= DATE_SUB(CURDATE(), INTERVAL 1 YEAR) and success = 0\n" +
            "GROUP BY service_name ) yf on yf.serviceName = r.serviceName\n" +
            "\n" +
            "\n" +
            "left join\n" +
            "(SELECT \n" +
            "    service_name serviceName,\n" +
            "    SUM(success) monthlySuccess\n" +
            "FROM\n" +
            "    invoice_check_record\n" +
            "WHERE\n" +
            "    check_time >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH) and success = 1\n" +
            "GROUP BY service_name ) ms on ms.serviceName = r.serviceName\n" +
            "left join \n" +
            "(SELECT \n" +
            "    service_name serviceName,\n" +
            "    SUM(NOT success) monthlyFailure\n" +
            "FROM\n" +
            "    invoice_check_record\n" +
            "WHERE\n" +
            "    check_time >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH) and success = 0\n" +
            "GROUP BY service_name ) mf on mf.serviceName = r.serviceName\n" +
            "\n" +
            "\n" +
            "left join\n" +
            "(SELECT \n" +
            "    service_name serviceName,\n" +
            "    SUM(success) weeklySuccess\n" +
            "FROM\n" +
            "    invoice_check_record\n" +
            "WHERE\n" +
            "    check_time >= DATE_SUB(CURDATE(), INTERVAL 1 YEAR) and success = 1\n" +
            "GROUP BY service_name ) ws on ws.serviceName = r.serviceName\n" +
            "left join \n" +
            "(SELECT \n" +
            "    service_name serviceName,\n" +
            "    SUM(NOT success) weeklyFailure\n" +
            "FROM\n" +
            "    invoice_check_record\n" +
            "WHERE\n" +
            "    check_time >= DATE_SUB(CURDATE(), INTERVAL 1 YEAR) and success = 0\n" +
            "GROUP BY service_name ) wf on wf.serviceName = r.serviceName\n" +
            "\n" +
            "left join \n" +
            "(SELECT \n" +
            "    service_name serviceName,\n" +
            "    MAX(check_time) lastCheckTime\n" +
            "FROM\n" +
            "    invoice_check_record\n" +
            "GROUP BY service_name ) ck on ck.serviceName = r.serviceName")
    List<DashboardResponse> selectCountDashboard();

    @Select("select r.serviceName, \n" +
            "ys.yearlySuccess, yf.yearlyFailure,\n" +
            "ms.monthlySuccess, mf.monthlyFailure,\n" +
            "ws.weeklySuccess, wf.weeklyFailure,\n" +
            "ck.lastCheckTime\n" +
            "from \n" +
            "(select distinct service_name serviceName from access_key) r \n" +
            "left join\n" +
            "(SELECT \n" +
            "    service_name serviceName,\n" +
            "    SUM(billable) yearlySuccess,\n" +
            "    max(check_time) lastCheckTime\n" +
            "FROM\n" +
            "    invoice_check_record\n" +
            "WHERE\n" +
            "    check_time >= DATE_SUB(CURDATE(), INTERVAL 1 YEAR) and success = 1\n" +
            "GROUP BY service_name ) ys on ys.serviceName = r.serviceName\n" +
            "left join \n" +
            "(SELECT \n" +
            "    service_name serviceName,\n" +
            "    SUM(billable) yearlyFailure\n" +
            "FROM\n" +
            "    invoice_check_record\n" +
            "WHERE\n" +
            "    check_time >= DATE_SUB(CURDATE(), INTERVAL 1 YEAR) and success = 0\n" +
            "GROUP BY service_name ) yf on yf.serviceName = r.serviceName\n" +
            "\n" +
            "\n" +
            "left join\n" +
            "(SELECT \n" +
            "    service_name serviceName,\n" +
            "    SUM(billable) monthlySuccess\n" +
            "FROM\n" +
            "    invoice_check_record\n" +
            "WHERE\n" +
            "    check_time >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH) and success = 1\n" +
            "GROUP BY service_name ) ms on ms.serviceName = r.serviceName\n" +
            "left join \n" +
            "(SELECT \n" +
            "    service_name serviceName,\n" +
            "    SUM(billable) monthlyFailure\n" +
            "FROM\n" +
            "    invoice_check_record\n" +
            "WHERE\n" +
            "    check_time >= DATE_SUB(CURDATE(), INTERVAL 1 MONTH) and success = 0\n" +
            "GROUP BY service_name ) mf on mf.serviceName = r.serviceName\n" +
            "\n" +
            "\n" +
            "left join\n" +
            "(SELECT \n" +
            "    service_name serviceName,\n" +
            "    SUM(billable) weeklySuccess\n" +
            "FROM\n" +
            "    invoice_check_record\n" +
            "WHERE\n" +
            "    check_time >= DATE_SUB(CURDATE(), INTERVAL 1 YEAR) and success = 1\n" +
            "GROUP BY service_name ) ws on ws.serviceName = r.serviceName\n" +
            "left join \n" +
            "(SELECT \n" +
            "    service_name serviceName,\n" +
            "    SUM(billable) weeklyFailure\n" +
            "FROM\n" +
            "    invoice_check_record\n" +
            "WHERE\n" +
            "    check_time >= DATE_SUB(CURDATE(), INTERVAL 1 YEAR) and success = 0\n" +
            "GROUP BY service_name ) wf on wf.serviceName = r.serviceName\n" +
            "\n" +
            "left join \n" +
            "(SELECT \n" +
            "    service_name serviceName,\n" +
            "    MAX(check_time) lastCheckTime\n" +
            "FROM\n" +
            "    invoice_check_record\n" +
            "GROUP BY service_name ) ck on ck.serviceName = r.serviceName")
    List<DashboardResponse> selectBillableDashboard();

    @Select("SELECT \n" +
            "    k.id,\n" +
            "    k.access_key,\n" +
            "    k.service_name,\n" +
            "    k.status,\n" +
            "    MAX(check_time) lastCheckTime\n" +
            "FROM\n" +
            "    access_key k\n" +
            "        left JOIN\n" +
            "    invoice_check_record i ON k.service_name = i.service_name\n" +
            "GROUP BY k.service_name , k.access_key , k.id order by k.service_name asc, k.status desc")
    List<AccessKeyListResponse> selectAccessKeyList();

    @Select("select * from invoice_check_record \n" +
            "where invoice_code = #{invoiceCode}\n" +
            " and invoice_number = #{invoiceNumber}\n" +
            " and check_time like concat(#{checkDate}, '%')")
    List<InvoiceCheckRecord> selectRecordByCodeAndNumberAndCheckDate(@Param("invoiceCode")String invoiceCode,
                                                                 @Param("invoiceNumber")String invoiceNumber,
                                                                 @Param("checkDate")String checkDate);

    @Select("select * from invoice_check_record \n" +
            "where invoice_code = #{invoiceCode}\n" +
            " and invoice_number = #{invoiceNumber}\n" +
            " and check_time like concat(#{checkMonth}, '%') ")
    List<InvoiceCheckRecord> selectRecordByCodeAndNumberAndCheckMonth(@Param("invoiceCode")String invoiceCode,
                                                                       @Param("invoiceNumber")String invoiceNumber,
                                                                       @Param("checkMonth")String checkMonth);

    @Select("select * from invoice_check_record \n" +
            "where invoice_code = #{invoiceCode}\n" +
            " and invoice_number = #{invoiceNumber}\n" +
            " and check_time > #{checkMonth} ")
    List<InvoiceCheckRecord> selectRecordByCodeAndNumberAfterCheckMonth(@Param("invoiceCode")String invoiceCode,
                                                                      @Param("invoiceNumber")String invoiceNumber,
                                                                      @Param("checkMonth")String checkMonth);
}
