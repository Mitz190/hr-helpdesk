package com.hrhelpdesk.util;

import javax.servlet.http.HttpSession;

/** One-time messages shown after a redirect (Post-Redirect-Get pattern). */
public final class Flash {
    private Flash() {}

    public static void success(HttpSession s, String msg) {
        s.setAttribute("flashType", "success");
        s.setAttribute("flash", msg);
    }

    public static void error(HttpSession s, String msg) {
        s.setAttribute("flashType", "danger");
        s.setAttribute("flash", msg);
    }
}