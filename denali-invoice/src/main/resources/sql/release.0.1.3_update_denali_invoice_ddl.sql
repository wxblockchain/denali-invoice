USE denali_invoice;

create table if not exists `ocr_record`
(
    `id`           bigint   not null comment 'pk',
    `create_time`  datetime not null default current_timestamp() comment 'create time',
    `update_time`  datetime not null default current_timestamp on update current_timestamp comment 'update time',
    `status`       tinyint  not null default 1 comment '状态0-删除,1-正在处理,2-识别成功,3-识别失败',
    `invoice_data` text comment '识别内容',
    primary key (`id`)
)engine innodb, charset utf8mb4, comment '发票识别记录';