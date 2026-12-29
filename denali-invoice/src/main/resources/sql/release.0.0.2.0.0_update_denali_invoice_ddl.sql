ALTER TABLE `denali_invoice`.`invoice_check_record`
  ADD COLUMN `billable` TINYINT NULL AFTER `service_name`;


ALTER TABLE `denali_invoice`.`invoice_check_record`
  ADD COLUMN `invoice_code` VARCHAR(12) NULL AFTER `billable`,
  ADD COLUMN `invoice_number` VARCHAR(8) NULL AFTER `invoice_code`,
  ADD COLUMN `billing_date` VARCHAR(10) NULL AFTER `invoice_number`;

ALTER TABLE `denali_invoice`.`invoice_check_record`
  CHANGE COLUMN `check_time` `check_time` VARCHAR(19) NOT NULL ;


create table denali_invoice.persistent_logins (username varchar(64) not null, series varchar(64) primary key, token varchar(64) not null, last_used timestamp not null);