package com.hrhelpdesk.service;

import com.hrhelpdesk.util.IOUtil;

import java.io.IOException;
import java.io.InputStream;

/** Loads the HR policy text once. At client scale this is where retrieval (RAG) would plug in. */
public final class PolicyKnowledge {
    private static String cached;

    private PolicyKnowledge() {}

    public static synchronized String text() {
        if (cached == null) {
            try (InputStream in = PolicyKnowledge.class.getResourceAsStream("/policies.txt")) {
                cached = (in == null) ? "(No policy document found.)" : IOUtil.readAll(in);
            } catch (IOException e) {
                cached = "(The policy document could not be read.)";
            }
        }
        return cached;
    }
}