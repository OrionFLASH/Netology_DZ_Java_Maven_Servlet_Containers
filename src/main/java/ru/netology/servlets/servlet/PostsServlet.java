package ru.netology.servlets.servlet;

import ru.netology.servlets.model.Post;
import ru.netology.servlets.repository.PostRepository;
import ru.netology.servlets.repository.InMemoryPostRepository;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Единый сервлет для CRUD постов: список, получение по id, сохранение (создание/обновление), удаление.
 * Методы HTTP вынесены в константы; общая логика разбора параметров и ответов вынесена в приватные методы.
 */
public final class PostsServlet extends HttpServlet {

    /** Константы HTTP-методов для устранения дублирования и опечаток. */
    private static final String METHOD_GET = "GET";
    private static final String METHOD_POST = "POST";
    private static final String METHOD_DELETE = "DELETE";

    /** pathInfo для списка: "" или "/" (сервлет замаплен на /api/posts/*). */
    private static final Pattern PATH_ID = Pattern.compile("^/(\\d+)$");

    private static final String PARAM_ID = "id";
    private static final String PARAM_CONTENT = "content";
    private static final String CONTENT_TYPE_JSON = "application/json; charset=UTF-8";

    private PostRepository repository;

    @Override
    public void init() throws ServletException {
        super.init();
        repository = new InMemoryPostRepository();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = pathInfoOrEmpty(req);
        // Список: pathInfo пустой или "/"
        if (path.isEmpty() || "/".equals(path)) {
            sendList(resp);
            return;
        }
        var idMatcher = PATH_ID.matcher(path);
        if (idMatcher.matches()) {
            long id = Long.parseLong(idMatcher.group(1));
            sendById(id, resp);
            return;
        }
        sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Not found");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = pathInfoOrEmpty(req);
        if (!path.isEmpty() && !"/".equals(path)) {
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Not found");
            return;
        }
        long id = parseLongParam(req.getParameter(PARAM_ID), 0L);
        String content = req.getParameter(PARAM_CONTENT);
        if (content == null) {
            content = "";
        }
        Post post = new Post(id, content);
        Post saved = repository.save(post);
        sendJson(resp, "{\"id\":" + saved.getId() + ",\"content\":\"" + escapeJson(saved.getContent()) + "\"}");
        if (id == 0) {
            resp.setStatus(HttpServletResponse.SC_CREATED);
        } else {
            resp.setStatus(HttpServletResponse.SC_OK);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = pathInfoOrEmpty(req);
        var idMatcher = PATH_ID.matcher(path);
        if (!idMatcher.matches()) {
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Not found");
            return;
        }
        long id = Long.parseLong(idMatcher.group(1));
        boolean removed = repository.removeById(id);
        if (removed) {
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
            resp.getWriter().flush();
        } else {
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Post not found");
        }
    }

    private static String pathInfoOrEmpty(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        return pathInfo == null ? "" : pathInfo;
    }

    private void sendList(HttpServletResponse resp) throws IOException {
        var list = repository.findAll();
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            Post p = list.get(i);
            sb.append("{\"id\":").append(p.getId())
              .append(",\"content\":\"").append(escapeJson(p.getContent())).append("\"}");
        }
        sb.append("]");
        sendJson(resp, sb.toString());
    }

    private void sendById(long id, HttpServletResponse resp) throws IOException {
        Optional<Post> opt = repository.findById(id);
        if (opt.isEmpty()) {
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Post not found");
            return;
        }
        Post p = opt.get();
        sendJson(resp, "{\"id\":" + p.getId() + ",\"content\":\"" + escapeJson(p.getContent()) + "\"}");
    }

    private static void sendJson(HttpServletResponse resp, String json) throws IOException {
        resp.setContentType(CONTENT_TYPE_JSON);
        resp.getWriter().write(json);
    }

    private static void sendError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        resp.setContentType(CONTENT_TYPE_JSON);
        resp.getWriter().write("{\"error\":\"" + escapeJson(message) + "\"}");
    }

    private static long parseLongParam(String value, long defaultValue) {
        if (value == null || value.isBlank()) return defaultValue;
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /** Экранирование кавычек и обратных слэшей для JSON-строки. */
    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }
}
