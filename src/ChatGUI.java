import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ChatGUI extends JFrame {

    private JPanel usersPanel;
    private JPanel chatPanel;
    private JScrollPane scrollPane;
    private JTextField input;
    private JLabel typingLabel;
    private JLabel chatWithLabel;

    private String currentUser;
    private String selectedUser = "ALL";

    private ChatServer_itf server;

    private Map<String, Color> userColors = new HashMap<>();
    private Random random = new Random();

    public ChatGUI(String username) {
        this.currentUser = username;
        setupUI();
    }

    public void setServer(ChatServer_itf server) {
        this.server = server;
    }

    private void setupUI() {

        setTitle("Chat - " + currentUser);
        setSize(950, 650);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                exitChat();
            }
        });

        // ===== USERS PANEL =====
        usersPanel = new JPanel();
        usersPanel.setLayout(new BoxLayout(usersPanel, BoxLayout.Y_AXIS));
        usersPanel.setBackground(new Color(35,35,35));
        usersPanel.setPreferredSize(new Dimension(200,0));
        usersPanel.setBorder(new EmptyBorder(10,5,10,5));

        add(usersPanel, BorderLayout.WEST);

        // ===== CHAT PANEL =====
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(new Color(240,240,240));

        scrollPane = new JScrollPane(chatPanel);
        scrollPane.setBorder(null);

        add(scrollPane, BorderLayout.CENTER);

        // ===== TOP BAR =====
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);

        chatWithLabel = new JLabel(" Chatting with: ALL");
        chatWithLabel.setBorder(new EmptyBorder(10,10,5,10));

        typingLabel = new JLabel(" ");
        typingLabel.setForeground(Color.GRAY);
        typingLabel.setBorder(new EmptyBorder(0,10,5,10));

        topPanel.add(chatWithLabel, BorderLayout.WEST);
        topPanel.add(typingLabel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // ===== INPUT PANEL =====
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(new EmptyBorder(10,10,10,10));
        inputPanel.setBackground(Color.WHITE);

        input = new JTextField();
        input.setFont(new Font("Arial", Font.PLAIN, 14));
        input.addActionListener(e -> sendMessage());

        input.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                try {
                    if (server != null)
                        server.typing(currentUser, selectedUser);
                } catch (Exception ignored) {}
            }
        });

        JButton sendBtn = new JButton("Send");
        sendBtn.setBackground(new Color(0,120,215));
        sendBtn.setForeground(Color.WHITE);
        sendBtn.addActionListener(e -> sendMessage());

        JButton exitBtn = new JButton("Exit");
        exitBtn.setBackground(new Color(200,60,60));
        exitBtn.setForeground(Color.WHITE);
        exitBtn.addActionListener(e -> exitChat());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(Color.WHITE);
        buttons.add(sendBtn);
        buttons.add(exitBtn);

        inputPanel.add(input, BorderLayout.CENTER);
        inputPanel.add(buttons, BorderLayout.EAST);

        add(inputPanel, BorderLayout.SOUTH);

        addUser("ALL");

        setVisible(true);
    }

    private void exitChat() {
        try {
            if (server != null)
                server.leave(currentUser);
        } catch (Exception ignored) {}

        dispose();
        System.exit(0);
    }

    private void sendMessage() {
        try {
            String msg = input.getText().trim();
            if (msg.isEmpty()) return;

            input.setText("");
            typingLabel.setText(" ");

            server.sendMessage(currentUser, selectedUser, msg);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== USERS LIST =====

    public void addUser(String username) {

        if (username.equals(currentUser)) return;

        for (Component c : usersPanel.getComponents()) {
            if (c instanceof JButton &&
                    ((JButton)c).getText().equals(username))
                return;
        }

        JButton btn = new JButton(username);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
        btn.setBackground(new Color(60,60,60));
        btn.setForeground(Color.WHITE);

        btn.addActionListener(e -> {
            selectedUser = username;
            chatWithLabel.setText(" Chatting with: " + username);
        });

        usersPanel.add(btn);
        usersPanel.revalidate();
        usersPanel.repaint();
    }

    public void removeUser(String username) {
        for (Component c : usersPanel.getComponents()) {
            if (c instanceof JButton &&
                    ((JButton)c).getText().equals(username)) {
                usersPanel.remove(c);
                break;
            }
        }
        usersPanel.revalidate();
        usersPanel.repaint();
    }

    // ===== DISPLAY MESSAGE =====

    public void displayMessage(String msg) {

        boolean isSystem =
                msg.contains("joined the chat") ||
                msg.contains("left the chat");

        String time =
                new SimpleDateFormat("HH:mm").format(new Date());

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(5,10,5,10));

        if (isSystem) {
            JLabel systemLabel =
                    new JLabel("[" + time + "] " + msg, SwingConstants.CENTER);
            systemLabel.setForeground(Color.GRAY);
            wrapper.add(systemLabel, BorderLayout.CENTER);
        } else {

            boolean mine = msg.startsWith(currentUser + " :");

            String sender = msg.split(" :")[0];
            String text = msg.substring(sender.length() + 3);

            Color userColor = userColors.computeIfAbsent(sender,
                    k -> new Color(
                            random.nextInt(200),
                            random.nextInt(200),
                            random.nextInt(200)));

            JPanel messagePanel = new JPanel();
            messagePanel.setLayout(new BorderLayout());
            messagePanel.setOpaque(false);

            // Avatar
            JLabel avatar = new JLabel(
                    sender.substring(0,1).toUpperCase(),
                    SwingConstants.CENTER);
            avatar.setPreferredSize(new Dimension(40,40));
            avatar.setOpaque(true);
            avatar.setForeground(Color.WHITE);
            avatar.setBackground(userColor);
            avatar.setFont(new Font("Arial", Font.BOLD, 16));
            avatar.setBorder(BorderFactory.createLineBorder(Color.WHITE,2));

            // Bubble
            JLabel bubble = new JLabel(
                    "<html><div style='padding:8px'>" +
                            text + "<br><small>" + time +
                            "</small></div></html>");

            bubble.setOpaque(true);
            bubble.setBorder(new EmptyBorder(5,10,5,10));

            if (mine) {
                bubble.setBackground(new Color(180,230,180));
                messagePanel.add(bubble, BorderLayout.EAST);
                messagePanel.add(avatar, BorderLayout.WEST);
            } else {
                bubble.setBackground(Color.WHITE);
                messagePanel.add(avatar, BorderLayout.WEST);
                messagePanel.add(bubble, BorderLayout.CENTER);
            }

            wrapper.add(messagePanel,
                    mine ? BorderLayout.EAST : BorderLayout.WEST);
        }

        chatPanel.add(wrapper);
        chatPanel.revalidate();
        chatPanel.repaint();

        JScrollBar vertical =
                scrollPane.getVerticalScrollBar();
        vertical.setValue(vertical.getMaximum());
    }

    public void showTyping(String username) {
        typingLabel.setText(" " + username + " is typing...");
    }
}
