import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class Client {

    private JFrame frame;
    private JTextArea chatArea;
    private JTextField inputField;
    private DefaultListModel<String> userModel;
    private JList<String> userList;

    private BufferedReader in;
    private PrintWriter out;

    private String name;
    private String currentChat = "";

    public Client() {
        frame = new JFrame("Java Chat Application");

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);

        inputField = new JTextField();

        JButton sendBtn = new JButton("Send");

        userModel = new DefaultListModel<>();
        userList = new JList<>(userModel);

        JLabel top = new JLabel("User: ");
        top.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        frame.setLayout(new BorderLayout());
        frame.add(top, BorderLayout.NORTH);
        frame.add(new JScrollPane(chatArea), BorderLayout.CENTER);
        frame.add(new JScrollPane(userList), BorderLayout.WEST);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(inputField, BorderLayout.CENTER);
        bottom.add(sendBtn, BorderLayout.EAST);
        frame.add(bottom, BorderLayout.SOUTH);

        frame.setSize(900, 550);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        sendBtn.addActionListener(e -> send());
        inputField.addActionListener(e -> send());

        userList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    currentChat = userList.getSelectedValue();
                    chatArea.setText("");
                }
            }
        });
    }

    private void send() {
        String msg = inputField.getText().trim();
        if (msg.isEmpty())
            return;

        if (currentChat.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Select a user first!");
            return;
        }

        out.println("PRIVATE:" + currentChat + ":" + msg);
        inputField.setText("");
    }

    public void start() {
        try {
            name = JOptionPane.showInputDialog(frame, "Enter your name:");
            Socket socket = new Socket("localhost", 5555);

            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            out.println(name);

            JLabel label = (JLabel) frame.getContentPane()
                    .getComponent(0);
            label.setText("User: " + name);

            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {

                        if (msg.startsWith("ONLINE:")) {
                            userModel.clear();
                            String[] users = msg.substring(7).split(",");
                            for (String u : users) {
                                if (!u.equals(name) && !u.isEmpty()) {
                                    userModel.addElement(u);
                                }
                            }
                        }

                        if (msg.startsWith("MSG:")) {
                            String[] p = msg.split(":", 3);
                            if (p[1].equals(name))
                                chatArea.append("Me: " + p[2] + "\n");
                            else
                                chatArea.append(p[1] + ": " + p[2] + "\n");
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Disconnected");
                }
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new Client().start();
    }
}
