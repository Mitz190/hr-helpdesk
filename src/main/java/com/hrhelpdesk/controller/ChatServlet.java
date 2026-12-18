package com.hrhelpdesk.controller;

import com.google.gson.Gson;
import com.hrhelpdesk.dao.UserDAO;
import com.hrhelpdesk.llm.ChatMessage;
import com.hrhelpdesk.llm.GeminiClient;
import com.hrhelpdesk.llm.LlmException;
import com.hrhelpdesk.model.User;
import com.hrhelpdesk.service.ChatService;
import com.hrhelpdesk.util.Strings;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** JSON endpoint for the chat widget. AuthFilter already blocks anyone who isn't logged in. */
@WebServlet("/chat")
public class ChatServlet extends HttpServlet {

    private static final int MAX_LEN = 500;
    private static final long MIN_GAP_MS = 1500; // simple per-session throttle; protects the free-tier quota
    private static final Gson GSON = new Gson();

    private final ChatService chat = new ChatService(new GeminiClient());
    private final UserDAO userDAO = new UserDAO();

    @Override
    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        User sessionUser = (User) session.getAttribute("user");

        if ("reset".equals(req.getParameter("action"))) {
            session.removeAttribute("chatHistory");
            send(resp, 200, "ok", "true");
            return;
        }

        String message = Strings.clean(req.getParameter("message"));
        if (message.isEmpty()) { send(resp, 400, "error", "Please type a question."); return; }
        if (message.length() > MAX_LEN) {
            send(resp, 400, "error", "Please keep questions under " + MAX_LEN + " characters.");
            return;
        }

        long now = System.currentTimeMillis();
        Long last = (Long) session.getAttribute("chatLast");
        if (last != null && now - last < MIN_GAP_MS) {
            send(resp, 429, "error", "You're sending messages too quickly. Please wait a moment.");
            return;
        }
        session.setAttribute("chatLast", now);

        // reload the user so the leave balance in the prompt is current
        User user = userDAO.findById(sessionUser.getId());
        if (user == null) { send(resp, 401, "error", "Your account could not be found."); return; }

        List<ChatMessage> history = (List<ChatMessage>) session.getAttribute("chatHistory");
        if (history == null) {
            history = new ArrayList<>();
            session.setAttribute("chatHistory", history);
        }

        try {
            send(resp, 200, "reply", chat.reply(user, history, message));
        } catch (LlmException e) {
            // details go to the server log only, never to the browser
            getServletContext().log("Chat failed: " + e.getMessage());
            send(resp, 502, "error", "The assistant is unavailable right now. Please try again shortly.");
        }
    }

    private void send(HttpServletResponse resp, int status, String key, String value) throws IOException {
        Map<String, Object> body = new HashMap<>();
        body.put(key, value);
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(GSON.toJson(body));
    }
}