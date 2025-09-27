package com.example.appointmentscheduler.util;

public class TextCleanup {
    public static String normalizeSpelling(String s) {
        if (s == null) return null;
        var t = s;
        t = t.replaceAll("(?i)\\bnxt\\b", "next");
        t = t.replaceAll("@", " at ");
        t = t.replaceAll("\\s+", " ").trim();
        return t;
    }
}
