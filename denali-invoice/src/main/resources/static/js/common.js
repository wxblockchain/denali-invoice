function ajax(url, data, callback){
    $.ajax({
        url: url,
        type: 'POST',
        async: false,
        data: JSON.stringify(data),
        success: function (data) {
            if(data.returnCode==="17000"){
                notify("Success", data.returnDesc, NOTIFY.SUCCESS.name);
                if(callback){
                    callback();
                }
            }
            else{
                notify("Error", data.returnDesc, NOTIFY.ERROR.name);
            }
        },
        contentType: "application/json;charset=UTF-8"
    });
}

const NOTIFY = Object.freeze(
    {
        "SUCCESS":{"name":"success"},
        "ERROR":{"name":"error"},
        "STYLING":{"name":"bootstrap3"}
    });

function notify(title, text, type){
    new PNotify({
        title: title,
        text: text,
        type: type,
        styling: 'bootstrap3'
    });
}