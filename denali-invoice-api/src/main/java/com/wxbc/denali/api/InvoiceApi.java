package com.wxbc.denali.api;

import com.wxbc.denali.vo.Response;
import com.wxbc.denali.vo.reponse.InvoiceCheckResponse;
import com.wxbc.denali.vo.reponse.InvoiceOcrRes;
import com.wxbc.denali.vo.request.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.validation.Valid;
import java.util.List;


/**
 * @Author : lixingixng
 * @Date : 2023-04-03 15:02
 * @Description :
 */
public interface InvoiceApi {

    @ApiOperation("国票通发票查验接口")
    @RequestMapping(method = RequestMethod.POST, value = "/invoice/check")
    Response<InvoiceCheckResponse> check(@RequestBody InvoiceCheckRequest request);


    @ApiOperation("国票通发票批量查验接口")
    @RequestMapping(method = RequestMethod.POST, value = "/invoice/checkList")
    Response<List<InvoiceCheckResponse>> checkList(@RequestBody List<InvoiceCheckRequest> request);

    @ApiOperation("国票通发票ocr接口(返回json格式发票数据)")
    @RequestMapping(method = RequestMethod.POST, value = "/invoice/ocr")
    Response ocr( @RequestBody InvoiceOcrRequest request) throws InterruptedException;

    @ApiOperation("合合发票ocr接口(返回json格式发票数据)")
    @RequestMapping(method = RequestMethod.POST,value = "/invoice/hehe/ocr")
    Response heheOcr(@Valid @RequestBody InvoiceHeheOcrRequest request)  throws Exception;

    @ApiOperation("发票异步识别")
    @RequestMapping(method = RequestMethod.POST,value = "/invoice/async/ocr")
    Response<Long> asyncOcr(@Valid @RequestBody InvoiceHeheOcrRequest request);

    @ApiOperation("发票识别结果")
    @PostMapping("/invoice/async/ocr-result")
    Response<List<InvoiceOcrRes>> asyncOcrResult(@RequestBody InvoiceOcrResultRequest request);

    @ApiOperation("合合通发票ocr接口(返回json格式发票数据)")
    @RequestMapping(method = RequestMethod.POST,value = "/invoice/hehe/check")
    Response heheChk(@Valid @RequestBody InvoiceHeheCheckRequest request)  throws Exception;
}
