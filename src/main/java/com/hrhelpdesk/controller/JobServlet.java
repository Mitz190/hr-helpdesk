package com.hrhelpdesk.controller;

import com.hrhelpdesk.email.ResendEmailSender;
import com.hrhelpdesk.llm.GeminiClient;
import com.hrhelpdesk.service.AutomationService;
import com.hrhelpdesk.util.Env;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Called by the GitHub Actions schedule:
 *   POST /internal/jobs/run?job=escalate|digest|all[&force=true]
 * Not behind the login. It is protected by the secret in the X-Job-Token header (env JOB_TOKEN).
 */
@WebServlet("/internal/jobs/run")
public class JobServlet extends HttpServlet {

    private AutomationService service;

    @Override
    public void init() {
        service = new AutomationService(new ResendEmailSender(), new GeminiClient());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String expected = Env.get("JOB_TOKEN", "");
        if (expected.isEmpty()) {
            reply(resp, 503, "Jobs are disabled: JOB_TOKEN is not set.");
            return;
        }
        String given = req.getHeader("X-Job-Token");
        if (given == null || !MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), given.getBytes(StandardCharsets.UTF_8))) {
            reply(resp, 401, "Unauthorized");
            return;
        }

        String job = String.valueOf(req.getParameter("job"));
        boolean force = "true".equalsIgnoreCase(req.getParameter("force"));
        try {
            String result;
            switch (job) {
                case "escalate":
                    result = service.runEscalation();
                    break;
                case "digest":
                    result = service.runDigest(force);
                    break;
                case "all":
                    result = service.runEscalation() + "; " + service.runDigest(force);
                    break;
                default:
                    reply(resp, 400, "Unknown job. Use job=escalate, digest or all.");
                    return;
            }
            getServletContext().log("Job '" + job + "' finished: " + result);
            reply(resp, 200, result);
        } catch (Exception e) {
            getServletContext().log("Job '" + job + "' failed", e);
            reply(resp, 500, "Job failed. Check the Render logs.");
        }
    }

    private static void reply(HttpServletResponse resp, int status, String text) throws IOException {
        resp.setStatus(status);
        resp.setContentType("text/plain;charset=UTF-8");
        resp.getWriter().write(text + "\n");
    }
}