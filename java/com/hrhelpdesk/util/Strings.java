package com.hrhelpdesk.util;

public final class Strings {
    private Strings() {}

    /** null-safe trim: never returns null. */
    public static String clean(String s) {
        return s == null ? "" : s.trim();
    }
}