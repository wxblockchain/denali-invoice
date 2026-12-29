//公共变量域

/**
 * 模型列表
 * @type {null}
 */
var keyTable = null;

//加载完成后执行

$(function() {
    keyTable = $('#keyTable').DataTable({
        dom: 'Bfrtip',
        responsive: true,
        buttons: [
        ],
        ajax:{
            url: contextRoot+"/access/key/list",
            type:"POST",
            contentType:"application/json;charset=UTF-8",
            dataSrc:function(json){return json.data;}
        },
        columns:[
            {data:"serviceName"},
            {data:"accessKey"},
            {data:"status"},
            {data:"lastCheckTime"},
            {
                render: function (data, type, row) {
                    if(row.status === '1'){
                        return '<div class="fa-hover col-md-3 col-sm-4 col-xs-12" style="margin-left: 10px;margin-right: 10px;">' +
                        '<a href="javascript:deleteAccessKey(\''+row.id+'\');"><i class="fa fa-eraser">' +
                        '</i> 作废 <span class="text-muted"></span>' +
                        '</a>' +
                        '</div>';
                    }
                    else{
                        return '';
                    }
                }
            }
        ],
        createdRow: function( row, data, dataIndex ) {
            $(row).addClass("nowrap");
        },
        pageLength: 20
    });
});


function createCallBack(){
    $("#delete-access-key-model").modal('hide');
    modelTable.ajax.reload(null, false);
}

function deleteAccessKey(id){
    $("#delete-access-key-model").modal('show');
    $("#delete-access-key-id").val(id);

}

function doDeleteAccessKey() {
    var data = {
        "id":$("#delete-access-key-id").val()
    };
    ajax(contextRoot + '/access/key/delete', data, reloadTable);
    $("#delete-access-key-model").modal('hide');
    $("#delete-access-key-id").val();
}

function createAccessKey(){
    $("#create-access-key-modal").modal('show');

}

function doCreateAccessKey() {
    var data = {
        "serviceName":$("#serviceName").val()
    };
    ajax(contextRoot + '/access/key/create', data, reloadTable);
    $("#create-access-key-modal").modal('hide');
    $("#serviceName").val("");
}

function reloadTable(){
    keyTable.ajax.reload(null, false)
}

$(document).ready(function (){
    $('.ui-pnotify').remove();
});