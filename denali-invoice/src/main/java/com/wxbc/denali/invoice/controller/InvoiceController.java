package com.wxbc.denali.invoice.controller;

import com.wxbc.denali.invoice.util.JsonUtil;
import com.wxbc.denali.vo.Response;
import com.wxbc.denali.vo.reponse.InvoiceOcrRes;
import com.wxbc.denali.vo.request.*;
import com.wxbc.denali.vo.reponse.InvoiceCheckResponse;
import com.wxbc.denali.invoice.service.InvoiceService;
import io.micrometer.core.annotation.Timed;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.*;

/**
 * @author xiangchaolei
 */
@Slf4j
@RestController
@RequestMapping("/invoice")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;

    @ResponseBody
    @RequestMapping(value = "/check",
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Timed(value = "invoice.check")
    public Response<InvoiceCheckResponse> check(@Valid @RequestBody InvoiceCheckRequest request){
        return invoiceService.check(request);
    }

    @ResponseBody
    @RequestMapping(value = "/checkList",
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Timed(value = "invoice.check")
    public Response<List<InvoiceCheckResponse>> checkList(@Valid @RequestBody List<InvoiceCheckRequest> request){
        return invoiceService.checkList(request);
    }

    @ResponseBody
    @RequestMapping(value = "/ocr",
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @Timed(value = "invoice.ocr")
    public Response ocr(@Valid @RequestBody InvoiceOcrRequest request) throws InterruptedException {
         return invoiceService.invoiceOcr(request);
    }

    @ResponseBody
    @PostMapping(value = "/hehe/ocr")
    public Response heheOcr(@Valid @RequestBody InvoiceHeheOcrRequest request, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse)  throws Exception {
        log.info("hehe ocr http request headers:{}", JsonUtil.object2String(getHeaders(httpServletRequest)));
        return  Response.success(invoiceService.heheOcr(request));
    }

    @ResponseBody
    @ApiOperation("发票异步识别")
    @PostMapping( "/async/ocr")
    public Response<Long> asyncOcr(@Valid @RequestBody InvoiceHeheOcrRequest req) {
        return  Response.success(invoiceService.asyncOcr(req));
    }

    @ResponseBody
    @ApiOperation("发票识别结果")
    @PostMapping("/async/ocr-result")
    public Response<List<InvoiceOcrRes>> asyncOcrResult(@RequestBody InvoiceOcrResultRequest request) {
        return Response.success(invoiceService.queryOcrResult(request));
    }

    @ResponseBody
    @PostMapping(value = "/hehe/check")
    public Response heheChk(@Valid @RequestBody InvoiceHeheCheckRequest request)  throws Exception {
        return  Response.success(invoiceService.heheChk(request));
    }

    private static Map<String, String> getHeaders(HttpServletRequest request) {
        Map<String, String> headerMap = new HashMap<>();
        Enumeration<String> enumeration = request.getHeaderNames();
        while (enumeration.hasMoreElements()) {
            String name	= enumeration.nextElement();
            String value = request.getHeader(name);
            headerMap.put(name, value);
        }
        return headerMap;
    }

}
