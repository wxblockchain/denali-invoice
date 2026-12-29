package com.wxbc.denali.invoice.mapper;

import com.wxbc.denali.invoice.bean.entity.AccessKey;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface AccessMapper {

    @Select("select access_key accessKey, service_name serviceName from access_key")
    List<AccessKey> selectAccessKeyList();

    @Select("select id , access_key accessKey, service_name serviceName\n" +
            " from access_key \n" +
            "where service_name = #{serviceName}\n" +
            "and status = '1'")
    AccessKey selectActiveAccessKeyByServiceName(@Param("serviceName") String serviceName);

    @Select("select id, access_key accessKey, service_name serviceName from access_key where id = #{id}")
    AccessKey selectAccessKeyById(@Param("id") Integer id);

    @Select("select id, access_key accessKey, service_name serviceName from access_key where access_key = #{accessKey} and status = '1'")
    AccessKey selectActiveAccessKeyByAccessKey(@Param("accessKey") String accessKey);

    @Update("update access_key\n" +
            "set\n" +
            "status = #{accessKey.status}\n" +
            "where id = #{accessKey.id}")
    void updateAccessKeyById(@Param("accessKey") AccessKey accessKey);

    @Insert("insert into access_key (access_key , service_name, status) values (#{accessKey.accessKey},#{accessKey.serviceName},#{accessKey.status})")
    void insertAccessKey(@Param("accessKey") AccessKey accessKey);
}
