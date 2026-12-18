<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:if test="${not empty sessionScope.user}">
  <button id="chatFab" class="chat-fab" type="button" aria-label="Open HR assistant">
    <i class="bi bi-chat-dots-fill"></i>
  </button>

  <div id="chatPanel" class="chat-panel" hidden>
    <div class="chat-head">
      <div class="d-flex align-items-center gap-2">
        <span class="chat-bot"><i class="bi bi-stars"></i></span>
        <div>
          <div class="fw-semibold">HR Assistant</div>
          <div class="small opacity-75">Answers from company policy</div>
        </div>
      </div>
      <div>
        <button id="chatReset" class="chat-icon-btn" type="button" title="New conversation"><i class="bi bi-arrow-counterclockwise"></i></button>
        <button id="chatClose" class="chat-icon-btn" type="button" title="Close"><i class="bi bi-x-lg"></i></button>
      </div>
    </div>
    <div id="chatLog" class="chat-log" aria-live="polite"></div>
    <form id="chatForm" class="chat-form" autocomplete="off">
      <input id="chatInput" class="form-control" maxlength="500" required
             placeholder="Ask about leave, holidays, payroll…">
      <button id="chatSend" class="btn btn-primary" type="submit"><i class="bi bi-send-fill"></i></button>
    </form>
  </div>

  <script>
    (function () {
      var url = '<c:url value="/chat"/>';
      var fab = document.getElementById('chatFab');
      var panel = document.getElementById('chatPanel');
      var log = document.getElementById('chatLog');
      var form = document.getElementById('chatForm');
      var input = document.getElementById('chatInput');
      var send = document.getElementById('chatSend');
      var GREETING = 'Hi! I can answer questions about leave and HR policies. What would you like to know?';

      function add(text, cls) {
        var d = document.createElement('div');
        d.className = 'msg ' + cls;
        d.textContent = text;            // textContent, never innerHTML: model output can't inject HTML
        log.appendChild(d);
        log.scrollTop = log.scrollHeight;
        return d;
      }

      function openChat() {
        panel.hidden = false;
        fab.hidden = true;
        if (!log.children.length) add(GREETING, 'bot');
        input.focus();
      }
      function closeChat() { panel.hidden = true; fab.hidden = false; }

      function post(body) {
        return fetch(url, {
          method: 'POST',
          credentials: 'same-origin',
          headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
          body: body
        });
      }

      fab.addEventListener('click', openChat);
      document.getElementById('chatClose').addEventListener('click', closeChat);

      document.getElementById('chatReset').addEventListener('click', function () {
        post('action=reset').then(function () {
          log.innerHTML = '';
          add(GREETING, 'bot');
        });
      });

      form.addEventListener('submit', function (e) {
        e.preventDefault();
        var text = input.value.trim();
        if (!text) return;
        add(text, 'user');
        input.value = '';
        send.disabled = true;
        var typing = add('Thinking…', 'bot typing');

        post('message=' + encodeURIComponent(text))
          .then(function (r) {
            // an expired session gets redirected to the login page (HTML), not JSON
            if ((r.headers.get('content-type') || '').indexOf('application/json') === -1) throw new Error('session');
            return r.json();
          })
          .then(function (data) {
            typing.remove();
            if (data.reply) add(data.reply, 'bot');
            else add(data.error || 'Something went wrong.', 'bot error');
          })
          .catch(function (err) {
            typing.remove();
            add(err.message === 'session' ? 'Your session expired. Please refresh and sign in again.'
                                          : 'Could not reach the server.', 'bot error');
          })
          .then(function () { send.disabled = false; input.focus(); });
      });
    })();
  </script>
</c:if>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>