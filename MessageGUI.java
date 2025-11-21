import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.UUID;

public class MessageGUI extends JFrame {

    // Layout and main panel
    private CardLayout cardLayout;
    private JPanel mainPanel;

    // Login data
    private String savedUsername;
    private String savedPassword;
    private boolean loggedIn = false;

    // Message storage
    private ArrayList<Message> allMessages = new ArrayList<>();
    private ArrayList<Message> sentMessages = new ArrayList<>();
    private ArrayList<Message> storedMessages = new ArrayList<>();
    private ArrayList<Message> disregardedMessages = new ArrayList<>();

    // Send screen components
    private JTextField recipientField;
    private JTextArea messageArea;
    private JComboBox<String> flagBox;
    private JTextArea sendOutputArea;

    // View screen components
    private JTextArea viewArea;

    public MessageGUI() {
        setTitle("Message System - GUI");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Screens
        mainPanel.add(createAuthScreen(), "AUTH");
        mainPanel.add(createSendScreen(), "SEND");
        mainPanel.add(createViewScreen(), "VIEW");
        mainPanel.add(createAdvancedScreen(), "ADV");

        add(mainPanel);

        // Load the 5 test messages into the system
        loadTestMessages();

        // Start on login/register screen
        cardLayout.show(mainPanel, "AUTH");

        setVisible(true);
    }

    // ---------- SCREEN 1: REGISTER / LOGIN ----------

    private JPanel createAuthScreen() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("Register or Login", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 9));

        JPanel form = new JPanel(new GridLayout(3, 2, 4, 4));

        JLabel userLabel = new JLabel("Username:");
        JLabel passLabel = new JLabel("Password:");

        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();

        JButton registerBtn = new JButton("Register");
        JButton loginBtn = new JButton("Login");

        JLabel statusLabel = new JLabel(" ");

        form.add(userLabel);
        form.add(userField);
        form.add(passLabel);
        form.add(passField);
        form.add(registerBtn);
        form.add(loginBtn);

        panel.add(title, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(statusLabel, BorderLayout.SOUTH);

        registerBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                savedUsername = userField.getText().trim();
                savedPassword = new String(passField.getPassword()).trim();

                if (savedUsername.isEmpty() || savedPassword.isEmpty()) {
                    statusLabel.setText("Please enter username and password.");
                } else {
                    statusLabel.setText("Registration successful.");
                }
            }
        });

        loginBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String u = userField.getText().trim();
                String p = new String(passField.getPassword()).trim();

                if (savedUsername == null || savedPassword == null) {
                    statusLabel.setText("Please register first.");
                    return;
                }

                if (u.equals(savedUsername) && p.equals(savedPassword)) {
                    loggedIn = true;
                    statusLabel.setText("Login successful.");
                    cardLayout.show(mainPanel, "SEND");
                } else {
                    loggedIn = false;
                    statusLabel.setText("Incorrect login details.");
                }
            }
        });

        return panel;
    }

    // ---------- SCREEN 2: SEND MESSAGE ----------

    private JPanel createSendScreen() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("Send Message", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 4, 4));

        JLabel recLabel = new JLabel("Recipient Number:");
        JLabel msgLabel = new JLabel("Message Text:");
        JLabel flagLabel = new JLabel("Flag (Sent / Stored / Disregard):");

        recipientField = new JTextField();
        messageArea = new JTextArea(4, 10);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        JScrollPane msgScroll = new JScrollPane(messageArea);

        flagBox = new JComboBox<>(new String[]{"Sent", "Stored", "Disregard"});

        JButton sendBtn = new JButton("Send Message");
        JButton viewBtn = new JButton("View All Messages");
        JButton backBtn = new JButton("Back to Login");

        form.add(recLabel);
        form.add(recipientField);
        form.add(msgLabel);
        form.add(msgScroll);
        form.add(flagLabel);
        form.add(flagBox);
        form.add(sendBtn);
        form.add(viewBtn);

        sendOutputArea = new JTextArea(4, 10);
        sendOutputArea.setEditable(false);
        JScrollPane outScroll = new JScrollPane(sendOutputArea);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(outScroll, BorderLayout.CENTER);
        bottom.add(backBtn, BorderLayout.SOUTH);

        panel.add(title, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        sendBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                handleSendMessage();
            }
        });

        viewBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateViewArea();
                cardLayout.show(mainPanel, "VIEW");
            }
        });

        backBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "AUTH");
            }
        });

        return panel;
    }

    private void handleSendMessage() {
        if (!loggedIn) {
            JOptionPane.showMessageDialog(this, "Please login first.");
            return;
        }

        String recipient = recipientField.getText().trim();
        String text = messageArea.getText().trim();
        String flag = (String) flagBox.getSelectedItem();

        if (recipient.isEmpty() || text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter recipient and message.");
            return;
        }

        String id = UUID.randomUUID().toString();
        String hash = generateHash(text);

        Message msg = new Message(recipient, text, flag, id, hash);

        allMessages.add(msg);
        if (flag.equalsIgnoreCase("Sent")) {
            sentMessages.add(msg);
        } else if (flag.equalsIgnoreCase("Stored")) {
            storedMessages.add(msg);
        } else {
            disregardedMessages.add(msg);
        }

        sendOutputArea.setText("Message saved successfully.\n");
        sendOutputArea.append("Message ID: " + id + "\n");
        sendOutputArea.append("Message Hash: " + hash + "\n");
        sendOutputArea.append("Flag: " + flag + "\n");

        recipientField.setText("");
        messageArea.setText("");
    }

    // ---------- SCREEN 3: VIEW ALL MESSAGES ----------

    private JPanel createViewScreen() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("All Messages (Test Data + User Messages)", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        viewArea = new JTextArea();
        viewArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(viewArea);

        JButton refreshBtn = new JButton("Refresh");
        JButton advancedBtn = new JButton("Advanced Features");
        JButton backBtn = new JButton("Back to Send");

        JPanel bottom = new JPanel();
        bottom.add(refreshBtn);
        bottom.add(advancedBtn);
        bottom.add(backBtn);

        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        refreshBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateViewArea();
            }
        });

        advancedBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "ADV");
            }
        });

        backBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "SEND");
            }
        });

        return panel;
    }

    private void updateViewArea() {
        StringBuilder sb = new StringBuilder();
        if (allMessages.isEmpty()) {
            sb.append("No messages in the system.\n");
        } else {
            for (Message m : allMessages) {
                sb.append("Recipient: ").append(m.getRecipient()).append("\n");
                sb.append("Message: ").append(m.getText()).append("\n");
                sb.append("Flag: ").append(m.getFlag()).append("\n");
                sb.append("ID: ").append(m.getId()).append("\n");
                sb.append("Hash: ").append(m.getHash()).append("\n");
                sb.append("--------------------------------------\n");
            }
        }
        viewArea.setText(sb.toString());
    }

    // ---------- SCREEN 4: ADVANCED FEATURES ----------

    private JPanel createAdvancedScreen() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("Advanced Message Functions", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        JPanel form = new JPanel(new GridLayout(6, 2, 4, 4));

        // Search by Recipient
        JLabel recSearchLabel = new JLabel("Search by Recipient:");
        JTextField recSearchField = new JTextField();
        JButton recSearchBtn = new JButton("Search");

        // Search by ID
        JLabel idSearchLabel = new JLabel("Search by Message ID:");
        JTextField idSearchField = new JTextField();
        JButton idSearchBtn = new JButton("Search");

        // Delete by Hash
        JLabel hashDeleteLabel = new JLabel("Delete Message by Hash:");
        JTextField hashDeleteField = new JTextField();
        JButton hashDeleteBtn = new JButton("Delete");

        // Longest Message
        JButton longestBtn = new JButton("Show Longest Message");

        // Sent-only Report
        JButton sentReportBtn = new JButton("Show Sent Messages Report");

        // Results area
        JTextArea results = new JTextArea();
        results.setEditable(false);
        JScrollPane scroll = new JScrollPane(results);

        // Add fields
        form.add(recSearchLabel);
        form.add(recSearchField);
        form.add(recSearchBtn);
        form.add(new JLabel());

        form.add(idSearchLabel);
        form.add(idSearchField);
        form.add(idSearchBtn);
        form.add(new JLabel());

        form.add(hashDeleteLabel);
        form.add(hashDeleteField);
        form.add(hashDeleteBtn);
        form.add(new JLabel());

        form.add(longestBtn);
        form.add(sentReportBtn);

        // Back button
        JButton backBtn = new JButton("Back to View");

        JPanel bottom = new JPanel();
        bottom.add(backBtn);

        panel.add(title, BorderLayout.NORTH);
        panel.add(form, BorderLayout.CENTER);
        panel.add(scroll, BorderLayout.SOUTH);
        panel.add(bottom, BorderLayout.EAST);

        // ---------------- BUTTON ACTIONS ----------------

        recSearchBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String r = recSearchField.getText().trim();
                results.setText("");

                for (Message m : allMessages) {
                    if (m.getRecipient().equals(r)) {
                        results.append("Recipient: " + m.getRecipient() + "\n");
                        results.append("Message: " + m.getText() + "\n");
                        results.append("Flag: " + m.getFlag() + "\n");
                        results.append("----------------------------------\n");
                    }
                }
            }
        });

        idSearchBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String id = idSearchField.getText().trim();
                results.setText("");

                for (Message m : allMessages) {
                    if (m.getId().equals(id)) {
                        results.append("Recipient: " + m.getRecipient() + "\n");
                        results.append("Message: " + m.getText() + "\n");
                        results.append("Flag: " + m.getFlag() + "\n");
                        results.append("----------------------------------\n");
                    }
                }
            }
        });

        hashDeleteBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String hash = hashDeleteField.getText().trim();
                boolean removed = false;

                ArrayList<Message> copy = new ArrayList<>(allMessages);
                for (Message m : copy) {
                    if (m.getHash().equals(hash)) {
                        allMessages.remove(m);
                        sentMessages.remove(m);
                        storedMessages.remove(m);
                        disregardedMessages.remove(m);
                        removed = true;
                    }
                }

                if (removed) {
                    results.setText("Message successfully deleted.\n");
                } else {
                    results.setText("No message found with that hash.\n");
                }
            }
        });

        longestBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (allMessages.isEmpty()) {
                    results.setText("No messages available.\n");
                    return;
                }

                Message longest = allMessages.get(0);
                for (Message m : allMessages) {
                    if (m.getText().length() > longest.getText().length()) {
                        longest = m;
                    }
                }

                results.setText("Longest Message:\n");
                results.append("Recipient: " + longest.getRecipient() + "\n");
                results.append("Message: " + longest.getText() + "\n");
                results.append("Flag: " + longest.getFlag() + "\n");
            }
        });

        sentReportBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                results.setText("");
                for (Message m : sentMessages) {
                    results.append("Message Hash: " + m.getHash() + "\n");
                    results.append("Recipient: " + m.getRecipient() + "\n");
                    results.append("Message: " + m.getText() + "\n");
                    results.append("----------------------------------\n");
                }
            }
        });

        backBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel, "VIEW");
            }
        });

        return panel;
    }

    // ---------- LOAD TEST DATA MESSAGES 1–5 ----------

    private void loadTestMessages() {
        addTestMessage("+27834557896", "Did you get the cake?", "Sent");
        addTestMessage("+27838884567", "Where are you? You are late! I have asked you to be on time.", "Stored");
        addTestMessage("+27834484567", "Yohoooo, I am at your gate.", "Disregard");
        addTestMessage("0838884567", "It is dinner time !", "Sent");
        addTestMessage("+27838884567", "Ok, I am leaving without you.", "Stored");
    }

    private void addTestMessage(String recipient, String text, String flag) {
        String id = UUID.randomUUID().toString();
        String hash = generateHash(text);
        Message msg = new Message(recipient, text, flag, id, hash);

        allMessages.add(msg);
        if (flag.equalsIgnoreCase("Sent")) {
            sentMessages.add(msg);
        } else if (flag.equalsIgnoreCase("Stored")) {
            storedMessages.add(msg);
        } else {
            disregardedMessages.add(msg);
        }
    }

    // ---------- HASH FUNCTION ----------

    private String generateHash(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] arr = md.digest(text.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : arr) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return "error";
        }
    }
}
