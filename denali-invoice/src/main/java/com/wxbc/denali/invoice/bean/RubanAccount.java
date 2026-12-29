package com.wxbc.denali.invoice.bean;

import lombok.Data;

import java.util.Map;

/**
 * @author xiaoxing
 * @date 2023/2/27
 */
@Data
public class RubanAccount {

    private Long id;

    private String name;

    private String config;

    private Map<String, String> configMap;
}
