package com.client.Model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateFormatter {

    public static String formatDateTime(LocalDateTime dateTime){
        // Creating a formatter
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyyHHmm");
        return dateTime.format(formatter);
    }

    public static String createDate(){
        String date = formatDateTime(LocalDateTime.now());
        String day = date.substring(0,2);
        String month = date.substring(2,4);
        String year = date.substring(4,8);
        String hours = date.substring(8,10);
        String minutes = date.substring(10,12);

        return day + "/" + month + "/" + year + " " + hours + ":" + minutes;
    }
}
