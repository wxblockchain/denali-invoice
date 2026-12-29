//公共变量域

/**
 * 模型列表
 * @type {null}
 */
var billableDashboardTable = null;
var countDashboardTable = null;

//加载完成后执行

$(function() {
    countDashboardTable = $('#countDashboardTable').DataTable({
        dom: 'Bfrtip',
        responsive: true,
        buttons: [
        ],
        ajax:{
            url: contextRoot+"/statistics/count/dashboard",
            type:"POST",
            contentType:"application/json;charset=UTF-8",
            dataSrc:function(json){return json.data;}
        },
        columns:[
            {data:"serviceName"},
            {data:"yearlySuccess"},
            {data:"yearlyFailure"},
            {data:"monthlySuccess"},
            {data:"monthlyFailure"},
            {data:"weeklySuccess"},
            {data:"weeklyFailure"},
            {data:"lastCheckTime"}
        ],
        createdRow: function( row, data, dataIndex ) {
            $(row).addClass("nowrap");
        },
        pageLength: 20
    });

    billableDashboardTable = $('#billableDashboardTable').DataTable({
        dom: 'Bfrtip',
        responsive: true,
        buttons: [
        ],
        ajax:{
            url: contextRoot+"/statistics/billable/dashboard",
            type:"POST",
            contentType:"application/json;charset=UTF-8",
            dataSrc:function(json){return json.data;}
        },
        columns:[
            {data:"serviceName"},
            {
                render: function (data, type, row) {
                    return Number(row.yearlySuccess?row.yearlySuccess:0) + Number(row.yearlyFailure?row.yearlyFailure:0);
                }
            },
            {
                render: function (data, type, row) {
                    return Number(row.monthlySuccess?row.monthlySuccess:0) + Number(row.monthlyFailure?row.monthlyFailure:0);
                }
            },
            {
                render: function (data, type, row) {
                    return Number(row.weeklySuccess?row.weeklySuccess:0) + Number(row.weeklyFailure?row.weeklyFailure:0);
                }
            },
            {data:"lastCheckTime"}
        ],
        createdRow: function( row, data, dataIndex ) {
            $(row).addClass("nowrap");
        },
        pageLength: 20
    });
});

function createModel() {
    $("#create-model").modal('show');
}

$(document).ready(function() {
    //重写model里form的submit事件
    $('#create-model-form').submit(function(e) {
        e.preventDefault();
        var submit = true;

        // evaluate the form using generic validaing
        if (!validator.checkAll($(this))) {
            submit = false;
        }

        if (submit){
            // this.submit();
            //use ajax submit
            var data = {
                "modelName":$("#modelName").val(),
                "modelKey":$("#modelKey").val(),
                "modelDescription":$("#modelDescription").val()
            };
            ajax(contextRoot + modelPath + '/create', data, createCallBack);
            return true;
        }
        return false;
    });
});


function createCallBack(){
    $("#create-model").modal('hide');
    modelTable.ajax.reload(null, false);
}

function publish(modelId){
    $("#model-deployment").modal('show');
    $("#model-deployment-modal-id").val(modelId);

}

function doPublish() {
    var data = {
        "modelId":$("#model-deployment-modal-id").val()
    };
    ajax(contextRoot + modelPath + '/publish', data, reloadTable);
    $("#model-deployment").modal('hide');
    $("#model-deployment-modal-id").val();
}

function deleteModel(modelId){
    $("#model-delete").modal('show');
    $("#model-delete-id").val(modelId);

}

function doDeleteModel() {
    var data = {
        "modelId":$("#model-delete-id").val()
    };
    ajax(contextRoot + modelPath + '/delete', data, reloadTable);
    $("#model-delete").modal('hide');
    $("#model-delete-id").val();
}

function reloadTable(){
    modelTable.ajax.reload(null, false)
}

$(document).ready(function (){
    $('.ui-pnotify').remove();
});