package model;

public class Question {
    private int id;
    private String subject;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctAnswer;

    // Default constructor
    public Question() {}

    // Constructor without ID (for adding new questions)
    public Question(String subject, String questionText, String optionA, String optionB, String optionC, String optionD, String correctAnswer) {
        this.subject = subject;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctAnswer = correctAnswer;
    }

    // Constructor with ID
    public Question(int id, String subject, String questionText, String optionA, String optionB, String optionC, String optionD, String correctAnswer) {
        this.id = id;
        this.subject = subject;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctAnswer = correctAnswer;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public String getOptionA() { return optionA; }
    public void setOptionA(String optionA) { this.optionA = optionA; }
    public String getOptionB() { return optionB; }
    public void setOptionB(String optionB) { this.optionB = optionB; }
    public String getOptionC() { return optionC; }
    public void setOptionC(String optionC) { this.optionC = optionC; }
    public String getOptionD() { return optionD; }
    public void setOptionD(String optionD) { this.optionD = optionD; }
    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

    // Simple manual JSON conversion to avoid external libraries
    public String toJson() {
        return "{" +
                "\"id\":" + id + "," +
                "\"subject\":\"" + escapeJson(subject) + "\"," +
                "\"questionText\":\"" + escapeJson(questionText) + "\"," +
                "\"optionA\":\"" + escapeJson(optionA) + "\"," +
                "\"optionB\":\"" + escapeJson(optionB) + "\"," +
                "\"optionC\":\"" + escapeJson(optionC) + "\"," +
                "\"optionD\":\"" + escapeJson(optionD) + "\"," +
                "\"correctAnswer\":\"" + escapeJson(correctAnswer) + "\"" +
                "}";
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\b", "\\b")
                  .replace("\f", "\\f")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}
