package com.hrhelpdesk.util;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.types.ObjectId;

/** One shared MongoClient for the whole app (it is thread-safe and pools connections itself). */
public final class MongoUtil {

    private static final String URI = env("MONGODB_URI", "mongodb://localhost:27017");
    private static final String DB_NAME = env("MONGODB_DB", "hr_helpdesk");
    private static MongoClient client;

    private MongoUtil() {}

    private static synchronized MongoClient client() {
        if (client == null) client = MongoClients.create(URI);
        return client;
    }

    public static MongoDatabase db() {
        return client().getDatabase(DB_NAME);
    }

    public static synchronized void close() {
        if (client != null) {
            client.close();
            client = null;
        }
    }

    public static boolean isValidId(String id) {
        return id != null && ObjectId.isValid(id);
    }

    private static String env(String key, String fallback) {
        String v = System.getenv(key);
        return (v == null ) ? fallback : v;
    }
}