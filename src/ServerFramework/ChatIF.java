package ServerFramework;

import java.util.ArrayList;

/**
 * This interface implements the abstract method used to display objects onto
 * the client or server UIs.
 */
public interface ChatIF {

    //Method that when overridden is used to display objects onto a UI.
    void display(String message);

    // Show the list of files on the server
    // Default: one line per file. GUIConsole overrides it to fill its JList
    default void showFileList(ArrayList<String> files) {
        for (String file : files) {
            display(file);
        }
    }
}
