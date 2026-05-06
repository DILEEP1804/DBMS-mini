package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import dao.QuestionDAO;
import model.Question;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public class QuizServer {

    public static void main(String[] args) throws Exception {
        // Create an HTTP server listening on port 8080
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Contexts (Routes)
        server.createContext("/", new StaticFileHandler());
        server.createContext("/api/questions", new QuestionApiHandler());

        server.setExecutor(null); // creates a default executor
        server.start();
        System.out.println("Server started on http://localhost:8080");
    }

    // Handler to serve static files (HTML, CSS, JS)
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String path = t.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }

            // Path to your frontend files
            File file = new File("." + path);
            if (file.exists() && !file.isDirectory()) {
                String contentType = "text/plain";
                if (path.endsWith(".html")) contentType = "text/html";
                else if (path.endsWith(".css")) contentType = "text/css";
                else if (path.endsWith(".js")) contentType = "application/javascript";

                t.getResponseHeaders().set("Content-Type", contentType);
                t.sendResponseHeaders(200, file.length());
                OutputStream os = t.getResponseBody();
                Files.copy(file.toPath(), os);
                os.close();
            } else {
                String response = "404 (Not Found)\n";
                t.sendResponseHeaders(404, response.length());
                OutputStream os = t.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
    }

    // Handler for API requests (/api/questions)
    static class QuestionApiHandler implements HttpHandler {
        private QuestionDAO questionDAO = new QuestionDAO();

        @Override
        public void handle(HttpExchange t) throws IOException {
            // CORS headers
            t.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            t.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            t.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            if ("OPTIONS".equalsIgnoreCase(t.getRequestMethod())) {
                t.sendResponseHeaders(204, -1);
                return;
            }

            if ("GET".equalsIgnoreCase(t.getRequestMethod())) {
                // Return all questions as JSON
                List<Question> questions = questionDAO.getAllQuestions();
                StringBuilder jsonResponse = new StringBuilder("[");
                for (int i = 0; i < questions.size(); i++) {
                    jsonResponse.append(questions.get(i).toJson());
                    if (i < questions.size() - 1) {
                        jsonResponse.append(",");
                    }
                }
                jsonResponse.append("]");

                byte[] responseBytes = jsonResponse.toString().getBytes(StandardCharsets.UTF_8);
                t.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
                t.sendResponseHeaders(200, responseBytes.length);
                OutputStream os = t.getResponseBody();
                os.write(responseBytes);
                os.close();

            } else if ("POST".equalsIgnoreCase(t.getRequestMethod())) {
                // Parse JSON payload (a simple manual parse since we don't use external libraries)
                InputStream is = t.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                
                Question newQuestion = parseJsonToQuestion(body);
                
                boolean success = questionDAO.addQuestion(newQuestion);
                String response = success ? "{\"status\":\"success\"}" : "{\"status\":\"error\"}";
                int statusCode = success ? 201 : 500;
                
                byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
                t.getResponseHeaders().set("Content-Type", "application/json");
                t.sendResponseHeaders(statusCode, responseBytes.length);
                OutputStream os = t.getResponseBody();
                os.write(responseBytes);
                os.close();
            } else {
                t.sendResponseHeaders(405, -1); // Method Not Allowed
            }
        }
        
        // A very basic JSON parser for our specific use-case to avoid using Gson/Jackson
        private Question parseJsonToQuestion(String json) {
            Question q = new Question();
            q.setSubject(extractJsonValue(json, "subject"));
            q.setQuestionText(extractJsonValue(json, "questionText"));
            q.setOptionA(extractJsonValue(json, "optionA"));
            q.setOptionB(extractJsonValue(json, "optionB"));
            q.setOptionC(extractJsonValue(json, "optionC"));
            q.setOptionD(extractJsonValue(json, "optionD"));
            q.setCorrectAnswer(extractJsonValue(json, "correctAnswer"));
            return q;
        }

        private String extractJsonValue(String json, String key) {
            String searchStr = "\"" + key + "\":\"";
            int startIndex = json.indexOf(searchStr);
            if (startIndex == -1) return "";
            startIndex += searchStr.length();
            int endIndex = json.indexOf("\"", startIndex);
            if (endIndex == -1) return "";
            return json.substring(startIndex, endIndex)
                       .replace("\\\"", "\"")
                       .replace("\\n", "\n")
                       .replace("\\\\", "\\");
        }
    }
}
