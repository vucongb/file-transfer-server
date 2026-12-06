# File Transfer Server

A COMP 258 final project by Vu Cong Bui and Dhipannita Chakma. This project extends the class chat application so clients can transfer files through a server.

## How to run

1. Open the project in NetBeans with JDK 17 or newer.
2. Run `EchoServer.java` to start the server on port 5555.
3. Run `GUIConsole.java` for each client.
4. Enter a user name and connect to the server.

## Features

- Send chat messages between connected clients.
- Browse for a local file and upload it to the server's `uploads/` folder.
- Click Refresh to see the files available on the server.
- Select a file and click Download to save it in the client's `downloads/` folder.

## How file transfer works

The client and server exchange `Envelope` objects. An Envelope contains a command, a filename when needed, and data. File contents are sent as a `byte[]`.

- `#ftpUpload` sends a file to the server.
- `#ftplist` requests the names of files on the server.
- `#ftpget` requests a selected file from the server.

## Contributions

- Vu: project setup, file upload, and interface polish.
- Dhipannita: file list, file download, and README.