import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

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
                message.setText(checkPassword(input.getText()));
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

    private static String checkPassword(String password) {
        return "Your password is: "+password;
    }
}