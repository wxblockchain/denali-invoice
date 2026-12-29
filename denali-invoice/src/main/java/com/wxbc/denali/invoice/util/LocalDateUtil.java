package com.wxbc.denali.invoice.util;

import java.time.LocalDate;
import java.time.Month;

/**
 * @author xiangchaolei
 */
public class LocalDateUtil {
    public static boolean isDateInCurrentMonth(LocalDate date){
        return date.getMonth().equals(getCurrentMonth());
    }

    public static Month getCurrentMonth(){
        return LocalDate.now().getMonth();
    }
}
