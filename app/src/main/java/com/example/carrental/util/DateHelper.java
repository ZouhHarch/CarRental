package com.example.carrental.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateHelper {
    private DateHelper() { }

    /** Date à minuit. Attention : le mois commence à 0 (janvier = 0), comme dans DatePickerDialog. */
    public static Date jour(int annee, int mois, int jour) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(annee, mois, jour);
        return c.getTime();
    }

    public static Date aujourdhui() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    public static String formater(Date d) {
        return d == null ? "" : new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(d);
    }
}
