package com.wxbc.denali.invoice.mapper;

import com.wxbc.denali.invoice.bean.entity.OcrRecordEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * denali-invoice
 *
 * @author : chen cheng
 * Date         : 2023/7/5 19:14
 * Jdk          : 1.8
 * Description  :
 */
public interface OcrMapper {

    @Insert("insert into `ocr_record`(`id`,`invoice_data`)values(#{entity.id},#{entity.invoiceData}) ")
    int insertOcrRecord(@Param("entity") OcrRecordEntity entity);

    @Update("update `ocr_record` set `status` = #{entity.status}, `invoice_data` = #{entity.invoiceData} where id = #{entity.id}")
    int updateOcrRecord(@Param("entity") OcrRecordEntity entity);

    @Select("<script>" +
            " select * from `ocr_record` " +
            " where id in " +
            " <foreach item='item' open='(' close=')' separator=',' collection='list'>" +
            " #{item}" +
            " </foreach>" +
            "</script>")
    List<OcrRecordEntity> listById(@Param("list") List<Long> idList);
}
