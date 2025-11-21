public class Message {
    private String recipient;
    private String text;
    private String flag;
    private String id;
    private String hash;

    public Message(String recipient, String text, String flag, String id, String hash) {
        this.recipient = recipient;
        this.text = text;
        this.flag = flag;
        this.id = id;
        this.hash = hash;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getText() {
        return text;
    }

    public String getFlag() {
        return flag;
    }

    public String getId() {
        return id;
    }

    public String getHash() {
        return hash;
    }
}
