package ServerFramework;

import java.util.ArrayList;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;

public class EchoServer extends AbstractServer {
    //Class variables *************************************************

    /**
     * The default port to listen on.
     */
    final public static int DEFAULT_PORT = 5555;

    //Constructors ****************************************************

    /**
     * Constructs an instance of the echo server.
     *
     * @param port The port number to connect on.
     */
    public EchoServer(int port) {

        super(port);

        try {
            this.listen(); //Start listening for connections
        } catch (Exception ex) {
            System.out.println("ERROR - Could not listen for clients!");
        }

    }

    //Instance methods ************************************************

    /**
     * This method handles any messages received from the client.
     *
     * @param msg    The message received from the client.
     * @param client The connection from which the message originated.
     */
    public void handleMessageFromClient(Object msg, ConnectionToClient client) {
        System.out.println("Message received: " + msg + " from " + client);

        if (msg instanceof Envelope env) {

            handleEnvelopeCommand(env, client);
        } else {
            this.sendToAllClientsInRoom(msg, client);
        }
    }

    // Read the command on the Envelope and call the right handler
    public void handleEnvelopeCommand(Envelope env, ConnectionToClient client) {
        if (env.getCommand().equals("login")) {
            String userName = env.getArg1();
            userName = userName.trim();
            client.setInfo("userName", userName);
            client.setInfo("room", "lobby");
            if (userName.isBlank()) {
                this.sendToAllClients("(No Username) has just joined.");
            }
            else {
                this.sendToAllClients(userName + " has just joined.");
            }
        }
        else if (env.getCommand().equals("join")) {
            client.setInfo("room", env.getArg1());
            this.sendDirectlyToClient("You are now in " + env.getArg1(), client);

        } else if (env.getCommand().equals("pm")) {
            String user = env.getArg1();
            String msg = env.getArg2().toString();

            msg = "From: " + client.getInfo("userName") + ":+" + msg;
            this.sendToAClient(msg, user);
        } else if (env.getCommand().equals("yell")) {
            this.sendToAllClients(client.getInfo("userName") + " yelled:" + env.getArg1());
        } else if (env.getCommand().equals("who")) {
            ArrayList<String> users = getUsers();
            env.setArg2(users);
            this.sendDirectlyToClient(env, client);
        } else if (env.getCommand().equals(Envelope.FTP_UPLOAD)) {
            handleUpload(env, client);
        } else if (env.getCommand().equals(Envelope.FTP_LIST)) {
            handleFileList(env, client);
        } else if (env.getCommand().equals(Envelope.FTP_GET)) {
            handleDownload(env, client);
        }
    }

    // FILE TRANSFER

    // The folder where uploaded files are kept (made in the working directory)
    private static final Path UPLOADS = Paths.get("uploads");

    // Vu: #ftpUpload -> save the bytes as uploads/<name>
    private void handleUpload(Envelope env, ConnectionToClient client) {
        // Clean the name first because the name may contain the full path and lead to modifying the real file
        String name = new File(env.getArg1()).getName();

        // Arg2 of Envelope is Object (because it can carry anything),
        // but now we know that we want byte so we need to convert to byte
        byte[] bytes = (byte[]) env.getArg2();

        // Write the file
        try {
            // Create uploads/ directory if not exist yet
            Files.createDirectories(UPLOADS);

            // Resolve the name and the path for the new file -> uploads/newfile
            Path newFile = UPLOADS.resolve(name);

            // Write the bytes into the files
            Files.write(newFile, bytes);

            // Send to client
            sendDirectlyToClient("Uploaded " + name, client);
        } catch (IOException e) {
            System.out.println("Upload failed!" + e.getMessage());
            // Send to client
            sendDirectlyToClient("Upload failed!" + e.getMessage(), client);
        }
    }

    // Dhipa: #ftplist -> send back the names of the files in uploads/
    private void handleFileList(Envelope env, ConnectionToClient client) {
        ArrayList<String> files = new ArrayList<>();
        // Names of all files in uploads/ (null if the folder doesn't exist yet)
        String[] names = UPLOADS.toFile().list();

        if (names != null) {
            Collections.addAll(files, names);
            Collections.sort(files);
        }

        sendDirectlyToClient(
                new Envelope(Envelope.FTP_LIST, "", files), client
        );
    }

    // Dhipa: #ftpget -> send back the bytes of uploads/<name>
    private void handleDownload(Envelope env, ConnectionToClient client) {
        // Clean the name (same as upload) so ../ can't leave uploads/
        String fileName = new File(env.getArg1()).getName();
        Path file = UPLOADS.resolve(fileName);

        // Tell the client if the file is not there
        if (!Files.exists(file)) {
            sendDirectlyToClient("File not found: " + fileName, client);
            return;
        }

        try {
            byte[] data = Files.readAllBytes(file);
            sendDirectlyToClient(
                    new Envelope(Envelope.FTP_GET, fileName, data), client
            );
        } catch (IOException e) {
            sendDirectlyToClient("Download failed: " + e.getMessage(), client);
        }
    }

    public void sendDirectlyToClient(Object message, ConnectionToClient client) {
        try {
            client.sendToClient(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public ArrayList<String> getUsers() {

        ArrayList<String> users = new ArrayList<>();
        Thread[] clientThreadList = getClientConnections();

        for (int i = 0; i < clientThreadList.length; i++) {

            ConnectionToClient c2c = (ConnectionToClient) clientThreadList[i];
            String user = c2c.getInfo("userName").toString();
            users.add(user);

        }
        return users;
    }

    public void sendToAClient(Object msg, String user) {
        Thread[] clientThreadList = getClientConnections();

        for (int i = 0; i < clientThreadList.length; i++) {
            try {
                ConnectionToClient target = (ConnectionToClient) clientThreadList[i];
                String thisUser = target.getInfo("userName").toString();
                if (thisUser.equals(user)) {
                    target.sendToClient(msg);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    public void sendToAllClientsInRoom(Object msg, ConnectionToClient client) {
        Thread[] clientThreadList = getClientConnections();
        String room = client.getInfo("room").toString();

        for (int i = 0; i < clientThreadList.length; i++) {
            try {
                ConnectionToClient target = (ConnectionToClient) clientThreadList[i];
                String targetRoom = target.getInfo("room").toString();
                if (targetRoom.equals(room)) {
                    target.sendToClient(msg);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * This method overrides the one in the superclass. Called when the server
     * starts listening for connections.
     */
    @Override
    protected void serverStarted() {
        System.out.println("Server listening for connections on port " + getPort());
    }

    /**
     * This method overrides the one in the superclass. Called when the server
     * stops listening for connections.
     */
    protected void serverStopped() {
        System.out.println("Server has stopped listening for connections.");
    }

    //Class methods ***************************************************

    /**
     * This method is responsible for the creation of the server instance (there
     * is no UI in this phase).
     *
     * @param args[0] The port number to listen on. Defaults to 5555 if no
     *                argument is entered.
     */
    public static void main(String[] args) {
        int port = 0; //Port to listen on

        port = DEFAULT_PORT; //Set port to 5555

        EchoServer sv = new EchoServer(port);

        // I removed the try catch block here because the constructor already called it
    }

    protected void clientConnected(ConnectionToClient client) {

        System.out.println("<Client Connected:" + client + ">");

    }

    protected void clientDisconnected(ConnectionToClient client) {

        System.out.println("<Client disconected:" + client + ">");

    }

    synchronized protected void clientException(
            ConnectionToClient client, Throwable exception) {

        System.out.println("<Client disconected:" + client + " was removed from session>");
    }

}
//End of EchoServer class
