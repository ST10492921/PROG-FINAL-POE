import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.UUID;

/**
 * Message system that supports:
 * - Registration/Login
 * - Sending messages
 * - Categorizing messages (Sent, Stored, Disregarded)
 * - Reading JSON (custom parser, no external library)
 * - Searching and deleting
 * - Displaying reports
 */
public class MessageSystem {

    private ArrayList<Message> sentMessages = new ArrayList<>();
    private ArrayList<Message> storedMessages = new ArrayList<>();
    private ArrayList<Message> disregardedMessages = new ArrayList<>();
    private ArrayList<Message> allMessages = new ArrayList<>();

    private ArrayList<String> messageHashes = new ArrayList<>();
    private ArrayList<String> messageIDs = new ArrayList<>();

    private String savedUsername;
    private String savedPassword;

    private Scanner scanner = new Scanner(System.in);

    // Required getters for JUnit
    public ArrayList<Message> getSentMessages() { return sentMessages; }
    public ArrayList<Message> getStoredMessages() { return storedMessages; }
    public ArrayList<Message> getDisregardedMessages() { return disregardedMessages; }
    public ArrayList<Message> getAllMessages() { return allMessages; }

    // ---------------- LOGIN SYSTEM ----------------

    public void start() {
        System.out.println("Welcome to the Message System");
        System.out.println("1. Register");
        System.out.println("2. Login");

        int option = scanner.nextInt();
        scanner.nextLine();

        if (option == 1) register();
        else if (option == 2) login();
        else start();
    }

    private void register() {
        System.out.println("Create a Username:");
        savedUsername = scanner.nextLine();

        System.out.println("Create a Password:");
        savedPassword = scanner.nextLine();

        login();
    }

    private void login() {
        System.out.println("Enter Username:");
        String username = scanner.nextLine();

        System.out.println("Enter Password:");
        String password = scanner.nextLine();

        if (username.equals(savedUsername) && password.equals(savedPassword)) {
            mainMenu();
        } else {
            login();
        }
    }

    // ---------------- MAIN MENU ----------------

    private void mainMenu() {
        System.out.println("\nMessage Menu:");
        System.out.println("1. Send Message");
        System.out.println("2. Show Messages");
        System.out.println("3. Quit");

        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 1) sendMessage();
        else if (choice == 2) showMessages();
        else System.exit(0);
    }

    // ---------------- SEND MESSAGE ----------------

    private void sendMessage() {
        System.out.println("Enter Recipient Number:");
        String recipient = scanner.nextLine();

        System.out.println("Enter Message Text:");
        String text = scanner.nextLine();

        System.out.println("Enter Flag (Sent / Stored / Disregard):");
        String flag = scanner.nextLine();

        String id = UUID.randomUUID().toString();
        String hash = generateHash(text);

        Message msg = new Message(recipient, text, flag, id, hash);

        allMessages.add(msg);
        messageIDs.add(id);
        messageHashes.add(hash);

        if (flag.equalsIgnoreCase("Sent")) sentMessages.add(msg);
        else if (flag.equalsIgnoreCase("Stored")) storedMessages.add(msg);
        else disregardedMessages.add(msg);

        System.out.println("Message saved successfully.");
        System.out.println("Message ID: " + id);
        System.out.println("Message Hash: " + hash);

        mainMenu();
    }

    // ---------------- SHOW MESSAGES ----------------

    private void showMessages() {
        System.out.println("\nShow Messages Menu:");
        System.out.println("1. Display sender and recipient of all sent messages");
        System.out.println("2. Display longest sent message");
        System.out.println("3. Search for a message by ID");
        System.out.println("4. Search all messages by recipient");
        System.out.println("5. Delete a message using message hash");
        System.out.println("6. Display sent message report");
        System.out.println("7. Load stored messages from JSON");
        System.out.println("8. Back to main menu");

        int opt = scanner.nextInt();
        scanner.nextLine();

        switch (opt) {
            case 1: displaySent(); break;
            case 2: displayLongest(); break;
            case 3: searchByID(); break;
            case 4: searchByRecipient(); break;
            case 5: deleteByHash(); break;
            case 6: displayReport(); break;
            case 7: readJSON(); break;
            default: mainMenu();
        }
    }

    // ---------------- OPTION 1 ----------------

    private void displaySent() {
        for (Message m : sentMessages) {
            System.out.println(
                "Sender: " + savedUsername +
                " | Recipient: " + m.getRecipient() +
                " | Message ID: " + m.getId()
            );
        }
        showMessages();
    }

    // ---------------- OPTION 2 ----------------

    private void displayLongest() {
        Message longest = null;

        for (Message m : sentMessages) {
            if (longest == null || m.getText().length() > longest.getText().length()) {
                longest = m;
            }
        }

        if (longest != null) System.out.println(longest.getText());
        showMessages();
    }

    // ---------------- OPTION 3 ----------------

    private void searchByID() {
        System.out.println("Enter Message ID:");
        String id = scanner.nextLine();

        for (Message m : allMessages) {
            if (m.getId().equals(id)) {
                System.out.println("Recipient: " + m.getRecipient());
                System.out.println("Message: " + m.getText());
            }
        }
        showMessages();
    }

    // ---------------- OPTION 4 ----------------

    private void searchByRecipient() {
        System.out.println("Enter recipient number:");
        String rec = scanner.nextLine();

        for (Message m : allMessages) {
            if (m.getRecipient().equals(rec)) {
                System.out.println("- " + m.getText());
            }
        }
        showMessages();
    }

    // ---------------- OPTION 5 ----------------

    private void deleteByHash() {
        System.out.println("Enter message hash:");
        String hash = scanner.nextLine();

        Message target = null;

        for (Message m : allMessages) {
            if (m.getHash().equals(hash)) {
                target = m;
            }
        }

        if (target != null) {
            allMessages.remove(target);
            sentMessages.remove(target);
            storedMessages.remove(target);
            disregardedMessages.remove(target);

            System.out.println("Message \"" + target.getText() + "\" deleted.");
        }

        showMessages();
    }

    // ---------------- OPTION 6 ----------------

    private void displayReport() {
        for (Message m : sentMessages) {
            System.out.println("Message Hash: " + m.getHash());
            System.out.println("Recipient: " + m.getRecipient());
            System.out.println("Message: " + m.getText());
            System.out.println("------------------------------");
        }
        showMessages();
    }

    // ---------------- OPTION 7: READ JSON ----------------

    private void readJSON() {
        try {
            // READ YOUR REAL FILE NAME HERE:
            String json = new String(Files.readAllBytes(Paths.get("614c475d-019a-4f64-bcab-1696e4b6c325.json")));

            json = json.replace("[", "").replace("]", "").trim();
            String[] objects = json.split("\\},\\s*\\{");

            for (String obj : objects) {
                obj = obj.replace("{", "").replace("}", "").trim();
                String[] fields = obj.split(",");

                String recipient = fields[0].split(":")[1].replace("\"", "").trim();
                String message = fields[1].split(":")[1].replace("\"", "").trim();
                String flag = fields[2].split(":")[1].replace("\"", "").trim();

                String id = UUID.randomUUID().toString();
                String hash = generateHash(message);

                Message m = new Message(recipient, message, flag, id, hash);

                storedMessages.add(m);
                allMessages.add(m);
            }

            System.out.println("Stored messages loaded from JSON.");

        } catch (Exception e) {
            System.out.println("Error reading JSON file.");
        }

        showMessages();
    }

    // ---------------- HASH FUNCTION ----------------

    private String generateHash(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] arr = md.digest(text.getBytes());

            StringBuilder sb = new StringBuilder();
            for (byte b : arr) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return "error";
        }
    }
}
