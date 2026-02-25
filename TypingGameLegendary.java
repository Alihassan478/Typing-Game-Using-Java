import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.*;

public class TypingGameLegendary extends JFrame {

    CardLayout cardLayout = new CardLayout();
    JPanel mainPanel = new JPanel(cardLayout);

    SplashPage splashPage;
    LoginPage loginPage;
    MenuPage menuPage;
    DifficultyPage difficultyPage;
    GamePage gamePage;
    ResultPage resultPage;
    LeaderboardPage leaderboardPage;

    String playerName = "Player";
    int xp = 0, level = 1;

    final String LEADERBOARD_FILE = "leaderboard.txt";

    public TypingGameLegendary() {

        setTitle("Typing Game Ultimate Edition");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        splashPage = new SplashPage();
        loginPage = new LoginPage();
        menuPage = new MenuPage();
        difficultyPage = new DifficultyPage();
        gamePage = new GamePage();
        resultPage = new ResultPage();
        leaderboardPage = new LeaderboardPage();

        mainPanel.add(splashPage, "Splash");
        mainPanel.add(loginPage, "Login");
        mainPanel.add(menuPage, "Menu");
        mainPanel.add(difficultyPage, "Difficulty");
        mainPanel.add(gamePage, "Game");
        mainPanel.add(resultPage, "Result");
        mainPanel.add(leaderboardPage, "Leaderboard");

        add(mainPanel);
        setVisible(true);

        cardLayout.show(mainPanel, "Splash");

        Timer splashTimer = new Timer(3000, e -> {
            cardLayout.show(mainPanel, "Login");
        });
        splashTimer.setRepeats(false);
        splashTimer.start();
    }

    // ---------------- SPLASH ----------------
    class SplashPage extends JPanel {
        SplashPage() {
            setLayout(new BorderLayout());
            setBackground(Color.BLACK);

            JLabel title = new JLabel("Typing Game & Accuracy", JLabel.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 40));
            title.setForeground(Color.CYAN);

            add(title, BorderLayout.CENTER);
        }
    }

    // ---------------- LOGIN ----------------
    class LoginPage extends JPanel {

        JTextField nameField = new JTextField(15);

        LoginPage() {
            setLayout(new GridBagLayout());
            setBackground(new Color(20, 20, 40));

            JLabel title = new JLabel("Enter Your Name");
            title.setFont(new Font("Segoe UI", Font.BOLD, 36));
            title.setForeground(Color.WHITE);

            JButton next = createButton("Continue");

            next.addActionListener(e -> {
                if (!nameField.getText().trim().isEmpty())
                    playerName = nameField.getText().trim();
                cardLayout.show(mainPanel, "Menu");
            });

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(15, 15, 15, 15);

            gbc.gridy = 0;
            add(title, gbc);
            gbc.gridy = 1;
            add(nameField, gbc);
            gbc.gridy = 2;
            add(next, gbc);
        }
    }

    // ---------------- MENU ----------------
    class MenuPage extends JPanel {

        MenuPage() {
            setLayout(new GridBagLayout());
            setBackground(new Color(15, 15, 50));

            JLabel title = new JLabel("MAIN MENU");
            title.setFont(new Font("Segoe UI", Font.BOLD, 40));
            title.setForeground(Color.CYAN);

            JButton start = createButton("Start Game");
            JButton board = createButton("Leaderboard");
            JButton exit = createButton("Exit");

            start.addActionListener(e ->
                    cardLayout.show(mainPanel, "Difficulty"));

            board.addActionListener(e -> {
                leaderboardPage.loadScores();
                cardLayout.show(mainPanel, "Leaderboard");
            });

            exit.addActionListener(e -> System.exit(0));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(20, 20, 20, 20);

            gbc.gridy = 0;
            add(title, gbc);
            gbc.gridy = 1;
            add(start, gbc);
            gbc.gridy = 2;
            add(board, gbc);
            gbc.gridy = 3;
            add(exit, gbc);
        }
    }

    // ---------------- DIFFICULTY ----------------
    class DifficultyPage extends JPanel {

        DifficultyPage() {
            setLayout(new GridBagLayout());
            setBackground(new Color(25, 25, 60));

            JLabel title = new JLabel("Select Difficulty");
            title.setFont(new Font("Segoe UI", Font.BOLD, 34));
            title.setForeground(Color.WHITE);

            JButton easy = createButton("Easy (50 sec)");
            JButton medium = createButton("Medium (35 sec)");
            JButton hard = createButton("Hard (25 sec)");

            easy.addActionListener(e -> startGame(50));
            medium.addActionListener(e -> startGame(35));
            hard.addActionListener(e -> startGame(25));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(15, 15, 15, 15);

            gbc.gridy = 0;
            add(title, gbc);
            gbc.gridy = 1;
            add(easy, gbc);
            gbc.gridy = 2;
            add(medium, gbc);
            gbc.gridy = 3;
            add(hard, gbc);
        }

        void startGame(int time) {
            gamePage.setTime(time);
            gamePage.startGame();
            cardLayout.show(mainPanel, "Game");
        }
    }

    // ---------------- GAME ----------------
    class GamePage extends JPanel {

        JTextPane sentencePane = new JTextPane();
        JTextField typingField = new JTextField();
        JLabel timerLabel = new JLabel();
        JProgressBar progressBar;

        String[] sentences = {
                "Java makes desktop apps powerful.",
                "Typing speed improves productivity.",
                "Software engineering builds scalable systems.",
                "Artificial intelligence will shape the future."
        };

        String currentSentence;
        Timer timer;
        int totalTime = 30;
        int timeLeft;
        boolean gameFinished = false;

        GamePage() {

            setLayout(new BorderLayout(20, 20));
            setBackground(new Color(10, 10, 25));

            sentencePane.setFont(new Font("Consolas", Font.PLAIN, 22));
            sentencePane.setEditable(false);

            typingField.setFont(new Font("Consolas", Font.PLAIN, 22));

            progressBar = new JProgressBar();
            progressBar.setStringPainted(true);

            typingField.addKeyListener(new KeyAdapter() {
                public void keyReleased(KeyEvent e) {
                    highlight();
                }
            });

            JButton submit = createButton("Submit");
            submit.addActionListener(e -> finishGame());

            JPanel center = new JPanel(new GridLayout(4, 1, 15, 15));
            center.add(sentencePane);
            center.add(typingField);
            center.add(timerLabel);
            center.add(progressBar);

            add(center, BorderLayout.CENTER);
            add(submit, BorderLayout.SOUTH);
        }

        void setTime(int sec) {
            totalTime = sec;
        }

        void startGame() {

            gameFinished = false;

            Random r = new Random();
            currentSentence = sentences[r.nextInt(sentences.length)];

            sentencePane.setText(currentSentence);
            typingField.setText("");

            timeLeft = totalTime;
            timerLabel.setText("Time: " + timeLeft);
            progressBar.setMaximum(totalTime);
            progressBar.setValue(timeLeft);

            if (timer != null)
                timer.stop();

            timer = new Timer(1000, e -> {
                timeLeft--;
                timerLabel.setText("Time: " + timeLeft);
                progressBar.setValue(timeLeft);

                if (timeLeft <= 0) {
                    finishGame();
                }
            });

            timer.start();
        }

        void finishGame() {

            if (gameFinished) return;
            gameFinished = true;

            if (timer != null)
                timer.stop();

            String typed = typingField.getText();
            double timeSpent = totalTime - timeLeft;
            if (timeSpent <= 0) timeSpent = 1;

            int correct = 0;
            for (int i = 0; i < Math.min(typed.length(), currentSentence.length()); i++)
                if (typed.charAt(i) == currentSentence.charAt(i))
                    correct++;

            double accuracy = (correct / (double) currentSentence.length()) * 100;

            double speed = typed.trim().isEmpty() ? 0 :
                    (typed.trim().split("\\s+").length / timeSpent) * 60;

            updateXPAndLevel(accuracy, speed);
            saveScore(playerName, accuracy, speed);

            resultPage.setResult(playerName, accuracy, speed, xp, level);
            cardLayout.show(mainPanel, "Result");
        }

        void highlight() {

            StyledDocument doc = sentencePane.getStyledDocument();

            Style normal = sentencePane.addStyle("normal", null);
            StyleConstants.setForeground(normal, Color.BLACK);
            doc.setCharacterAttributes(0, currentSentence.length(), normal, true);

            Style green = sentencePane.addStyle("green", null);
            StyleConstants.setForeground(green, Color.GREEN);

            Style red = sentencePane.addStyle("red", null);
            StyleConstants.setForeground(red, Color.RED);

            String typed = typingField.getText();

            for (int i = 0; i < typed.length() && i < currentSentence.length(); i++) {
                if (typed.charAt(i) == currentSentence.charAt(i))
                    doc.setCharacterAttributes(i, 1, green, false);
                else
                    doc.setCharacterAttributes(i, 1, red, false);
            }
        }
    }

    // ---------------- RESULT ----------------
    class ResultPage extends JPanel {

        JLabel resultLabel = new JLabel("", JLabel.CENTER);
        JLabel levelLabel = new JLabel("", JLabel.CENTER);

        ResultPage() {
            setLayout(new BorderLayout());

            resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
            levelLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));

            JButton playAgain = createButton("Play Again");
            JButton menu = createButton("Main Menu");

            playAgain.addActionListener(e ->
                    cardLayout.show(mainPanel, "Difficulty"));

            menu.addActionListener(e ->
                    cardLayout.show(mainPanel, "Menu"));

            add(resultLabel, BorderLayout.CENTER);
            add(levelLabel, BorderLayout.NORTH);

            JPanel panel = new JPanel();
            panel.add(playAgain);
            panel.add(menu);

            add(panel, BorderLayout.SOUTH);
        }

        void setResult(String name, double acc, double speed, int xpVal, int lvl) {
            resultLabel.setText(name + " | Accuracy: " +
                    String.format("%.2f", acc) +
                    "% | Speed: " +
                    String.format("%.2f", speed) + " WPM");

            levelLabel.setText("XP: " + xpVal + " | Level: " + lvl);
        }
    }

    // ---------------- LEADERBOARD (UPDATED TO TABLE) ----------------
    class LeaderboardPage extends JPanel {

        JTable table;
        DefaultTableModel tableModel;

        LeaderboardPage() {

            setLayout(new BorderLayout());

            String[] columns = {"Player Name", "Accuracy (%)", "Speed (WPM)"};
            tableModel = new DefaultTableModel(columns, 0);
            table = new JTable(tableModel);

            table.setFont(new Font("Consolas", Font.PLAIN, 18));
            table.setRowHeight(28);
            table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 18));

            JScrollPane scrollPane = new JScrollPane(table);

            JButton back = createButton("Back to Menu");
            back.addActionListener(e ->
                    cardLayout.show(mainPanel, "Menu"));

            add(scrollPane, BorderLayout.CENTER);
            add(back, BorderLayout.SOUTH);
        }

        void loadScores() {

            tableModel.setRowCount(0);

            List<String[]> rows = new ArrayList<>();

            try (BufferedReader br =
                         new BufferedReader(new FileReader(LEADERBOARD_FILE))) {

                String line;
                while ((line = br.readLine()) != null) {
                    rows.add(line.split(","));
                }

            } catch (Exception ignored) {}

            rows.sort((a, b) -> {
                double accA = Double.parseDouble(a[1]);
                double accB = Double.parseDouble(b[1]);
                return Double.compare(accB, accA);
            });

            int count = 0;
            for (String[] row : rows) {
                tableModel.addRow(row);
                count++;
                if (count == 10) break;
            }
        }
    }

    // ---------------- UTILITIES ----------------

    void saveScore(String name, double acc, double spd) {

        try (FileWriter fw = new FileWriter(LEADERBOARD_FILE, true)) {

            fw.write(name + "," +
                    String.format("%.2f", acc) + "," +
                    String.format("%.2f", spd) + "\n");

        } catch (Exception ignored) {}
    }

    void updateXPAndLevel(double acc, double spd) {

        xp += (int) (acc + spd);

        if (xp >= level * 100) {
            level++;
        }
    }

    JButton createButton(String text) {

        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 18));
        b.setPreferredSize(new Dimension(220, 50));
        return b;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new TypingGameLegendary());
    }
}