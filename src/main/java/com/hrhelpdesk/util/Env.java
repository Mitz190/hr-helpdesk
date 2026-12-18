package com.hrhelpdesk.util;

/** Reads environment variables (Render "Environment" tab). */
public final class Env {
    private Env() {}

    public static String get(String name, String fallback) {
        String v = System.getenv(name);
        return (v == null || v.trim().isEmpty()) ? fallback : v.trim();
    }

    public static boolean flag(String name) {
        return "true".equalsIgnoreCase(get(name, "false"));
    }
}