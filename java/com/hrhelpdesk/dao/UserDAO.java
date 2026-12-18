package com.hrhelpdesk.dao;

import com.hrhelpdesk.model.User;
import com.hrhelpdesk.util.MongoUtil;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import org.bson.Document;
import org.bson.types.ObjectId;

import static com.mongodb.client.model.Filters.eq;

public class UserDAO {

    private MongoCollection<Document> col() {
        return MongoUtil.db().getCollection("users");
    }

    /** Called once at startup: makes email unique, like the UNIQUE constraint in SQL. */
    public void ensureIndexes() {
        col().createIndex(Indexes.ascending("email"), new IndexOptions().unique(true));
    }

    public User findByEmail(String email) {
        Document d = col().find(eq("email", email)).first();
        return d == null ? null : map(d);
    }

    public User findById(String id) {
        if (!MongoUtil.isValidId(id)) return null;
        Document d = col().find(eq("_id", new ObjectId(id))).first();
        return d == null ? null : map(d);
    }

    public long count() {
        return col().countDocuments();
    }

    public String create(User u) {
        Document d = new Document("fullName", u.getFullName())
                .append("email", u.getEmail())
                .append("passwordHash", u.getPasswordHash())
                .append("role", u.getRole())
                .append("department", u.getDepartment())
                .append("managerId", u.getManagerId())
                .append("leaveBalance", u.getLeaveBalance());
        col().insertOne(d);
        return d.getObjectId("_id").toHexString();
    }

    private User map(Document d) {
        User u = new User();
        u.setId(d.getObjectId("_id").toHexString());
        u.setFullName(d.getString("fullName"));
        u.setEmail(d.getString("email"));
        u.setPasswordHash(d.getString("passwordHash"));
        u.setRole(d.getString("role"));
        u.setDepartment(d.getString("department"));
        u.setManagerId(d.getString("managerId"));
        u.setLeaveBalance(d.getInteger("leaveBalance", 0));
        return u;
    }
}