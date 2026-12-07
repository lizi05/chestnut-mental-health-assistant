package com.example.aispringboot;

import static org.junit.jupiter.api.Assertions.*;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

import com.example.aispringboot.service.ConsultationSessionService;
import com.example.aispringboot.service.FileStorageService;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ApiIntegrationTests {

    static HttpServer modelServer;

    static List<JSONObject> modelRequests = new CopyOnWriteArrayList<>();

    static List<String> modelPaths = new CopyOnWriteArrayList<>();

    static volatile boolean failModel;

    @LocalServerPort int port;

    @Autowired JdbcTemplate jdbc;

    @Autowired FileStorageService storage;

    final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws IOException {
        modelServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        modelServer.createContext(
                "/",
                exchange -> {
                    String body =
                            new String(
                                    exchange.getRequestBody().readAllBytes(),
                                    StandardCharsets.UTF_8);
                    var request = JSONUtil.parseObj(body);
                    modelRequests.add(request);
                    modelPaths.add(exchange.getRequestURI().getPath());
                    if (failModel) {
                        byte[] bytes =
                                "{\"error\":{\"message\":\"test failure\",\"type\":\"server_error\"}}"
                                        .getBytes(StandardCharsets.UTF_8);
                        exchange.sendResponseHeaders(500, bytes.length);
                        exchange.getResponseBody().write(bytes);
                        exchange.close();
                        return;
                    }
                    if (exchange.getRequestURI().getPath().endsWith("/embeddings")) {
                        var inputs = request.getJSONArray("input");
                        List<Map<String, Object>> vectors = new java.util.ArrayList<>();
                        for (int i = 0; i < inputs.size(); i++) {
                            String text = inputs.getStr(i);
                            float[] vector = new float[3];
                            if (text.contains("睡眠") || text.contains("失眠")) {
                                vector[0] = 1;
                            } else if (text.contains("焦虑") || text.contains("压力")) {
                                vector[1] = 1;
                            } else {
                                vector[2] = 1;
                            }
                            vectors.add(
                                    Map.of(
                                            "object", "embedding",
                                            "index", i,
                                            "embedding", vector));
                        }
                        byte[] bytes =
                                JSONUtil.toJsonStr(
                                                Map.of(
                                                        "object", "list",
                                                        "data", vectors,
                                                        "model", "test-embedding",
                                                        "usage", Map.of("prompt_tokens", 1, "total_tokens", 1)))
                                        .getBytes(StandardCharsets.UTF_8);
                        exchange.getResponseHeaders().set("Content-Type", "application/json");
                        exchange.sendResponseHeaders(200, bytes.length);
                        exchange.getResponseBody().write(bytes);
                        exchange.close();
                        return;
                    }
                    String output;
                    if (Boolean.TRUE.equals(request.getBool("stream"))) {
                        exchange.getResponseHeaders().set("Content-Type", "text/event-stream");
                        output =
                                "data:"
                                    + " {\"id\":\"chat-test\",\"object\":\"chat.completion.chunk\",\"created\":1,\"model\":\"test-model\",\"choices\":[{\"index\":0,\"delta\":{\"role\":\"assistant\",\"content\":\"我在这里倾听。\"},\"finish_reason\":null}]}\n\n"
                                    + "data:"
                                    + " {\"id\":\"chat-test\",\"object\":\"chat.completion.chunk\",\"created\":1,\"model\":\"test-model\",\"choices\":[{\"index\":0,\"delta\":{},\"finish_reason\":\"stop\"}]}\n\n"
                                    + "data: [DONE]\n\n";
                    } else {
                        exchange.getResponseHeaders().set("Content-Type", "application/json");
                        String analysis =
                                JSONUtil.toJsonStr(
                                        Map.of(
                                                "primaryEmotion",
                                                "平静",
                                                "emotionScore",
                                                30,
                                                "isNegative",
                                                false,
                                                "riskLevel",
                                                0,
                                                "suggestion",
                                                "适当休息",
                                                "riskDescription",
                                                "暂无明显风险",
                                                "improvementSuggestions",
                                                List.of("散步")));
                        output =
                                JSONUtil.toJsonStr(
                                        Map.of(
                                                "id",
                                                "chat-test",
                                                "object",
                                                "chat.completion",
                                                "created",
                                                1,
                                                "model",
                                                "test-model",
                                                "choices",
                                                List.of(
                                                        Map.of(
                                                                "index",
                                                                0,
                                                                "message",
                                                                Map.of(
                                                                        "role",
                                                                        "assistant",
                                                                        "content",
                                                                        analysis),
                                                                "finish_reason",
                                                                "stop")),
                                                "usage",
                                                Map.of(
                                                        "prompt_tokens",
                                                        1,
                                                        "completion_tokens",
                                                        1,
                                                        "total_tokens",
                                                        2)));
                    }
                    byte[] bytes = output.getBytes(StandardCharsets.UTF_8);
                    exchange.sendResponseHeaders(200, bytes.length);
                    exchange.getResponseBody().write(bytes);
                    exchange.close();
                });
        modelServer.start();
        registry.add(
                "spring.ai.openai.base-url",
                () -> "http://127.0.0.1:" + modelServer.getAddress().getPort() + "/v1");
    }

    @AfterAll
    static void stop() {
        if (modelServer != null) {
            modelServer.stop(0);
        }
    }

    @BeforeEach
    void clean() {
        for (String table :
                List.of(
                        "revoked_token",
                        "knowledge_article_chunk",
                        "knowledge_article",
                        "emotion_diary",
                        "consultation_message",
                        "consultation_session",
                        "user")) {
            jdbc.update("DELETE FROM " + table);
        }
        modelRequests.clear();
        modelPaths.clear();
        failModel = false;
    }

    HttpResponse<String> request(String method, String path, Object body, String token)
            throws Exception {
        var builder =
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                        .timeout(Duration.ofSeconds(30));
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            builder.header("Content-Type", "application/json");
        }
        return client.send(
                builder.method(
                                method,
                                body == null
                                        ? HttpRequest.BodyPublishers.noBody()
                                        : HttpRequest.BodyPublishers.ofString(
                                                JSONUtil.toJsonStr(body)))
                        .build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    JSONObject ok(HttpResponse<String> response) {
        assertEquals(200, response.statusCode(), response.body());
        var json = JSONUtil.parseObj(response.body());
        assertEquals("200", json.getStr("code"), response.body());
        return json;
    }

    String register(String name, int role) throws Exception {
        ok(
                request(
                        "POST",
                        "/api/user/add",
                        Map.of(
                                "username",
                                name,
                                "email",
                                name + "@test.invalid",
                                "password",
                                "test123456",
                                "confirmPassword",
                                "test123456",
                                "phone",
                                "13800138000",
                                "userType",
                                role),
                        null));
        return ok(request(
                        "POST",
                        "/api/user/login",
                        Map.of("username", name, "password", "test123456"),
                        null))
                .getJSONObject("data")
                .getStr("token");
    }

    String admin() throws Exception {
        register("adminuser", 1);
        jdbc.update("UPDATE user SET user_type=2 WHERE username='adminuser'");
        return ok(request(
                        "POST",
                        "/api/user/login",
                        Map.of("username", "adminuser", "password", "test123456"),
                        null))
                .getJSONObject("data")
                .getStr("token");
    }

    @Test
    void completeWorkflowAndModelContract() throws Exception {
        String token = register("alice", 1);
        assertNotNull(
                ok(request("GET", "/api/user/current", null, token))
                        .getJSONObject("data")
                        .getLong("id"));
        String session =
                ok(request(
                                "POST",
                                "/api/psychological-chat/session/start",
                                Map.of("initialMessage", "今天有点紧张"),
                                token))
                        .getJSONObject("data")
                        .getStr("sessionId");
        var stream =
                request(
                        "POST",
                        "/api/psychological-chat/stream",
                        Map.of("sessionId", session, "userMessage", "今天有点紧张"),
                        token);
        assertEquals(200, stream.statusCode());
        assertTrue(stream.body().contains("event:done"), stream.body());
        assertTrue(stream.body().contains("我在这里倾听"), stream.body());
        var history =
                ok(request(
                                "GET",
                                "/api/psychological-chat/sessions/" + session + "/messages",
                                null,
                                token))
                        .getJSONArray("data");
        assertEquals(2, history.size());
        assertEquals("test-model", history.getJSONObject(1).getStr("aiModel"));
        var second =
                request(
                        "POST",
                        "/api/psychological-chat/stream",
                        Map.of("sessionId", session, "userMessage", "谢谢你"),
                        token);
        assertTrue(second.body().contains("event:done"), second.body());
        var sent = modelRequests.get(1);
        assertEquals("test-model", sent.getStr("model"));
        assertEquals(4, sent.getJSONArray("messages").size());
        assertTrue(modelPaths.contains("/v1/chat/completions"), modelPaths.toString());
        var emotion =
                ok(
                        request(
                                "GET",
                                "/api/psychological-chat/session/" + session + "/emotion",
                                null,
                                token));
        assertEquals("平静", emotion.getJSONObject("data").getStr("primaryEmotion"));
        int calls = modelRequests.size();
        ok(request("GET", "/api/psychological-chat/session/" + session + "/emotion", null, token));
        assertEquals(calls, modelRequests.size());
        assertEquals(
                1,
                ok(request(
                                "GET",
                                "/api/psychological-chat/sessions?currentPage=1&size=10",
                                null,
                                token))
                        .getJSONObject("data")
                        .getLong("total"));
        ok(request("DELETE", "/api/psychological-chat/sessions/" + session, null, token));
        assertEquals(
                0, jdbc.queryForObject("SELECT COUNT(*) FROM consultation_message", Long.class));
    }

    @Test
    void chatPromptIncludesOnlyRelevantPublishedKnowledge() throws Exception {
        String adminToken = admin();
        long categoryId = jdbc.queryForObject("SELECT MIN(id) FROM knowledge_category", Long.class);
        String sleepArticle =
                createAndPublishArticle(
                        adminToken,
                        categoryId,
                        "睡眠改善建议",
                        "规律作息和睡前放松有助于改善睡眠质量。");
        createAndPublishArticle(
                adminToken,
                categoryId,
                "压力应对建议",
                "面对压力和焦虑时，可以把问题拆分并寻求支持。");

        String userToken = register("raguser", 1);
        String session =
                ok(request(
                                "POST",
                                "/api/psychological-chat/session/start",
                                Map.of("initialMessage", "怎样改善睡眠？"),
                                userToken))
                        .getJSONObject("data")
                        .getStr("sessionId");
        var response =
                request(
                        "POST",
                        "/api/psychological-chat/stream",
                        Map.of("sessionId", session, "userMessage", "怎样改善睡眠？"),
                        userToken);
        assertTrue(response.body().contains("event:done"), response.body());

        JSONObject chatRequest =
                modelRequests.stream()
                        .filter(request -> Boolean.TRUE.equals(request.getBool("stream")))
                        .findFirst()
                        .orElseThrow();
        String prompt =
                chatRequest.getJSONArray("messages").stream()
                        .map(item -> ((JSONObject) item).getStr("content"))
                        .filter(java.util.Objects::nonNull)
                        .reduce("", (left, right) -> left + "\n" + right);
        assertTrue(prompt.contains("睡眠改善建议"), prompt);
        assertTrue(prompt.contains(sleepArticle), prompt);
        assertFalse(prompt.contains("压力应对建议"), prompt);
        assertTrue(modelPaths.contains("/v1/embeddings"), modelPaths.toString());
    }

    private String createAndPublishArticle(
            String adminToken, long categoryId, String title, String content) throws Exception {
        String articleId =
                ok(request(
                                "POST",
                                "/api/knowledge/article",
                                Map.of("title", title, "content", content, "categoryId", categoryId),
                                adminToken))
                        .getJSONObject("data")
                        .getStr("id");
        ok(
                request(
                        "PUT",
                        "/api/knowledge/article/" + articleId + "/status",
                        Map.of("status", 1),
                        adminToken));
        return content;
    }

    @Test
    void ownershipAndAuthentication() throws Exception {
        String alice = register("alice", 2), bob = register("bob", 1);
        assertEquals(
                1,
                ok(request("GET", "/api/user/current", null, alice))
                        .getJSONObject("data")
                        .getInt("userType"));
        assertEquals(403, request("GET", "/api/data-analytics/overview", null, alice).statusCode());
        String id =
                ok(request(
                                "POST",
                                "/api/psychological-chat/session/start",
                                Map.of("initialMessage", "hello"),
                                alice))
                        .getJSONObject("data")
                        .getStr("sessionId");
        assertEquals(
                403,
                request("GET", "/api/psychological-chat/sessions/" + id + "/messages", null, bob)
                        .statusCode());
        assertEquals(
                403,
                request("DELETE", "/api/psychological-chat/sessions/" + id, null, bob)
                        .statusCode());
        assertEquals(
                0,
                ok(request("GET", "/api/psychological-chat/sessions", null, bob))
                        .getJSONObject("data")
                        .getLong("total"));
        assertEquals(401, request("GET", "/api/user/current", null, "broken-token").statusCode());
        assertEquals(
                400,
                request(
                                "POST",
                                "/api/psychological-chat/session/start",
                                Map.of("initialMessage", ""),
                                alice)
                        .statusCode());
        assertEquals(
                400,
                request("GET", "/api/psychological-chat/sessions?pageNum=0", null, alice)
                        .statusCode());
        ok(request("POST", "/api/user/logout", null, alice));
        assertEquals(401, request("GET", "/api/user/current", null, alice).statusCode());
    }

    @Test
    void knowledgeDiaryFilesAndAnalytics() throws Exception {
        String admin = admin(), token = register("reader", 1);
        long category =
                ok(request("GET", "/api/knowledge/category/tree", null, null))
                        .getJSONArray("data")
                        .getJSONObject(0)
                        .getLong("id");
        var article =
                Map.of(
                        "title", "测试文章",
                        "content", "<p>内容</p><script>alert(1)</script>",
                        "categoryId", category,
                        "tags", "睡眠,放松");
        assertEquals(403, request("POST", "/api/knowledge/article", article, token).statusCode());
        String id =
                ok(request("POST", "/api/knowledge/article", article, admin))
                        .getJSONObject("data")
                        .getStr("id");
        assertEquals(404, request("GET", "/api/knowledge/article/" + id, null, null).statusCode());
        assertEquals(
                0,
                ok(request("GET", "/api/knowledge/article/page?status=0", null, null))
                        .getJSONObject("data")
                        .getLong("total"));
        ok(request("PUT", "/api/knowledge/article/" + id + "/status", Map.of("status", 1), admin));
        var detail =
                ok(request("GET", "/api/knowledge/article/" + id, null, null))
                        .getJSONObject("data");
        assertFalse(detail.getStr("content").contains("script"));
        assertEquals(2, detail.getJSONArray("tagArray").size());
        var diary =
                Map.of(
                        "diaryDate",
                        java.time.LocalDate.now().toString(),
                        "moodScore",
                        7,
                        "diaryContent",
                        "今天散步很开心",
                        "dominantEmotion",
                        "开心",
                        "sleepQuality",
                        4,
                        "stressLevel",
                        2);
        assertEquals(
                "COMPLETED",
                ok(request("POST", "/api/emotion-diary", diary, token))
                        .getJSONObject("data")
                        .getStr("analysisStatus"));
        failModel = true;
        assertEquals(
                "FAILED",
                ok(request("POST", "/api/emotion-diary", diary, token))
                        .getJSONObject("data")
                        .getStr("analysisStatus"));
        failModel = false;
        assertEquals(
                2,
                ok(request("GET", "/api/emotion-diary/admin/page?moodScreRange=7-10", null, admin))
                        .getJSONObject("data")
                        .getLong("total"));
        var stats =
                ok(request("GET", "/api/data-analytics/overview", null, admin))
                        .getJSONObject("data");
        assertEquals(2, stats.getJSONObject("systemOverview").getLong("totalDiaries"));
        assertEquals(7, stats.getJSONArray("emotionTrend").size());
        assertThrows(
                RuntimeException.class,
                () ->
                        storage.store(
                                new MockMultipartFile(
                                        "file", "evil.svg", "image/svg+xml", "<svg/>".getBytes())));
        assertThrows(RuntimeException.class, () -> storage.load("../../application.yml"));
        var png = new ByteArrayOutputStream();
        javax.imageio.ImageIO.write(
                new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_RGB),
                "png",
                png);
        var file =
                storage.store(
                        new MockMultipartFile("file", "cover.png", "image/png", png.toByteArray()));
        assertEquals(200, request("GET", file.get("filePath").toString(), null, null).statusCode());
        ok(request("DELETE", "/api/knowledge/article/" + id, null, admin));
        assertEquals(404, request("GET", "/api/knowledge/article/" + id, null, null).statusCode());
    }

    @Test
    void multipartUploadAndStreamFailure() throws Exception {
        String admin = admin(), regular = register("uploader", 1);
        var png = new ByteArrayOutputStream();
        javax.imageio.ImageIO.write(
                new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_RGB),
                "png",
                png);
        String boundary = "TestBoundary123";
        var body = new ByteArrayOutputStream();
        body.write(
                ("--"
                                + boundary
                                + "\r\n"
                                + "Content-Disposition: form-data; name=\"file\";"
                                + " filename=\"cover.png\"\r\n"
                                + "Content-Type: image/png\r\n\r\n")
                        .getBytes(StandardCharsets.UTF_8));
        body.write(png.toByteArray());
        body.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        for (String token : List.of(regular, admin)) {
            var req =
                    HttpRequest.newBuilder(
                                    URI.create("http://localhost:" + port + "/api/file/upload"))
                            .header("Authorization", "Bearer " + token)
                            .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                            .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray()))
                            .build();
            var response = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (token.equals(regular)) {
                assertEquals(403, response.statusCode());
            } else {
                var path = ok(response).getJSONObject("data").getStr("filePath");
                assertEquals(200, request("GET", path, null, null).statusCode());
            }
        }
        String id =
                ok(request(
                                "POST",
                                "/api/psychological-chat/session/start",
                                Map.of("initialMessage", "测试失败"),
                                regular))
                        .getJSONObject("data")
                        .getStr("sessionId");
        assertEquals(
                403,
                request(
                                "POST",
                                "/api/psychological-chat/stream",
                                Map.of("sessionId", id, "userMessage", "其他人"),
                                admin)
                        .statusCode());
        failModel = true;
        var stream =
                request(
                        "POST",
                        "/api/psychological-chat/stream",
                        Map.of("sessionId", id, "userMessage", "测试失败"),
                        regular);
        assertTrue(stream.body().contains("event:error"), stream.body());
        assertFalse(stream.body().contains("event:done"));
        assertEquals(
                1, jdbc.queryForObject("SELECT COUNT(*) FROM consultation_message", Long.class));
        failModel = false;
        var success =
                request(
                        "POST",
                        "/api/psychological-chat/stream",
                        Map.of("sessionId", id, "userMessage", "测试失败"),
                        regular);
        assertTrue(success.body().contains("event:done"), success.body());
        assertEquals(
                2, jdbc.queryForObject("SELECT COUNT(*) FROM consultation_message", Long.class));
        var legacy =
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/user/current"))
                        .header("token", regular)
                        .GET()
                        .build();
        ok(client.send(legacy, HttpResponse.BodyHandlers.ofString()));
    }

    // 重构回归：分页、排序、空字段清除和发布权限保持原接口行为
    @Test
    void articlePaginationNullableUpdatesAndAtomicReadCount() throws Exception {
        String adminToken = admin();
        long categoryId = jdbc.queryForObject("SELECT MIN(id) FROM knowledge_category", Long.class);
        jdbc.update(
                "UPDATE knowledge_category SET category_code=?,description=?,status=? WHERE id=?",
                "mental-health",
                "分类描述",
                1,
                categoryId);
        JSONObject category =
                ok(request("GET", "/api/knowledge/category/tree", null, null))
                        .getJSONArray("data")
                        .getJSONObject(0);
        assertEquals("mental-health", category.getStr("categoryCode"));
        assertEquals("分类描述", category.getStr("description"));
        assertEquals(1, category.getInt("status"));
        assertTrue(category.containsKey("createdAt"));
        assertNotNull(category.getJSONArray("children"));
        java.util.ArrayList<String> articleIds = new java.util.ArrayList<>();
        for (int index = 0; index < 3; index++) {
            Map<String, Object> body = new java.util.LinkedHashMap<>();
            body.put("title", "wrapper-article-" + index);
            body.put("content", "<p>正文</p>");
            body.put("categoryId", categoryId);
            body.put("summary", "待清空摘要");
            body.put("tags", "睡眠, 放松");
            String id =
                    ok(request("POST", "/api/knowledge/article", body, adminToken))
                            .getJSONObject("data")
                            .getStr("id");
            articleIds.add(id);
            ok(
                    request(
                            "PUT",
                            "/api/knowledge/article/" + id + "/status",
                            Map.of("status", 1),
                            adminToken));
            jdbc.update("UPDATE knowledge_article SET read_count=? WHERE id=?", index, id);
        }

        JSONObject page =
                ok(request(
                                "GET",
                                "/api/knowledge/article/page?pageNum=2&pageSize=2&title=wrapper&categoryId="
                                        + categoryId
                                        + "&sortField=readCount&sortDirection=asc",
                                null,
                                null))
                        .getJSONObject("data");
        assertEquals(3L, page.getLong("total"));
        assertEquals(2L, page.getLong("pages"));
        assertEquals(1, page.getJSONArray("records").size());
        JSONObject record = page.getJSONArray("records").getJSONObject(0);
        assertEquals(articleIds.get(2), record.getStr("id"));
        assertNotNull(record.getStr("categoryName"));
        assertNotNull(record.getStr("authorName"));
        assertFalse(record.containsKey("password"));
        assertEquals(
                0,
                ok(request("GET", "/api/knowledge/article/page?pageNum=3&pageSize=2", null, null))
                        .getJSONObject("data")
                        .getJSONArray("records")
                        .size());

        String articleId = articleIds.get(0);
        java.time.LocalDateTime publishedAt =
                jdbc.queryForObject(
                        "SELECT published_at FROM knowledge_article WHERE id=?",
                        java.time.LocalDateTime.class,
                        articleId);
        JSONObject updated =
                ok(request(
                                "PUT",
                                "/api/knowledge/article/" + articleId,
                                Map.of(
                                        "title",
                                        "updated",
                                        "content",
                                        "<p>新内容</p>",
                                        "categoryId",
                                        categoryId),
                                adminToken))
                        .getJSONObject("data");
        assertEquals(1, updated.getInt("status"));
        assertTrue(updated.containsKey("summary"));
        assertEquals(cn.hutool.json.JSONNull.NULL, updated.get("summary"));
        assertNull(
                jdbc.queryForObject(
                        "SELECT tags FROM knowledge_article WHERE id=?", String.class, articleId));
        assertEquals(0, updated.getJSONArray("tagArray").size());

        java.util.List<java.util.concurrent.CompletableFuture<Void>> requests =
                new java.util.ArrayList<>();
        for (int index = 0; index < 8; index++) {
            requests.add(
                    java.util.concurrent.CompletableFuture.runAsync(
                            () -> {
                                try {
                                    assertEquals(
                                            200,
                                            request(
                                                            "GET",
                                                            "/api/knowledge/article/" + articleId,
                                                            null,
                                                            null)
                                                    .statusCode());
                                } catch (Exception exception) {
                                    throw new RuntimeException(exception);
                                }
                            }));
        }
        java.util.concurrent.CompletableFuture.allOf(
                        requests.toArray(new java.util.concurrent.CompletableFuture<?>[0]))
                .join();
        assertEquals(
                8L,
                jdbc.queryForObject(
                        "SELECT read_count FROM knowledge_article WHERE id=?",
                        Long.class,
                        articleId));
        ok(
                request(
                        "PUT",
                        "/api/knowledge/article/" + articleId + "/status",
                        Map.of("status", 2),
                        adminToken));
        assertEquals(
                publishedAt,
                jdbc.queryForObject(
                        "SELECT published_at FROM knowledge_article WHERE id=?",
                        java.time.LocalDateTime.class,
                        articleId));
        assertEquals(
                404,
                request("GET", "/api/knowledge/article/" + articleId, null, null).statusCode());
    }

    // 重构回归：个人范围不能被请求参数覆盖，两个评分参数名都继续生效
    @Test
    void diaryOwnerFiltersDatesAndEmptyPages() throws Exception {
        String adminToken = admin();
        String alice = register("diaryalice", 1);
        String bob = register("diarybob", 1);
        long aliceId =
                ok(request("GET", "/api/user/current", null, alice))
                        .getJSONObject("data")
                        .getLong("id");
        long bobId =
                ok(request("GET", "/api/user/current", null, bob))
                        .getJSONObject("data")
                        .getLong("id");
        java.time.LocalDate today = java.time.LocalDate.now();
        jdbc.update(
                "INSERT INTO emotion_diary(user_id,diary_date,mood_score) VALUES(?,?,?)",
                aliceId,
                today,
                8);
        jdbc.update(
                "INSERT INTO emotion_diary(user_id,diary_date,mood_score) VALUES(?,?,?)",
                aliceId,
                today.minusDays(1),
                2);
        jdbc.update(
                "INSERT INTO emotion_diary(user_id,diary_date,mood_score) VALUES(?,?,?)",
                bobId,
                today,
                8);

        JSONObject personal =
                ok(request(
                                "GET",
                                "/api/emotion-diary/page?userId=" + bobId + "&moodScoreRange=7-10",
                                null,
                                alice))
                        .getJSONObject("data");
        assertEquals(1L, personal.getLong("total"));
        JSONObject diary = personal.getJSONArray("records").getJSONObject(0);
        assertEquals(aliceId, diary.getLong("userId"));
        assertEquals(today.toString(), diary.getStr("diaryDate"));
        assertEquals("UNAVAILABLE", diary.getStr("analysisStatus"));
        assertTrue(diary.containsKey("aiEmotionAnalysis"));
        assertEquals(cn.hutool.json.JSONNull.NULL, diary.get("aiEmotionAnalysis"));
        assertEquals("diaryalice", diary.getStr("username"));

        JSONObject filtered =
                ok(request(
                                "GET",
                                "/api/emotion-diary/admin/page?userId="
                                        + aliceId
                                        + "&moodScreRange=1-3",
                                null,
                                adminToken))
                        .getJSONObject("data");
        assertEquals(1L, filtered.getLong("total"));
        assertEquals(2, filtered.getJSONArray("records").getJSONObject(0).getInt("moodScore"));
        assertEquals(
                0,
                ok(request("GET", "/api/emotion-diary/page?pageNum=2&pageSize=2", null, alice))
                        .getJSONObject("data")
                        .getJSONArray("records")
                        .size());
    }

    // 重构回归：XML关联结果、时间映射、统计去重和无消息会话
    @Test
    void sessionSummaryAndAnalyticsPreserveAggregation() throws Exception {
        String adminToken = admin();
        String token = register("summaryuser", 1);
        long userId =
                ok(request("GET", "/api/user/current", null, token))
                        .getJSONObject("data")
                        .getLong("id");
        String sessionText =
                ok(request(
                                "POST",
                                "/api/psychological-chat/session/start",
                                Map.of("initialMessage", "第一条消息"),
                                token))
                        .getJSONObject("data")
                        .getStr("sessionId");
        long sessionId = ConsultationSessionService.parseId(sessionText);
        java.time.LocalDateTime start = java.time.LocalDate.now().atTime(9, 0);
        jdbc.update("UPDATE consultation_session SET started_at=? WHERE id=?", start, sessionId);
        jdbc.update(
                "UPDATE consultation_message SET created_at=? WHERE session_id=?",
                start.plusMinutes(10),
                sessionId);
        jdbc.update(
                "INSERT INTO consultation_message(session_id,sender_type,content,created_at)"
                        + " VALUES(?,?,?,?)",
                sessionId,
                2,
                "最后一条消息",
                start.plusMinutes(20));
        jdbc.update(
                "INSERT INTO consultation_session(user_id,session_title,started_at) VALUES(?,?,?)",
                userId,
                "空会话",
                start);
        JSONObject page =
                ok(request(
                                "GET",
                                "/api/psychological-chat/sessions?pageSize=1&pageNum=2",
                                null,
                                token))
                        .getJSONObject("data");
        assertEquals(2L, page.getLong("total"));
        JSONObject summary = page.getJSONArray("records").getJSONObject(0);
        assertEquals(sessionId, summary.getLong("id"));
        assertEquals(2L, summary.getLong("messageCount"));
        assertEquals("最后一条消息", summary.getStr("lastMessageContent"));
        assertEquals(20L, summary.getLong("durationMinutes"));
        assertNotNull(summary.getStr("lastMessageTime"));
        assertEquals("summaryuser", summary.getStr("username"));

        JSONObject stats =
                ok(request("GET", "/api/data-analytics/overview", null, adminToken))
                        .getJSONObject("data");
        assertEquals(1, stats.getJSONObject("systemOverview").getInt("activeUsers"));
        assertEquals(
                cn.hutool.json.JSONNull.NULL,
                stats.getJSONObject("systemOverview").get("avgMoodScore"));
        assertEquals(
                10.0,
                stats.getJSONObject("consultationStats").getDouble("avgDurationMinutes"),
                0.001);
        assertEquals(1, stats.getJSONArray("userActivity").getJSONObject(6).getInt("activeUsers"));
        assertEquals(
                2,
                stats.getJSONObject("consultationStats")
                        .getJSONArray("dailyTrend")
                        .getJSONObject(6)
                        .getInt("sessionCount"));
    }

    // 旧数据的开始时间可能为空，聚合结果仍应保留该会话并按0分钟计算
    @Test
    void analyticsHandlesSessionWithNullTimestamps() throws Exception {
        String adminToken = admin();
        long userId = ok(request("GET", "/api/user/current", null, adminToken))
                .getJSONObject("data").getLong("id");
        jdbc.update("INSERT INTO consultation_session(user_id,started_at) VALUES(?,NULL)", userId);
        JSONObject stats = ok(request("GET", "/api/data-analytics/overview", null, adminToken))
                .getJSONObject("data");
        assertEquals(1L, stats.getJSONObject("consultationStats").getLong("totalSessions"));
        assertEquals(0.0, stats.getJSONObject("consultationStats").getDouble("avgDurationMinutes"), 0.001);
    }

    // 第二步删除被外键拒绝时，第一步删除的消息必须随事务回滚
    @Test
    void sessionDeletionRollsBackWhenParentDeleteFails() throws Exception {
        String token = register("rollbackuser", 1);
        String sessionText =
                ok(request(
                                "POST",
                                "/api/psychological-chat/session/start",
                                Map.of("initialMessage", "不能丢失的消息"),
                                token))
                        .getJSONObject("data")
                        .getStr("sessionId");
        long sessionId = ConsultationSessionService.parseId(sessionText);
        jdbc.execute(
                "CREATE TABLE test_session_guard (session_id BIGINT REFERENCES"
                        + " consultation_session(id))");
        try {
            jdbc.update("INSERT INTO test_session_guard(session_id) VALUES(?)", sessionId);
            assertEquals(
                    500,
                    request(
                                    "DELETE",
                                    "/api/psychological-chat/sessions/" + sessionText,
                                    null,
                                    token)
                            .statusCode());
            assertEquals(
                    1L,
                    jdbc.queryForObject(
                            "SELECT COUNT(*) FROM consultation_message WHERE session_id=?",
                            Long.class,
                            sessionId));
            assertEquals(
                    1L,
                    jdbc.queryForObject(
                            "SELECT COUNT(*) FROM consultation_session WHERE id=?",
                            Long.class,
                            sessionId));
        } finally {
            jdbc.execute("DROP TABLE test_session_guard");
        }
    }

    @Test
    void invalidSessionIds() {
        for (String id : new String[] {null, "", "session_", "session_-1", "abc", "0"}) {
            assertThrows(RuntimeException.class, () -> ConsultationSessionService.parseId(id));
        }
    }
}
