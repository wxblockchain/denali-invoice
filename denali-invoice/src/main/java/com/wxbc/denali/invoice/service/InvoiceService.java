package com.wxbc.denali.invoice.service;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.fapiao.neon.model.CallResult;
import com.fapiao.neon.model.Entity;
import com.fapiao.neon.model.ExceptionResult;
import com.fapiao.neon.model.in.OcrResultInfo;
import com.fapiao.neon.model.in.inspect.*;
import com.fapiao.neon.param.MultiParamBody;
import com.fapiao.neon.param.in.CommonParamBody;
import com.fapiao.neon.param.in.InvoiceInspectionParamBody;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.wxbc.base.util.JsonUtil;
import com.wxbc.denali.invoice.bean.ExceptionResultEnum;
import com.wxbc.denali.invoice.bean.constants.OcrConstants;
import com.wxbc.denali.invoice.bean.entity.OcrRecordEntity;
import com.wxbc.denali.invoice.mapper.OcrMapper;
import com.wxbc.denali.vo.Response;
import com.wxbc.denali.vo.ReturnCode;
import com.wxbc.denali.invoice.bean.constants.NacosConfigPara;
import com.wxbc.denali.invoice.bean.entity.AccessKey;
import com.wxbc.denali.invoice.bean.entity.InvoiceCheckRecord;
import com.wxbc.denali.invoice.bean.entity.InvoiceOcrInfo;
import com.wxbc.denali.vo.reponse.InvoiceOcrRes;
import com.wxbc.denali.vo.request.*;
import com.wxbc.denali.invoice.bean.response.invoice.*;
import com.wxbc.denali.invoice.mapper.AccessMapper;
import com.wxbc.denali.invoice.mapper.InvoiceMapper;
import com.wxbc.denali.invoice.util.InvoiceTypeUtil;
import com.wxbc.denali.invoice.util.LocalDateUtil;
import com.wxbc.denali.vo.reponse.InvoiceCheckResponse;
import com.wxbc.wave.WaveId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Base64Utils;
import org.springframework.util.CollectionUtils;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author xiangchaolei
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class InvoiceService {

    private final ObjectMapper mapper;
    private final InvoiceMapper invoiceMapper;
    private final AccessMapper accessMapper;

    @Autowired
    private OcrInvoiceClientService ocrInvoiceClientService;

    @Autowired
    private CheckInvoiceClientService checkInvoiceClientService;

    @Autowired
    private NacosConfigPara nacosConfigPara;

    @Autowired
    private OcrMapper ocrMapper;

    @Autowired
    private AsyncService asyncService;

    @Autowired
    private WaveId waveId;

    @Transactional(rollbackFor = Exception.class)
    public Response<InvoiceCheckResponse> check(InvoiceCheckRequest request){
        long beginTime = System.currentTimeMillis();
        log.info("check invoce parameters:{}",JSONObject.toJSONString(request));
        if(StringUtils.isBlank(request.getAccessKey())){
            return Response.fail("Access Key为空");
        }

        AccessKey accessKey = accessMapper.selectActiveAccessKeyByAccessKey(request.getAccessKey());
        if(null== accessKey){
            return Response.fail("未找到与Access Key绑定的服务");
        }

        if(StringUtils.isBlank(request.getTotalAmount())){
            request.setTotalAmount(null);
        }

        if(StringUtils.isBlank(request.getCheckCode())){
            request.setCheckCode(null);
        }

        // 请求参数
        InvoiceInspectionParamBody body = new InvoiceInspectionParamBody();
        BeanUtils.copyProperties(request, body);

        // 返回参数
        CallResult<BaseInvoice> callResult = null;
        try{
            callResult = checkInvoiceClientService.check(body);
        }
        catch(Exception e){
            log.error("invoice check exception:",e);
            return Response.fail(e.getMessage());
        }
        log.info("check invoce return data:{}",JSONObject.toJSONString(callResult));

        // 入库
        saveInvoiceCheckRecord(callResult, accessKey.getServiceName(), request.getInvoiceCode(), request.getInvoiceNumber());


        // 返回
        long endTime = System.currentTimeMillis();
        log.info("check invoce cost time:{}",endTime-beginTime);
        return buildCheckResponse(callResult);
    }

    public Response<List<InvoiceCheckResponse>> checkList(List<InvoiceCheckRequest> request){
        List<InvoiceCheckResponse> resultList=new ArrayList<>();
        AccessKey accessKey = accessMapper.selectActiveAccessKeyByAccessKey(request.get(0).getAccessKey());
       for (InvoiceCheckRequest invoiceCheckRequest:request){
           // 请求参数
           InvoiceInspectionParamBody body = new InvoiceInspectionParamBody();
           BeanUtils.copyProperties(request, body);

           // 返回参数
           CallResult<BaseInvoice> callResult = null;
           try{
               callResult = checkInvoiceClientService.check(body);
           }
           catch(Exception e){
               return Response.fail(e.getMessage());
           }

           // 入库
           saveInvoiceCheckRecord(callResult, accessKey.getServiceName(), invoiceCheckRequest.getInvoiceCode(), invoiceCheckRequest.getInvoiceNumber());

           log.info("check invoce return data:{}",JSONObject.toJSONString(callResult));
           resultList.add(buildInvoiceCheckInfo(callResult));
       }
      return Response.success(resultList);
    }

    private void saveInvoiceCheckRecord(CallResult<BaseInvoice> callResult, String serviceName, String invoiceCode, String invoiceNumber){
        InvoiceCheckRecord record = new InvoiceCheckRecord();
        record.setSuccess(callResult.isSuccess());
        record.setServiceName(serviceName);
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        record.setCheckTime(LocalDateTime.now().format(df));

        if(callResult.isSuccess()){
            try {
                record.setData(mapper.writeValueAsString(callResult.getData()));
                //对于成功查询的结果，需要判断是否计费
                record.setBillable(isSuccessBillable(record, invoiceCode, invoiceNumber, callResult));
                record.setInvoiceCode(callResult.getData().getInvoiceCode());
                record.setInvoiceNumber(callResult.getData().getInvoiceNumber());
                record.setBillingDate(callResult.getData().getBillingDate());
            } catch (JsonProcessingException e) {
                e.printStackTrace();
                record.setData("{\"JsonProcessingException\":\""+e.getMessage()+"\"}");
                //传输出了异常，不计费
                record.setBillable(false);
            }
            invoiceMapper.insertInvoiceCheckRecord(record);
        }
        else{
            ExceptionResult exceptionResult = callResult.getExceptionResult();
            ExceptionResultEnum exceptionResultEnum = ExceptionResultEnum.byCode(exceptionResult.getCode());
            try {
                record.setData(mapper.writeValueAsString(callResult.getExceptionResult()));
                if(exceptionResultEnum!=null){
                    if(exceptionResultEnum.isBillable()){
                        //即使需要计次，也要判断是否当日、当月已经查询过该发票
                        record.setBillable(isSuccessBillable(record, invoiceCode, invoiceNumber, callResult));
                    }
                    else{
                        record.setBillable(false);
                    }
                }
                //未找到异常code对应的枚举值，说明出现了新的枚举值，此时billable置为空待人工判断
                else{
                    record.setBillable(null);
                }
            } catch (JsonProcessingException e) {
                e.printStackTrace();
                //传输出了异常，不计费
                record.setData("{\"JsonProcessingException\":\""+e.getMessage()+"\"}");
                record.setBillable(false);
            }
            record.setInvoiceCode(invoiceCode);
            record.setInvoiceNumber(invoiceNumber);
            invoiceMapper.insertInvoiceCheckRecord(record);
        }
    }

    private InvoiceCheckResponse buildInvoiceCheckInfo(CallResult<BaseInvoice> callResult){
        InvoiceCheckResponse invoiceCheckResponse = new InvoiceCheckResponse();
        if(callResult.isSuccess()){
            BaseInvoice baseInvoice = callResult.getData();
            if(baseInvoice instanceof NormalInvoiceInfo){
                NormalInvoiceInfo normalInvoiceInfo = (NormalInvoiceInfo)baseInvoice;
                NormalInvoiceCheckResponse normalInvoiceCheckResponse = new NormalInvoiceCheckResponse();
                BeanUtils.copyProperties(normalInvoiceInfo, normalInvoiceCheckResponse);
                return normalInvoiceCheckResponse;
            }
            else if(baseInvoice instanceof ENormalInvoiceInfo){
                ENormalInvoiceInfo eNormalInvoiceInfo = (ENormalInvoiceInfo)baseInvoice;
                ENormalInvoiceCheckResponse eNormalInvoiceCheckResponse = new ENormalInvoiceCheckResponse();
                BeanUtils.copyProperties(eNormalInvoiceInfo, eNormalInvoiceCheckResponse);
                return eNormalInvoiceCheckResponse;
            }
            else if(baseInvoice instanceof RollInvoiceInfo){
                RollInvoiceInfo rollInvoiceInfo = (RollInvoiceInfo)baseInvoice;
                RollInvoiceCheckResponse rollInvoiceCheckResponse = new RollInvoiceCheckResponse();
                BeanUtils.copyProperties(rollInvoiceInfo, rollInvoiceCheckResponse);
                return rollInvoiceCheckResponse;
            }
            else if(baseInvoice instanceof SpecialInvoiceInfo){
                SpecialInvoiceInfo specialInvoiceInfo = (SpecialInvoiceInfo)baseInvoice;
                SpecialInvoiceCheckResponse specialInvoiceCheckResponse = new SpecialInvoiceCheckResponse();
                BeanUtils.copyProperties(specialInvoiceInfo, specialInvoiceCheckResponse);
                return specialInvoiceCheckResponse;
            }
            else if(baseInvoice instanceof TollInvoiceInfo){
                TollInvoiceInfo tollInvoiceInfo = (TollInvoiceInfo)baseInvoice;
                TollInvoiceCheckResponse tollInvoiceCheckResponse = new TollInvoiceCheckResponse();
                BeanUtils.copyProperties(tollInvoiceInfo, tollInvoiceCheckResponse);
                return tollInvoiceCheckResponse;
            }
            else if(baseInvoice instanceof TransportInvoiceInfo){
                TransportInvoiceInfo transportInvoiceInfo = (TransportInvoiceInfo)baseInvoice;
                TransportInvoiceCheckResponse transportInvoiceCheckResponse = new TransportInvoiceCheckResponse();
                BeanUtils.copyProperties(transportInvoiceInfo, transportInvoiceCheckResponse);
                return transportInvoiceCheckResponse;
            }
            else if(baseInvoice instanceof UsedCarInvoiceInfo){
                UsedCarInvoiceInfo usedCarInvoiceInfo = (UsedCarInvoiceInfo)baseInvoice;
                UserCarInvoiceCheckResponse userCarInvoiceCheckResponse = new UserCarInvoiceCheckResponse();
                BeanUtils.copyProperties(usedCarInvoiceInfo, userCarInvoiceCheckResponse);
                return userCarInvoiceCheckResponse;
            }else if(baseInvoice instanceof VehicleInvoiceInfo){
                VehicleInvoiceInfo vehicleInvoiceInfo = (VehicleInvoiceInfo)baseInvoice;
                VehicleInvoiceCheckResponse vehicleInvoiceCheckResponse = new VehicleInvoiceCheckResponse();
                BeanUtils.copyProperties(vehicleInvoiceInfo, vehicleInvoiceCheckResponse);
                return vehicleInvoiceCheckResponse;
            }
        }
        else{
            ExceptionResult result = callResult.getExceptionResult();
            BeanUtils.copyProperties(result, invoiceCheckResponse);
        }
        return invoiceCheckResponse;
    }

    private Response<InvoiceCheckResponse> buildCheckResponse(CallResult<BaseInvoice> callResult){
        Response<InvoiceCheckResponse> response = new Response<>();
        InvoiceCheckResponse invoiceCheckResponse = new InvoiceCheckResponse();
        response.setData(invoiceCheckResponse);
        if(callResult.isSuccess()){
            BaseInvoice baseInvoice = callResult.getData();
            if(baseInvoice instanceof NormalInvoiceInfo){
                NormalInvoiceInfo normalInvoiceInfo = (NormalInvoiceInfo)baseInvoice;
                NormalInvoiceCheckResponse normalInvoiceCheckResponse = new NormalInvoiceCheckResponse();
                BeanUtils.copyProperties(normalInvoiceInfo, normalInvoiceCheckResponse);
                response.setData(normalInvoiceCheckResponse);
            }
            else if(baseInvoice instanceof ENormalInvoiceInfo){
                ENormalInvoiceInfo eNormalInvoiceInfo = (ENormalInvoiceInfo)baseInvoice;
                ENormalInvoiceCheckResponse eNormalInvoiceCheckResponse = new ENormalInvoiceCheckResponse();
                BeanUtils.copyProperties(eNormalInvoiceInfo, eNormalInvoiceCheckResponse);
                response.setData(eNormalInvoiceCheckResponse);
            }
            else if(baseInvoice instanceof RollInvoiceInfo){
                RollInvoiceInfo rollInvoiceInfo = (RollInvoiceInfo)baseInvoice;
                RollInvoiceCheckResponse rollInvoiceCheckResponse = new RollInvoiceCheckResponse();
                BeanUtils.copyProperties(rollInvoiceInfo, rollInvoiceCheckResponse);
                response.setData(rollInvoiceCheckResponse);
            }
            else if(baseInvoice instanceof SpecialInvoiceInfo){
                SpecialInvoiceInfo specialInvoiceInfo = (SpecialInvoiceInfo)baseInvoice;
                SpecialInvoiceCheckResponse specialInvoiceCheckResponse = new SpecialInvoiceCheckResponse();
                BeanUtils.copyProperties(specialInvoiceInfo, specialInvoiceCheckResponse);
                response.setData(specialInvoiceCheckResponse);
            }
            else if(baseInvoice instanceof TollInvoiceInfo){
                TollInvoiceInfo tollInvoiceInfo = (TollInvoiceInfo)baseInvoice;
                TollInvoiceCheckResponse tollInvoiceCheckResponse = new TollInvoiceCheckResponse();
                BeanUtils.copyProperties(tollInvoiceInfo, tollInvoiceCheckResponse);
                response.setData(tollInvoiceCheckResponse);
            }
            else if(baseInvoice instanceof TransportInvoiceInfo){
                TransportInvoiceInfo transportInvoiceInfo = (TransportInvoiceInfo)baseInvoice;
                TransportInvoiceCheckResponse transportInvoiceCheckResponse = new TransportInvoiceCheckResponse();
                BeanUtils.copyProperties(transportInvoiceInfo, transportInvoiceCheckResponse);
                response.setData(transportInvoiceCheckResponse);
            }
            else if(baseInvoice instanceof UsedCarInvoiceInfo){
                UsedCarInvoiceInfo usedCarInvoiceInfo = (UsedCarInvoiceInfo)baseInvoice;
                UserCarInvoiceCheckResponse userCarInvoiceCheckResponse = new UserCarInvoiceCheckResponse();
                BeanUtils.copyProperties(usedCarInvoiceInfo, userCarInvoiceCheckResponse);
                response.setData(userCarInvoiceCheckResponse);
            }else if(baseInvoice instanceof VehicleInvoiceInfo){
                VehicleInvoiceInfo vehicleInvoiceInfo = (VehicleInvoiceInfo)baseInvoice;
                VehicleInvoiceCheckResponse vehicleInvoiceCheckResponse = new VehicleInvoiceCheckResponse();
                BeanUtils.copyProperties(vehicleInvoiceInfo, vehicleInvoiceCheckResponse);
                response.setData(vehicleInvoiceCheckResponse);
            } else if(baseInvoice instanceof ENormalInvoiceInfo){
                ENormalInvoiceInfo eNormalInvoiceInfo = (ENormalInvoiceInfo)baseInvoice;
                VehicleInvoiceCheckResponse vehicleInvoiceCheckResponse = new VehicleInvoiceCheckResponse();
                BeanUtils.copyProperties(eNormalInvoiceInfo, vehicleInvoiceCheckResponse);
                response.setData(vehicleInvoiceCheckResponse);
            }else if(baseInvoice instanceof ESpecialInvoiceInfo){
                ESpecialInvoiceInfo eSpecialInvoiceInfo = (ESpecialInvoiceInfo)baseInvoice;
                VehicleInvoiceCheckResponse vehicleInvoiceCheckResponse = new VehicleInvoiceCheckResponse();
                BeanUtils.copyProperties(eSpecialInvoiceInfo, vehicleInvoiceCheckResponse);
                response.setData(vehicleInvoiceCheckResponse);
            }else if(baseInvoice instanceof EVSpecialInvoiceInfo){
                EVSpecialInvoiceInfo evSpecialInvoiceInfo = (EVSpecialInvoiceInfo)baseInvoice;
                VehicleInvoiceCheckResponse vehicleInvoiceCheckResponse = new VehicleInvoiceCheckResponse();
                BeanUtils.copyProperties(evSpecialInvoiceInfo, vehicleInvoiceCheckResponse);
                response.setData(vehicleInvoiceCheckResponse);
            }

            response.setReturnCode(ReturnCode.REQUEST_SUCCESS.getValue());
            response.setReturnDesc(ReturnCode.REQUEST_SUCCESS.getDesc());
        }
        else{
            ExceptionResult result = callResult.getExceptionResult();
            response.setReturnCode(ReturnCode.REQUEST_FAILED.getValue());
            response.setReturnDesc(result.getMessage());
            BeanUtils.copyProperties(result, invoiceCheckResponse);
        }
        return response;
    }

    /**
     * 判断一次成功的查询是否计费
     *
     * 发票份数消耗规则：
     * 1、针对开票日期为当前月份的专、普票，当日查验成功的计入发票份数统计，当日不限次数，次日起若重新查验将再次计入统计。
     * 2、针对当月开具的普票，次月首次查验成功的计入发票统计，后续再次查验不计入发票份数统计；针对当月开具的专票，后续每个月的首次查验成功的计入发票统计。
     *
     * @param record
     * @return
     */
    private boolean isSuccessBillable(InvoiceCheckRecord record, String invoiceCode, String invoiceNumber, CallResult<BaseInvoice> callResult){
        //如果返回了发票信息，可以根据开票日期执行判重逻辑
        if(null!=callResult.getData()){
            BaseInvoice baseInvoice = callResult.getData();
            LocalDate billingDate = LocalDate.parse(callResult.getData().getBillingDate());
            //是当前月份的发票
            if(LocalDateUtil.isDateInCurrentMonth(billingDate)){
                DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                String currentDate = LocalDate.now().format(df);
                //如果当日已经查验，不计次
                List<InvoiceCheckRecord> oldRecords = invoiceMapper.selectRecordByCodeAndNumberAndCheckDate(
                        baseInvoice.getInvoiceCode(),
                        baseInvoice.getInvoiceNumber(),
                        currentDate);
                if(CollectionUtils.isEmpty(oldRecords)){
                    return true;
                }else{
                    return oldRecords.stream().noneMatch(item->(item.getBillable()==null?false:item.getBillable()));
                }

            }
            //非当前月份
            else{
                //是专票
                if(InvoiceTypeUtil.isSpecialInvoice(baseInvoice.getInvoiceType())){
                    //当月是否有查验
                    DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM");
                    String currentMonth = LocalDate.now().format(df);
                    List<InvoiceCheckRecord> oldRecords = invoiceMapper.selectRecordByCodeAndNumberAndCheckMonth(
                            baseInvoice.getInvoiceCode(),
                            baseInvoice.getInvoiceNumber(),
                            currentMonth
                    );
                    //当月没有查验则计次
                    if(CollectionUtils.isEmpty(oldRecords)){
                        return true;
                    }else{
                        return oldRecords.stream().noneMatch(item->(item.getBillable()==null?false:item.getBillable()));
                    }
                }
                //是普票
                if(InvoiceTypeUtil.isNormalInvoice(baseInvoice.getInvoiceType())){
                    //检查普票开票月过去之后，是否有查验记录
                    DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM");
                    String billingMonth = LocalDate.parse(baseInvoice.getBillingDate()).format(df);
                    List<InvoiceCheckRecord> oldRecords = invoiceMapper.selectRecordByCodeAndNumberAfterCheckMonth(
                            baseInvoice.getInvoiceCode(),
                            baseInvoice.getInvoiceNumber(),
                            billingMonth);
                    //次月没有查验则计次
                    if(CollectionUtils.isEmpty(oldRecords)){
                        return true;
                    }else{
                        return oldRecords.stream().noneMatch(item->(item.getBillable()==null?false:item.getBillable()));
                    }
                }
                //发票类型参数异常
                else{
                    return false;
                }
            }
        }
        //如果未返回发票信息，仅作当日去重
        else{
            DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            String currentDate = LocalDate.now().format(df);

            List<InvoiceCheckRecord> oldRecords = invoiceMapper.selectRecordByCodeAndNumberAndCheckDate(
                    invoiceCode,
                    invoiceNumber,
                    currentDate);

            return
                    //如果当日未查验，计次
                    oldRecords.isEmpty()
                    //如果当日已经查验，不计次
                    || oldRecords.stream().noneMatch(InvoiceCheckRecord::getBillable);
        }
    }

    public Response invoiceOcr(InvoiceOcrRequest request) throws InterruptedException {
        //log.info("ocr invoce parameters:{}",JSONObject.toJSONString(request));
        if(StringUtils.isBlank(request.getAccessKey())){
            return Response.fail("Access Key为空");
        }

        AccessKey accessKey = accessMapper.selectActiveAccessKeyByAccessKey(request.getAccessKey());
        if(null== accessKey){
            return Response.fail("未找到与Access Key绑定的服务");
        }
        MultiParamBody multiParamBody=new MultiParamBody();
        multiParamBody.setContent(Base64Utils.decodeFromString(request.getInvoiceBase64Str()));
        multiParamBody.setFileName(request.getFileName());
        CallResult<Entity> callResult= ocrInvoiceClientService.recognizeTickets(multiParamBody);
        log.info("ocr recognize result:{}", JSONObject.toJSONString(callResult));
        if(callResult.isSuccess()){
            CommonParamBody commonParamBody=new CommonParamBody();
            commonParamBody.setRequestId(callResult.getData().getRequestId());
            Response<InvoiceOcrInfo> response=Response.success();
            boolean isRetry=ocrQueryResult(commonParamBody,response);
            if(isRetry){
                for (int i=0;i<nacosConfigPara.getOcrWaitRetryCount();i++){
                    isRetry=ocrQueryResult(commonParamBody,response);
                    if(!isRetry){
                        break;
                    }
                    Thread.sleep(nacosConfigPara.getOcrWaitTimeMillSecond());
                }
            }
            return response;
        }
        return Response.fail("ocr识别异常");
    }

    public Long asyncOcr(InvoiceHeheOcrRequest req) {
        long id = waveId.nextId();
        OcrRecordEntity entity = new OcrRecordEntity();
        entity.setId(id);
        entity.setInvoiceData("");
        ocrMapper.insertOcrRecord(entity);
        asyncService.asyncExecute(() -> {
            try {
                final JSONObject jsonObject = heheOcr(req);
                String json = jsonObject.toJSONString();
                entity.setInvoiceData(json);
                entity.setStatus(OcrConstants.SUCCESS);
            } catch (Exception e) {
                log.error("ocr fail, req:{}, id:{}", req, id, e);
                entity.setStatus(OcrConstants.FAIL);
                entity.setInvoiceData(e.getMessage());
            }
            ocrMapper.updateOcrRecord(entity);
        });
        return id;
    }

    public List<InvoiceOcrRes> queryOcrResult(InvoiceOcrResultRequest req) {
        if(CollectionUtils.isEmpty(req.getTaskIdList())) {
            return Lists.newArrayList();
        }
        final List<OcrRecordEntity> entityList = ocrMapper.listById(req.getTaskIdList());
        if (CollectionUtils.isEmpty(entityList)) {
            return Lists.newArrayList();
        }

        List<InvoiceOcrRes> list = Lists.newArrayList();
        for (OcrRecordEntity entity : entityList) {
            InvoiceOcrRes res = new InvoiceOcrRes();
            res.setTaskId(entity.getId());
            res.setTaskStatus(entity.getStatus());
            if (entity.getStatus() == OcrConstants.SUCCESS) {
                try {
                    res.setInvoiceMap(JsonUtil.jsonStr2Object(entity.getInvoiceData(), Map.class));
                } catch (Exception e) {
                    log.error("convert 2 json error, id:{}, data:{}", entity.getId(), entity.getInvoiceData(), e);
                }
            }
            list.add(res);
        }
        return list;
    }

    public JSONObject heheOcr(InvoiceHeheOcrRequest request) throws Exception  {
        long beginTime = System.currentTimeMillis();
        String url = nacosConfigPara.getOcrUrl();
        String appId = nacosConfigPara.getAppId();
        String secretCode = nacosConfigPara.getSecretCode();
        BufferedReader in = null;
        DataOutputStream out = null;
        String result = "";
        try {
            URL realUrl = new URL(url);
            HttpURLConnection conn = (HttpURLConnection)realUrl.openConnection();
            conn.setRequestProperty("connection", "Keep-Alive");
            conn.setRequestProperty("Content-Type", "application/octet-stream");
            conn.setRequestProperty("x-ti-app-id", appId);
            conn.setRequestProperty("x-ti-secret-code", secretCode);
            conn.setDoOutput(true);
            conn.setDoInput(true);
            conn.setRequestMethod("POST"); // 设置请求方式
            out = new DataOutputStream(conn.getOutputStream());
            out.write(Base64Utils.decodeFromString(request.getInvoiceBase64Str()));
            out.flush();
            out.close();
            in = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));
            String line;
            while ((line = in.readLine()) != null) {
                result += line;
            }
        } finally {
            try {
                if (out != null) {
                    out.close();
                }
                if (in != null) {
                    in.close();
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
        JSONObject json = JSONObject.parseObject(result);
        long endTime = System.currentTimeMillis();
        log.info("hehe ocr return data:{} cost time:{}ms",json, endTime - beginTime);
        return json;
    }

    public JSONObject heheChk(InvoiceHeheCheckRequest req) throws Exception  {
        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        MediaType mediaType = MediaType.parse("application/json");
        log.info("@@@@@@"+JSONObject.toJSONString(req));
        String join = StrUtil.toSymbolCase(JSONObject.toJSONString(req),'_');
        RequestBody body = RequestBody.create(mediaType, join);
        Request request = new Request.Builder()
                .url(nacosConfigPara.getChkUrl()) // 发票验真
                .method("POST", body)
                .addHeader("x-ti-app-id", nacosConfigPara.getAppId()) // {{ app_id_comment }}
                .addHeader("x-ti-secret-code", nacosConfigPara.getSecretCode()) // {{ secret_code_comment }}
                .addHeader("Content-Type", "application/json")
                .build();
        okhttp3.Response response = client.newCall(request).execute();
        JSONObject json = JSONObject.parseObject(response.body().string());
        return json;
    }

    public  byte[] readfile(String path)
    {
        String imgFile = path;
        InputStream in = null;
        byte[] data = null;
        try
        {
            in = new FileInputStream(imgFile);
            data = new byte[in.available()];
            in.read(data);
            in.close();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        return data;
    }

        private boolean ocrQueryResult(CommonParamBody commonParamBody,Response<InvoiceOcrInfo> response) {
        CallResult<OcrResultInfo> queryResult=ocrInvoiceClientService.recognizeResult(commonParamBody);
        log.info("ocr query recognize result:{}", JSONObject.toJSONString(queryResult));
        if(queryResult.isSuccess()){
           if("3".equals(queryResult.getData().getResultStatus())&&"invoice".equals(queryResult.getData().getTicketType())){
               InvoiceOcrInfo invoiceOcrInfo=JSONObject.parseObject(queryResult.getData().getDataDetails().toJSONString(),InvoiceOcrInfo.class);
               response.setData(invoiceOcrInfo);
           }
        }else if(queryResult.getExceptionResult()!=null&&"OcrProcessing".equals(queryResult.getExceptionResult().getCode())){
            return true;
        }
        return false;
    }
}
