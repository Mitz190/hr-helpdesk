package com.hrhelpdesk.controller;

import com.hrhelpdesk.dao.LeaveDAO;
import com.hrhelpdesk.model.LeaveRequest;
import com.hrhelpdesk.model.User;
import com.hrhelpdesk.util.Flash;
import com.hrhelpdesk.util.MongoUtil;
import com.hrhelpdesk.util.Strings;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import java.io.IOException;

@WebServlet("/leave/review")
public class LeaveReviewServlet extends HttpServlet {

    private final LeaveDAO leaveDAO = new LeaveDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("user");
        String role = user.getRole();

        if (!"MANAGER".equals(role) && !"HR".equals(role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String id = Strings.clean(req.getParameter("id"));
        if (!MongoUtil.isValidId(id)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        String decision = Strings.clean(req.getParameter("decision"));
        boolean approve = "APPROVE".equals(decision);
        if (!approve && !"REJECT".equals(decision)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        String comment = Strings.clean(req.getParameter("comment"));
        if (comment.length() > 255) comment = comment.substring(0, 255);

        String back = req.getContextPath() + "/dashboard";

        if (!approve && comment.isEmpty()) {
            Flash.error(session, "Please add a comment when rejecting a request.");
            resp.sendRedirect(back);
            return;
        }

        LeaveRequest lr = leaveDAO.findById(id);
        if (lr == null) { resp.sendError(HttpServletResponse.SC_NOT_FOUND); return; }

        // Authorization is enforced on the server, never just by hiding buttons:
        // nobody reviews their own request; managers only review their direct reports; HR reviews anyone's.
        boolean isOwn = user.getId().equals(lr.getEmployeeId());
        boolean isTheirReport = user.getId().equals(lr.getEmployeeManagerId());
        boolean allowed = !isOwn && ("HR".equals(role) || isTheirReport);
        if (!allowed) { resp.sendError(HttpServletResponse.SC_FORBIDDEN); return; }

        boolean ok = leaveDAO.review(id, user.getId(), approve, comment);
        if (ok) {
            Flash.success(session, "Request " + (approve ? "approved" : "rejected") + ".");
        } else {
            Flash.error(session, "Could not update: it was already reviewed, or the employee has insufficient balance.");
        }
        resp.sendRedirect(back);
    }
}