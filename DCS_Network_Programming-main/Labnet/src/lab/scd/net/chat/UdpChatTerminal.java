package lab.scd.net.chat;

import javax.swing.*;
import java.awt.*;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UdpChatTerminal extends JFrame {
    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;

    private DatagramSocket socket;
    private int myPort;
    private String partnerIp;
    private int partnerPort;
    private String terminalName;

    public UdpChatTerminal(String terminalName, int myPort, String partnerIp, int partnerPort) {
        this.terminalName = terminalName;
        this.myPort = myPort;
        this.partnerIp = partnerIp;
        this.partnerPort = partnerPort;

        // 1. GUI Setup
        setTitle("UDP Chat - " + terminalName + " (Port: " + myPort + ")");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Area for displaying received and sent messages in order
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        add(new JScrollPane(chatArea), BorderLayout.CENTER);

        // Bottom panel: input text field + Send button
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        messageField = new JTextField();
        sendButton = new JButton("Send");

        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // 2. Open DatagramSocket on local port
        try {
            socket = new DatagramSocket(myPort);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Cannot bind to port " + myPort + ": " + e.getMessage(), "Socket Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // 3. Thread 1: Listening / Receiving thread
        Thread receiveThread = new Thread(() -> {
            byte[] buffer = new byte[1024];
            while (!socket.isClosed()) {
                try {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);
                    String receivedMsg = new String(packet.getData(), 0, packet.getLength());
                    SwingUtilities.invokeLater(() -> chatArea.append(">> " + receivedMsg + "\n"));
                } catch (Exception e) {
                    if (!socket.isClosed()) {
                        e.printStackTrace();
                    }
                }
            }
        });
        receiveThread.start();

        // Send action on button click or Enter key
        sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage());

        setVisible(true);
    }

    // 4. Thread 2: Sending thread
    private void sendMessage() {
        String text = messageField.getText().trim();
        if (text.isEmpty()) return;

        messageField.setText("");
        String fullMessage = terminalName + ": " + text;

        // Display sent message locally
        chatArea.append("> " + text + "\n");

        Thread sendThread = new Thread(() -> {
            try {
                byte[] data = fullMessage.getBytes();
                InetAddress address = InetAddress.getByName(partnerIp);
                DatagramPacket packet = new DatagramPacket(data, data.length, address, partnerPort);
                socket.send(packet);
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> chatArea.append("[Send error: " + ex.getMessage() + "]\n"));
            }
        });
        sendThread.start();
    }

    public static void main(String[] args) {
        JTextField nameField = new JTextField("Terminal 2");
        JTextField myPortField = new JTextField("5001");
        JTextField partnerIpField = new JTextField("192.168.1.31");
        JTextField partnerPortField = new JTextField("5000");

        Object[] fields = {
                "Terminal Name:", nameField,
                "My Listening Port:", myPortField,
                "Partner IP (localhost or PC2 IP):", partnerIpField,
                "Partner Port:", partnerPortField
        };

        int option = JOptionPane.showConfirmDialog(null, fields, "UDP Chat Configuration", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            int myP = Integer.parseInt(myPortField.getText().trim());
            String pIp = partnerIpField.getText().trim();
            int pPort = Integer.parseInt(partnerPortField.getText().trim());

            SwingUtilities.invokeLater(() -> new UdpChatTerminal(name, myP, pIp, pPort));
        }
    }
}