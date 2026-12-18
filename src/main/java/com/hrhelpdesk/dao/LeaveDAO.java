package com.hrhelpdesk.dao;

import com.hrhelpdesk.model.LeaveRequest;
import com.hrhelpdesk.util.MongoUtil;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.gte;
import static com.mongodb.client.model.Updates.combine;
import static com.mongodb.client.model.Updates.inc;
import static com.mongodb.client.model.Updates.set;

/**
 * Each leave document stores employeeName and employeeManagerId (denormalised) so we need no JOIN.
 * Dates are stored as ISO strings (yyyy-MM-dd) to avoid timezone surprises.
 */
public class LeaveDAO {

    private static final Bson NEWEST_FIRST = Sorts.descending("createdAt", "_id");
    private static final Bson OLDEST_FIRST = Sorts.ascending("createdAt", "_id");

    private MongoCollection<Document> col() {
        return MongoUtil.db().getCollection("leave_requests");
    }

    private MongoCollection<Document> users() {
        return MongoUtil.db().getCollection("users");
    }

    public void ensureIndexes() {
        col().createIndex(Indexes.ascending("status", "createdAt"));
        col().createIndex(Indexes.ascending("employeeId"));
        col().createIndex(Indexes.ascending("employeeManagerId", "status"));
    }

    public String create(LeaveRequest r) {
        Document d = new Document("employeeId", r.getEmployeeId())
                .append("employeeName", r.getEmployeeName())
                .append("employeeManagerId", r.getEmployeeManagerId())
                .append("leaveType", r.getLeaveType())
                .append("startDate", r.getStartDate().toString())
                .append("endDate", r.getEndDate().toString())
                .append("days", r.getDays())
                .append("reason", r.getReason())
                .append("status", "PENDING")
                .append("reviewerId", null)
                .append("reviewerComment", null)
                .append("createdAt", new Date());
        col().insertOne(d);
        return d.getObjectId("_id").toHexString();
    }

    public LeaveRequest findById(String id) {
        if (!MongoUtil.isValidId(id)) return null;
        Document d = col().find(eq("_id", new ObjectId(id))).first();
        return d == null ? null : map(d);
    }

    public List<LeaveRequest> findByEmployee(String employeeId) {
        return list(eq("employeeId", employeeId), NEWEST_FIRST);
    }

    /** Pending requests from one manager's direct reports. */
    public List<LeaveRequest> findPendingForManager(String managerId) {
        return list(and(eq("status", "PENDING"), eq("employeeManagerId", managerId)), OLDEST_FIRST);
    }

    public List<LeaveRequest> findAllPending() {
        return list(eq("status", "PENDING"), OLDEST_FIRST);
    }

    public List<LeaveRequest> findAll() {
        return list(new Document(), NEWEST_FIRST);
    }

    /**
     * Approve or reject using atomic single-document updates.
     * Step 1: claim the request (only succeeds if it is still PENDING, so two reviewers can't both act).
     * Step 2: for approved ANNUAL leave, deduct the balance only if enough days remain.
     * If step 2 fails we undo step 1 (a compensating action). Atlas transactions could make this
     * all-or-nothing, but this version is simpler and also works on a standalone local MongoDB.
     * Returns false if the request wasn't pending or the balance was insufficient.
     */
    public boolean review(String id, String reviewerId, boolean approve, String comment) {
        if (!MongoUtil.isValidId(id)) return false;
        ObjectId oid = new ObjectId(id);

        Document doc = col().find(eq("_id", oid)).first();
        if (doc == null) return false;
        String type = doc.getString("leaveType");
        int days = doc.getInteger("days", 0);
        String employeeId = doc.getString("employeeId");

        UpdateResult claimed = col().updateOne(
                and(eq("_id", oid), eq("status", "PENDING")),
                combine(set("status", approve ? "APPROVED" : "REJECTED"),
                        set("reviewerId", reviewerId),
                        set("reviewerComment", (comment == null || comment.isEmpty()) ? null : comment)));
        if (claimed.getModifiedCount() == 0) return false;

        if (approve && "ANNUAL".equals(type)) {
            UpdateResult deducted = users().updateOne(
                    and(eq("_id", new ObjectId(employeeId)), gte("leaveBalance", days)),
                    inc("leaveBalance", -days));
            if (deducted.getModifiedCount() == 0) {
                col().updateOne(eq("_id", oid),
                        combine(set("status", "PENDING"), set("reviewerId", null), set("reviewerComment", null)));
                return false;
            }
        }
        return true;
    }

    private List<LeaveRequest> list(Bson filter, Bson sort) {
        List<LeaveRequest> out = new ArrayList<>();
        for (Document d : col().find(filter).sort(sort)) out.add(map(d));
        return out;
    }

    private LeaveRequest map(Document d) {
        LeaveRequest r = new LeaveRequest();
        r.setId(d.getObjectId("_id").toHexString());
        r.setEmployeeId(d.getString("employeeId"));
        r.setEmployeeName(d.getString("employeeName"));
        r.setEmployeeManagerId(d.getString("employeeManagerId"));
        r.setLeaveType(d.getString("leaveType"));
        r.setStartDate(LocalDate.parse(d.getString("startDate")));
        r.setEndDate(LocalDate.parse(d.getString("endDate")));
        r.setDays(d.getInteger("days", 0));
        r.setReason(d.getString("reason"));
        r.setStatus(d.getString("status"));
        r.setReviewerComment(d.getString("reviewerComment"));
        Date created = d.getDate("createdAt");
        r.setAppliedOn(created == null ? null : created.toInstant().atZone(ZoneId.systemDefault()).toLocalDate());
        return r;
    }
}