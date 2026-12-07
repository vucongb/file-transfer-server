package ServerFramework;

import java.util.ArrayList;
import javax.swing.*;
import java.awt.event.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GUIConsole extends JFrame implements ChatIF {

    ChatClient client;

    LocalDateTime now;
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("♨HH:mm:ss");

    private final JButton sendB = new JButton("Send");

    private final JButton refreshB = new JButton("Refresh");

    private final JButton downloadB = new JButton("Download");

    private final JButton browseB = new JButton("Browse");

    private final JButton uploadB = new JButton("Upload");
    private final JButton connectB = new JButton("Connect");
    private final JButton disconnectB = new JButton("Disconnect");

    // Vu: the file picked with Browse (null = nothing picked yet)
    private File selectedFile;

    private final JTextField portTxF = new JTextField("5555");
    private final JTextField hostTxF = new JTextField("127.0.0.1");
    private final JTextField userTxF = new JTextField("");
    private final JTextField messageTxF = new JTextField("");
    private final JTextArea messageList = new JTextArea();

    private final JLabel fileLB = new JLabel("No file selected");

    private final DefaultListModel<String> fileListModel = new DefaultListModel<>();

    // Dhipa: the JList shows whatever is in fileListModel
    private final JList<String> fileList = new JList<>(fileListModel);

    // SET AND CHANGE FONT SIZE
    Font myFont = new Font("SansSerif", Font.PLAIN, 22);

    public GUIConsole(String host, int port) {
        super("Simple Chat GUI");

        setSize(1000, 500);
        setLayout(new BorderLayout(5, 5));

        // NORTH
        JPanel north = new JPanel();
        north.setLayout(new GridLayout(3, 1, 5, 5));

        JPanel north_1row = new JPanel();
        north_1row.setLayout(new GridLayout(1, 2, 5, 5));
        north_1row.add(new JLabel("Host:"));
        north_1row.add(hostTxF);
        north_1row.add(new JLabel("Port:"));
        north_1row.add(portTxF);

        JPanel north_2row = new JPanel();
        north_2row.setLayout(new GridLayout(1, 1, 5, 5));
        north_2row.add(new JLabel("User:"));
        north_2row.add(userTxF);

        JPanel north_3row = new JPanel();
        north_3row.setLayout(new GridLayout(1, 2, 5, 5));
        north_3row.add(disconnectB);
        north_3row.add(connectB);

        north.add(north_1row);
        north.add(north_2row);
        north.add(north_3row);

        // EAST
        JPanel east = new JPanel();
        east.setLayout(new BorderLayout(5, 5));

        JScrollPane east_center = new JScrollPane(fileList);

        JPanel east_south = new JPanel();
        east_south.setLayout(new GridLayout(3, 2, 5, 5));
        east_south.add(downloadB);
        east_south.add(uploadB);
        east_south.add(refreshB);
        east_south.add(browseB);
        east_south.add(fileLB);

        east.add("Center", east_center);
        east.add("South", east_south);

        // CENTER
        JPanel center = new JPanel();
        center.setLayout(new BorderLayout(5, 5));

        JScrollPane center_center = new JScrollPane(messageList);

        JPanel center_south = new JPanel();
        center_south.setLayout(new GridLayout());
        center_south.add(messageTxF);
        center_south.add(sendB);

        center.add("Center", center_center);
        center.add("South", center_south);

        // WHOLE WINDOWS
        add("Center", center);
        add("North", north);
        add("East", east);

        applyFont(getContentPane(), myFont);

        setupChatControls();
        setupUploadControls();
        setupListControls();
        setupDownloadControls();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setConnectedUI(false);
        setVisible(true);
    }

    // Vu: set the font on c and on everything inside it (recursion)
    public void applyFont(Component c, Font f) {
        if (c instanceof Container) {
            for (Component v : ((Container) c).getComponents()) {
                applyFont(v, f);
            }
        }
        c.setFont(f);
    }

    public void send(String message) {
        client.handleMessageFromClientUI(message);
    }

    public void display(String message) {
        now = LocalDateTime.now();
        String formattedDate = now.format(formatter);

        // display() is called from the client's network thread,
        // but Swing must only be changed on its own UI thread.
        // invokeLater hands this job to the UI thread.
        SwingUtilities.invokeLater(() -> {
            messageList.append(formattedDate + "▶ " + message + "\n");
            messageList.setCaretPosition(messageList.getDocument().getLength());
        });
    }

    @Override
    // Dhipa: put the server's file names into the JList
    public void showFileList(ArrayList<String> files) {
        SwingUtilities.invokeLater(() -> {
            fileListModel.clear();
            for (String file : files) {
                fileListModel.addElement(file);
            }
        });
    }

    public void connectToServer(String host, int port, String userName) {
        try {
            System.out.println("User Name as of C2Server:" + userName);
            client = new ChatClient(host, port, this, userName);
        } catch (IOException exception) {
            System.out.println("Error: Can't setup connection!!!!");
            display("Can't connect to server");
        }
    }

    // Vu: Check connected
    // true if connected, else show a message and return false
    public boolean checkConnected() {
        if (client == null || !client.isConnected()) {
            display("Connect to the server first!!");
            return false;
        }
        return true;
    }

    private void setupChatControls() {

        // Connect button
        connectB.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (client != null && client.isConnected()) {
                    display("You are already connected");
                }
                else {
                    String host = hostTxF.getText();
                    int port = Integer.parseInt(portTxF.getText());
                    String userName = userTxF.getText();
                    System.out.println("User Name as of OpenB:" + userName);

                    connectToServer(host, port, userName);

                    // only if the connection really worked
                    // Request the file list instantly after connected
                    if (client != null && client.isConnected()) {
                        client.requestFileList();
                        setConnectedUI(true);
                    }
                }
            }
        });

        // Disconnect button
        disconnectB.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (checkConnected()) {
                    send("#logoff");
                    setConnectedUI(false);
                }
            }
        });

        // Send button
        sendB.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (client == null) {
                    display("NOT YET CONNECT! CONNECT FIRST");
                } else {
                    send(messageTxF.getText());
                    messageTxF.setText("");
                }
            }
        });
    }

    private void setupUploadControls() {
        // Vu: Browse = pick a file on this computer, keep it for Upload
        browseB.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                final JFileChooser fc = new JFileChooser();
                applyFont(fc, myFont);
                int returnVal = fc.showOpenDialog(GUIConsole.this);

                if (returnVal == JFileChooser.APPROVE_OPTION) {
                    selectedFile = fc.getSelectedFile();
                    fileLB.setText("Selected file: " + selectedFile.getName());
                }
            }
        });

        // Vu: Upload = send the picked file, then refresh the list
        uploadB.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (checkConnected()) {
                    client.uploadFile(selectedFile);
                    client.requestFileList();
                }
            }
        });
    }

    private void setupListControls() {
        // Dhipa: Refresh = ask the server for the file list
        refreshB.addActionListener(e -> {
            if (checkConnected()) {
                client.requestFileList();
            }
        });
    }

    private void setupDownloadControls() {
        // Dhipa: Download = ask the server for the selected file
        downloadB.addActionListener(e -> {
            if (checkConnected()) {
                client.requestFile(fileList.getSelectedValue());
            }
        });
    }

    // Vu: turn buttons on/off depending on the connection
    // Browse and Send always stay on
    private void setConnectedUI(boolean on) {
        connectB.setEnabled(!on);
        disconnectB.setEnabled(on);
        refreshB.setEnabled(on);
        uploadB.setEnabled(on);
        downloadB.setEnabled(on);
    }

    //Test driver
    public static void main(String[] args) {
        GUIConsole gui = new GUIConsole("127.0.0.1", 5555);
    }
}
