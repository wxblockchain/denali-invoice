package com.wxbc.denali.invoice.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.wxbc.denali.invoice.util.JsonUtil;
import com.wxbc.denali.vo.Response;
import com.wxbc.denali.vo.ReturnCode;
import com.wxbc.denali.invoice.bean.RubanAccount;
import com.wxbc.denali.invoice.bean.constants.CommonConst;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.Assert;
import org.springframework.web.servlet.support.WebContentGenerator;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Base64;
import java.util.Objects;

/**
 * @author xiaoxing
 * @date 2023/2/27
 */
@WebFilter
@Slf4j
public class RubanFilter implements Filter {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {

    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpServletRequest = (HttpServletRequest) request;

        // 是否为ruban请求
        String rubanHeaderName = httpServletRequest.getHeader(CommonConst.GW_RUBAN_NAME);
        if (StringUtils.isBlank(rubanHeaderName)) {
            chain.doFilter(request, response);
            return;
        }

        // 请求头数据解析
        String accountContextJson = getAccountContextJson(httpServletRequest);

        String method = httpServletRequest.getMethod();
        if (WebContentGenerator.METHOD_POST.equals(method) && StringUtils.isNotEmpty(accountContextJson)) {
            doPost(httpServletRequest, response, chain, accountContextJson);
        } else {
            chain.doFilter(request, response);
        }
    }

    /**
     * 统一处理Post请求
     * 将ruban中配置的参数设置到body中
     * @param request
     * @param response
     * @param chain
     * @param accountContextJson
     */
    private void doPost(HttpServletRequest request, ServletResponse response, FilterChain chain, String accountContextJson) throws ServletException, IOException {
        RubanRequestWrapper rubanRequestWrapper = new RubanRequestWrapper(request);
        try{
            RubanAccount account = JsonUtil.jsonStr2Object(accountContextJson, RubanAccount.class);
            log.info("account::{}", account);

            Assert.isTrue(StringUtils.isNotEmpty(account.getConfig()), ReturnCode.MISSING_CONFIG.getDesc());

            // 获取参数
            ObjectNode jsonObject = mapper.readValue(account.getConfig(), ObjectNode.class);
            String accessKey = "";
            if (Objects.nonNull(jsonObject) && jsonObject.hasNonNull(CommonConst.ACCESS_KEY)) {
                accessKey = jsonObject.get(CommonConst.ACCESS_KEY).asText();
            }

            // 获取请求参数
            ObjectNode json = mapper.readValue(rubanRequestWrapper.getBody(), ObjectNode.class);
            if(rubanRequestWrapper.getBody().length()<= 10480){
                log.info("request body before::{}", json);
            }
            // 应用信息加入到请求参数中，兼容
            if (StringUtils.isNotEmpty(accessKey)) {
                json.put(CommonConst.ACCESS_KEY, accessKey);
            }
            if(rubanRequestWrapper.getBody().length()<= 10480){
                log.info("request body after::{}", json);
            }
            rubanRequestWrapper.setBody(json.toString());
        } catch (Exception e) {
            if (e instanceof MismatchedInputException) {
                log.error("MismatchedInputException::", e);
                dispatchException(response, ReturnCode.REQUEST_FAILED, e.getMessage());
            } else {
                dispatchException(response, e);
            }
        }

        chain.doFilter(rubanRequestWrapper, response);
    }

    private String getAccountContextJson(HttpServletRequest httpServletRequest) {
        String contextHeaderName = httpServletRequest.getHeader(CommonConst.GW_CONTEXT_NAME);
        String accountContextJson;
        if (StringUtils.isBlank(contextHeaderName)) {
            accountContextJson = httpServletRequest.getHeader(CommonConst.GW_ACCOUNT_CONTEXT);
        } else {
            accountContextJson = httpServletRequest.getHeader(contextHeaderName);
        }
        try {
            if (StringUtils.isNoneBlank(accountContextJson)) {
                if (!accountContextJson.startsWith(CommonConst.PREFIX)) {
                    accountContextJson = new String(Base64.getDecoder().decode(accountContextJson));
                }
            }
        } catch (Exception var8) {
            log.error("参数解析错误,参数:{}", accountContextJson, var8);
        }
        return accountContextJson;
    }

    protected void dispatchException(ServletResponse response, Exception e) throws IOException {
        log.error("dispatchException::", e);
        dispatchException(response, ReturnCode.REQUEST_FAILED, e.getMessage());
    }

    protected void dispatchException(ServletResponse response, ReturnCode iReturnCode, String data) throws IOException {
        response.setContentType(CommonConst.CONTENT_TYPE);
        PrintWriter writer = response.getWriter();
        Response failResponse = Response.of(iReturnCode);
        if(org.springframework.util.StringUtils.hasLength(data)){
            failResponse.setReturnDesc(data);
        }
        writer.write(JsonUtil.Object2String(failResponse));
        writer.flush();
        IOUtils.closeQuietly(writer);
    }

    @Override
    public void destroy() {

    }


}
