$(document).ready(function (){
    $('.ui-pnotify').remove();
});

function check() {
    $("#checkResponse").val("Response");
    var data = {
        "invoiceCode":$("#invoiceCode").val(),
        "invoiceNumber":$("#invoiceNumber").val(),
        "billingDate":$("#billingDate").val(),
        "totalAmount":$("#totalAmount").val(),
        "checkCode":$("#checkCode").val(),
        "accessKey":$("#accessKey").val()
    };
    $.ajax({
        url: contextRoot + '/invoice/check',
        type: 'POST',
        async: false,
        data: JSON.stringify(data),
        success: function (data) {
            if(data.returnCode==="17000"){
                notify("Success", data.returnDesc, NOTIFY.SUCCESS.name);
            }
            else{
                notify("Error", data.returnDesc, NOTIFY.ERROR.name);
            }
            checkCallBack(data);
        },
        contentType: "application/json;charset=UTF-8"
    });
    return true;
}

function checkCallBack(data) {
    $("#checkResponse").val("Message : " + data.returnDesc + "\n" + "Data : \n" + JSON.stringify(data.data, null , 2));
}

function resetInvoiceCheck() {
    $("#invoiceCode").val("");
    $("#invoiceNumber").val("");
    $("#billingDate").val("");
    $("#totalAmount").val("");
    $("#checkCode").val("");
    $("#accessKey").val("");
}