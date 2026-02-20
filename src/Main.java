import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;
import java.util.TreeSet;
import java.util.stream.Collectors;

class gui{

    public static TreeSet<String> dictionary;

    public static void main(String args[]) throws FileNotFoundException {
        JFrame frame = makeFrame();
        populateFrame(frame);
        frame.setVisible(true);
        ArrayList<String> tempArr = new ArrayList<>(370200);
        Scanner txtReader = new Scanner(new File("src/empty.txt"));
        while (txtReader.hasNextLine()) {
            tempArr.add(txtReader.nextLine());
        }
        dictionary = new TreeSet<>(tempArr);
    }

    private static void populateFrame(JFrame frame) {
        frame.getContentPane().add(new JSeparator(0));
        JLabel message = new JLabel("Test your password!",JLabel.CENTER);
        JTextField input = new JTextField("Password Here", 35);
        JButton button = new JButton("Check");
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String[] feedback = checkPassword(input.getText());
                StringBuilder output = new StringBuilder("<html>");
                for(String s : feedback) {
                    output.append(s).append("<br/>");
                }
                output.append("</html>");
                message.setText(output.toString());
            }
        });

        frame.getContentPane().add(input);
        frame.getContentPane().add(new JSeparator(0));
        frame.getContentPane().add(new JSeparator(0));
        frame.getContentPane().add(button);
        frame.getContentPane().add(new JSeparator(0));
        frame.getContentPane().add(new JSeparator(0));
        frame.getContentPane().add(message);
        frame.getContentPane().add(new JSeparator(0));
    }

    private static JFrame makeFrame() {
        JFrame frame = new JFrame("Password Checker");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        int width = gd.getDisplayMode().getWidth();
        int height = gd.getDisplayMode().getHeight();
        frame.setSize(width,height);
        GridLayout layout = new GridLayout(3,3, width/12,height/12);
        frame.getContentPane().setLayout(layout);
        return frame;
    }

    private static String[] checkPassword(String password) {
        ArrayList<String> feedback = new ArrayList<>();
        int score = 0;
        score = checkLength(password, feedback);
        score += checkUniqueChars(password, feedback);
        checkForBirthday(password, feedback);
        score += checkForWord(password, feedback);
        feedback.add("You scored: "+score);
        String[] returnFeedback = new String[feedback.size()];
        return feedback.toArray(returnFeedback);
    }

    private static int checkLength(String password, ArrayList<String> feedback) {
        int scoreModifier = 0;
        if (password.length() > 8) {
            scoreModifier += (int)Math.ceil(Math.log(password.length()));
        }
        else if (password.length() < 5) {
            feedback.add("Password is very short");
            scoreModifier -= 1;
        }
        else {
            feedback.add("Password is short");
        }
        return scoreModifier;
    }

    private static void checkForBirthday(String password, ArrayList<String> feedback) {
        ArrayList<String> possibleDates = new ArrayList<>();
        StringBuilder date = new StringBuilder();
        for(char c : password.toCharArray()) {
            if(charIsNum(c)) {
                if(date.length() < 5) {
                    date.append(c);
                }
            }
            else {
                if(date.length() == 1 || date.length() == 2 || date.length() == 4) {
                    possibleDates.add(date.toString());
                }
                date.delete(0,date.length());
                if(possibleDates.size() > 3) {
                    break;
                }
            }
        }
        if(date.length() == 1 || date.length() == 2 || date.length() == 4) {
            possibleDates.add(date.toString());
        }
        if (possibleDates.size() == 1 && possibleDates.get(0).length() == 4) {
            int year = Integer.parseInt(possibleDates.get(0));
            LocalDate today = LocalDate.now();
            LocalDate oldestDate = LocalDate.now().minusYears(99);
            LocalDate candidate = LocalDate.ofYearDay(year,1);
            if(candidate.isBefore(today) && candidate.isAfter(oldestDate)) {
                feedback.add("!Warning! It is risky to use your actual birthday in your password. If your birthday is known, it can make your password easier to guess. If your birth year is "+year+" consider changing your password!");
            }
        }
        if(possibleDates.size() == 3 && possibleDates.get(0).length() <= 2 && possibleDates.get(1).length() <= 2 && possibleDates.get(2).length() > 1) {
            LocalDate today = LocalDate.now();
            int possibleMonth = Integer.parseInt(possibleDates.get(0));
            int possibleDay = Integer.parseInt(possibleDates.get(1));
            int possibleYear = Integer.parseInt(possibleDates.get(2));
            if (possibleMonth > 12) {
                return;
            }
            if (possibleDay > 31) {
                return;
            }
            if (possibleDates.get(2).length() < 3) {
                if(possibleYear > (today.getYear() % 100)) { //cut the 100s place off
                    possibleYear = (((today.getYear() - 100) / 100) * 100) + possibleYear;
                }
            }
            else {
                possibleYear = ((today.getYear() / 100) * 100) + possibleYear;
            }
            LocalDate candidate = LocalDate.of(possibleYear, possibleMonth, possibleDay);
            feedback.add("!Warning! It is risky to use your actual birthday in your password. If your birthday is known, it can make your password easier to guess. If your birth date is "+candidate.getMonthValue()+"/"+candidate.getDayOfMonth()+"/"+candidate.getYear()+" consider changing your password!");
        }

    }

    private static int checkUniqueChars(String password, ArrayList<String> feedback) {
        int scoreModifier = 0;
        boolean hasLower = false, hasUpper = false, hasNum = false, hasSpecial = false;
        String uniqueChars = password.chars().distinct().mapToObj(c -> String.valueOf((char)c)).collect(Collectors.joining());
        for(char c : uniqueChars.toCharArray()) {
            if(c >= 65 && c <= 90) {//check for uppercase letter
                if(hasUpper) {
                    continue;
                }
                else {
                    hasUpper = true;
                }
            }
            else if (c >= 97 && c <= 122) {//check for lowercase letter
                if(hasLower) {
                    continue;
                }
                else {
                    hasLower = true;
                }
            }
            else if (charIsNum(c)) {//check for number
                if(hasNum) {
                    continue;
                }
                else {
                    hasNum = true;
                }
            }
            else {
                if(hasSpecial) {
                    continue;
                }
                else {
                    hasSpecial = true;
                }
            }
            if(hasUpper && hasLower && hasSpecial && hasNum) {
                break;
            }
        }
        if(hasUpper) {
            scoreModifier++;
        }
        else {
            feedback.add("Password lacks an uppercase letter.");
        }
        if(hasLower) {
            scoreModifier++;
        }
        else {
            feedback.add("Password lacks an lowercase letter.");
        }
        if(hasNum) {
            scoreModifier++;
        }
        else {
            feedback.add("Password lacks an number.");
        }
        if(hasSpecial) {
            scoreModifier++;
        }
        else {
            feedback.add("Password lacks an special character.");
        }
        if(uniqueChars.length() < password.length()/10) {
            feedback.add("Password uses the same characters repeatedly.");
            scoreModifier -= 2;
        }
        else {
            if(hasUpper && hasLower && hasSpecial && hasNum && uniqueChars.length() > 9) {
                feedback.add("Password has a strong variety of characters.");
            }
            scoreModifier += (int)Math.ceil(Math.log(uniqueChars.length()));
        }
        return scoreModifier;
    }

    public static int checkForWord(String password, ArrayList<String> feedback) {
        password = password.toLowerCase();
        ArrayList<String> possibleWords = new ArrayList<>();
        int start = 0;
        boolean allChars = false;
        for(int i = 0; i < password.length(); i++ ) {
            if (charIsLetter(password.charAt(i))) {
                if(!allChars) {
                    start = i;
                    allChars = true;
                }
            }
            else {
                possibleWords.add(password.substring(start,i));
                allChars = false;
            }
        }
        if (allChars) {
            possibleWords.add(password.substring(start));
        }
        for (String word : possibleWords) {
            if (word.length() > password.length()/2 && dictionary.contains(word)) {
                int percentage = (int)(((double)word.length()/(double)password.length())*100.0);
                if(word.equals("password")) {
                    if(password.length() == word.length()) {
                        feedback.add("Your password is the word \""+word+"\". Really!?");
                        return -10;
                    }
                    else {
                        feedback.add(percentage + "% of your password is the word \""+word+"\". Really!?");
                        return -9;
                    }
                }
                feedback.add(percentage + "% of your password is the word \""+word+"\" this is really easy to guess compared to a string of random characters.");
                return -5;
            }
        }
        return 0;
    }

    /**
     * Verifies if a character is a number 0-9.
     * @param c the character being analyzed
     * @return if the character is a number 0-9
     */
    private static boolean charIsNum(char c) {
        return c >= 48 && c <= 57;
    }


    /**
     * Verifies if a character is a letter A-z. Both lowercase and capital letters will return true.
     * @param c the character being analyzed
     * @return if the character is a letter A-z
     */
    private static boolean charIsLetter(char c) {
        return (c >= 97 && c <= 122) || (c >= 65 && c <= 90);
    }
}