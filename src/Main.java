import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.stream.Collectors;

class gui{
    public static void main(String args[]){
        JFrame frame = makeFrame();
        populateFrame(frame);
        frame.setVisible(true);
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
        score += checkUniqueChars(password, feedback);
        feedback.add("You scored: "+score);
        String[] returnFeedback = new String[feedback.size()];
        return feedback.toArray(returnFeedback);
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
        if(uniqueChars.length() < 6) {
            feedback.add("Password uses the same characters repeatedly.");
            scoreModifier -= (8-uniqueChars.length());
        }
        else {
            if(hasUpper && hasLower && hasSpecial && hasNum && uniqueChars.length() > 9) {
                feedback.add("Password has a strong variety of characters.");
            }
            scoreModifier += (int)Math.ceil(Math.log(uniqueChars.length()));
        }
        return scoreModifier;
    }

    /**
     * Verifies if a character is a number 0-9.
     * @param c the character being analyzed
     * @return if the character is a number 0-9
     */
    private static boolean charIsNum(char c) {
        return c >= 48 && c <= 57;
    }
}