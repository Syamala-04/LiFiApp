public class Main {
    public static void main(String[] args) {
        // Launch Sender
        new Thread(() -> Sender.main(args)).start();

        // Launch Receiver
        new Thread(() -> Receiver.main(args)).start();
    }
}
