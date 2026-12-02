
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class TriviaQuiz {

    private static final String BASE_URL = "https://opentdb.com/api.php";

    private static final int MIN_QUESTIONS = 1;
    private static final int MAX_QUESTIONS = 50;

    private static final Random random = new Random();

    public static void main(String[] args) throws Exception {
        Scanner in = new Scanner(System.in);
        System.out.println("=== Trivia Quiz ===");

        boolean playAgain = true;
        while (playAgain) {
            int amount = promptAmount(in);
            String difficulty = promptDifficulty(in);
            int categoryId = promptCategory(in);

            ArrayList<Question> questions = loadQuestions(amount, difficulty, categoryId);

            if (questions.size() == 0) {
                System.out.println("Sorry, no questions could be loaded.");
            } else {
                int score = playGame(questions, in);
                printFinalScore(score, questions.size());
            }

            playAgain = promptYesNo(in, "\nPlay again?");
        }
        System.out.println("Thanks for playing!");
    }

    public static int promptInt(Scanner in, String prompt, int min, int max) {
        int value = min - 1;
        while (value < min || value > max) {
            System.out.print(prompt);
            if (in.hasNextInt()) {
                value = in.nextInt();
            } else {
                in.next();

            }
            if (value < min || value > max) {
                System.out.println("Please enter a number from " + min + " to " + max + ".");

            }

        }
        return value;
    }

    public static int promptAmount(Scanner in) {
        return promptInt(in, "\nHow many questions?  (" + MIN_QUESTIONS + "-" + MAX_QUESTIONS + "): ", MIN_QUESTIONS,
                MAX_QUESTIONS);
    }

    public static String promptDifficulty(Scanner in) {
        System.out.println("\nChoose a difficulty:");
        System.out.println("  1) any");
        System.out.println("  2) easy");
        System.out.println("  3) medium");
        System.out.println("  4) hard");
        int choice = promptInt(in, "Your choice: ", 1, 4);

        String difficulty = "hard";
        if (choice == 1) {
            difficulty = "any";
        } else if (choice == 2) {
            difficulty = "easy";
        } else if (choice == 3) {
            difficulty = "medium";
        }
        return difficulty;
    }


    public static int promptCategory(Scanner in) {
        System.out.println("\nChoose a category:");
        System.out.println("  1) Any category");
        System.out.println("  2) General Knowledge");
        System.out.println("  3) Books");
        System.out.println("  4) Film");
        System.out.println("  5) Music");
        System.out.println("  6) Video Games");
        System.out.println("  7) Science & Nature");
        System.out.println("  8) Computers");
        System.out.println("  9) Mathematics");
        System.out.println("  10) Sports");
        System.out.println("  11) Geography");
        System.out.println("  12) History");
        System.out.println("  13) Animals");
        int choice = promptInt(in, "Your choice: ", 1, 13);
        return getCategoryId(choice);
    }

    
    public static int getCategoryId(int menuChoice) {
        int id = 0; 
        if (menuChoice == 2) {
            id = 9;
        }
        if (menuChoice == 3) {
            id = 10;
        }
        if (menuChoice == 4) {
            id = 11;
        }
        if (menuChoice == 5) {
            id = 12;
        }
        if (menuChoice == 6) {
            id = 15;
        }
        if (menuChoice == 7) {
            id = 17;
        }
        if (menuChoice == 8) {
            id = 18;
        }
        if (menuChoice == 9) {
            id = 19;
        }
        if (menuChoice == 10) {
            id = 21;
        }
        if (menuChoice == 11) {
            id = 22;
        }
        if (menuChoice == 12) {
            id = 23;
        }
        if (menuChoice == 13) {
            id = 27;
        }
        return id;
    }


    public static boolean promptYesNo(Scanner in, String prompt) {
        String answer = "";
        while (!answer.equals("y") && !answer.equals("n")) {
            System.out.print(prompt);
            answer = in.next().toLowerCase();
            if (!answer.equals("y") && !answer.equals("n")) {
                System.out.println("Please type y or n.");
            }
        }
        return answer.equals("y");
    }

  
    public static String buildUrl(int amount, String difficulty, int categoryId) {
        String url = BASE_URL + "?amount=" + amount;
        if (!difficulty.equals("any")) {
            url = url + "&difficulty=" + difficulty;
        }
        if (categoryId != 0) {
            url = url + "&category=" + categoryId;
        }
        url = url + "&type=multiple";
        return url;
    }

 
    public static String fetchQuestions(String url) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

  
        if (response.statusCode() == 200) {
            return response.body();
        } else {
            System.out.println("Request failed with status code: "
                    + response.statusCode());
            return null;
        }
    }

 
    public static int getResponseCode(String json) {
        String marker = "\"response_code\":";
        int start = json.indexOf(marker) + marker.length();
        return Integer.parseInt(json.substring(start, start + 1));
    }

 
    public static String getText(String chunk, String key) {
        String marker = "\"" + key + "\":\"";
        int start = chunk.indexOf(marker) + marker.length();
        int end = chunk.indexOf("\"", start);
        return cleanText(chunk.substring(start, end));
    }


    public static ArrayList<String> getIncorrectAnswers(String chunk) {
        ArrayList<String> answers = new ArrayList<>();

        String marker = "\"incorrect_answers\":[\"";
        int start = chunk.indexOf(marker) + marker.length();
        int end = chunk.indexOf("\"]", start); 

       
        String insideList = chunk.substring(start, end);
        String[] pieces = insideList.split("\",\"");
        for (int i = 0; i < pieces.length; i++) {
            answers.add(cleanText(pieces[i]));
        }
        return answers;
    }

   
    public static ArrayList<Question> parseQuestions(String json) {
        ArrayList<Question> questions = new ArrayList<>();

        if (json.contains("\"results\":[]")) {
            return questions; 
        }

       
        String resultsMarker = "\"results\":[";
        int start = json.indexOf(resultsMarker) + resultsMarker.length();

        boolean more = true;
        while (more) {
            
            int end = json.indexOf("},{", start);
            if (end == -1) {
                end = json.lastIndexOf("}]");
                more = false;
            }
            String chunk = json.substring(start, end + 1); 

            String text = getText(chunk, "question");
            String category = getText(chunk, "category");
            String difficulty = getText(chunk, "difficulty");
            String correct = getText(chunk, "correct_answer");
            ArrayList<String> incorrect = getIncorrectAnswers(chunk);

            questions.add(new Question(text, category, difficulty, correct, incorrect));

            start = end + 2; 
        }
        return questions;
    }

   
    public static String cleanText(String text) {
        text = text.replace("\\/", "/"); 

        text = text.replace("&quot;", "\"");
        text = text.replace("&#039;", "'");
        text = text.replace("&lt;", "<");
        text = text.replace("&gt;", ">");

        text = text.replace("&eacute;", "é");
        text = text.replace("&egrave;", "è");
        text = text.replace("&aacute;", "á");
        text = text.replace("&agrave;", "à");
        text = text.replace("&iacute;", "í");
        text = text.replace("&oacute;", "ó");
        text = text.replace("&uacute;", "ú");
        text = text.replace("&ouml;", "ö");
        text = text.replace("&uuml;", "ü");
        text = text.replace("&auml;", "ä");
        text = text.replace("&ntilde;", "ñ");
        text = text.replace("&ccedil;", "ç");

        text = text.replace("&rsquo;", "'");
        text = text.replace("&lsquo;", "'");
        text = text.replace("&ldquo;", "\"");
        text = text.replace("&rdquo;", "\"");
        text = text.replace("&hellip;", "...");
        text = text.replace("&deg;", "°");
        text = text.replace("&shy;", "");

        text = text.replace("&amp;", "&");
        return text;
    }

    
    public static ArrayList<Question> loadQuestions(int amount, String difficulty,
            int categoryId) throws Exception {
        String url = buildUrl(amount, difficulty, categoryId);
        System.out.println("\nFetching questions...");

        ArrayList<Question> questions = new ArrayList<>();
        String json = fetchQuestions(url);
        if (json == null) {
            return questions;
        }

        int code = getResponseCode(json);
        if (code == 0) {
            questions = parseQuestions(json);
        } else if (code == 1) {
            System.out.println("The database doesn't have that many questions for "
                    + "those choices. Try fewer questions or different settings.");
        } else if (code == 5) {
            System.out.println("Too many requests. Wait about 5 seconds and try again.");
        } else {
            System.out.println("The trivia server returned an error (code " + code + ").");
        }
        return questions;
    }

    
    public static ArrayList<String> buildChoices(Question q) {
        ArrayList<String> choices = new ArrayList<>(q.getIncorrectAnswers());
        int spot = random.nextInt(choices.size() + 1); 
        choices.add(spot, q.getCorrectAnswer());
        return choices;
    }

   
    public static boolean askQuestion(Question q, int number, int total, Scanner in) {
        ArrayList<String> choices = buildChoices(q);

        System.out.println("\nQuestion " + number + " of " + total
                + "  [" + q.getCategory() + " | " + q.getDifficulty() + "]");
        System.out.println(q.getText());
        for (int i = 0; i < choices.size(); i++) {
            System.out.println("  " + (i + 1) + ") " + choices.get(i));
        }

        int choice = promptInt(in, "Your answer (1-" + choices.size() + "): ",
                1, choices.size());
        String chosen = choices.get(choice - 1);

        if (chosen.equals(q.getCorrectAnswer())) {
            System.out.println("Correct!");
            return true;
        } else {
            System.out.println("Wrong. The correct answer was: " + q.getCorrectAnswer());
            return false;
        }
    }

    
    public static int playGame(ArrayList<Question> questions, Scanner in) {
        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            boolean correct = askQuestion(questions.get(i), i + 1, questions.size(), in);
            if (correct) {
                score++;
            }
            System.out.println("Score so far: " + score + "/" + (i + 1));
        }
        return score;
    }

    public static void printFinalScore(int score, int total) {
        double percent = 100.0 * score / total;

        System.out.println("\n=== Game Over ===");
        System.out.println("Final score: " + score + "/" + total
                + " (" + Math.round(percent) + "%)");

        if (percent == 100) {
            System.out.println("Perfect score! Amazing!");
        } else if (percent >= 70) {
            System.out.println("Great job!");
        } else if (percent >= 40) {
            System.out.println("Not bad. Try again to beat your score!");
        } else {
            System.out.println("Better luck next time!");
        }
    }
}

class Question {

    private String text;
    private String category;
    private String difficulty;
    private String correctAnswer;
    private ArrayList<String> incorrectAnswers;

    public Question(String text, String category, String difficulty,
            String correctAnswer, ArrayList<String> incorrectAnswers) {
        this.text = text;
        this.category = category;
        this.difficulty = difficulty;
        this.correctAnswer = correctAnswer;
        this.incorrectAnswers = incorrectAnswers;
    }

    public String getText() {
        return text;
    }

    public String getCategory() {
        return category;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public ArrayList<String> getIncorrectAnswers() {
        return incorrectAnswers;
    }
}
