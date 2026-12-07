package ServerFramework;

import java.io.Serializable;

public class Envelope implements Serializable {

    // Commands for file transfer (shared by client and server)
    public static final String FTP_UPLOAD = "#ftpUpload";
    public static final String FTP_LIST = "#ftplist";
    public static final String FTP_GET = "#ftpget";

    // command = what to do, arg1 = a name, arg2 = the data (bytes or a list)
    private String command;
    private String arg1;
    private Object arg2;

    public Envelope(String command, String arg1, Object arg2) {
        this.command = command;
        this.arg1 = arg1;
        this.arg2 = arg2;
    }

    public Envelope(String command, String arg1) {
        this.command = command;
        this.arg1 = arg1;
        this.arg2 = null;
    }

    public Envelope() {
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public String getArg1() {
        return arg1;
    }

    public void setArg1(String arg1) {
        this.arg1 = arg1;
    }

    public Object getArg2() {
        return arg2;
    }

    public void setArg2(Object arg2) {
        this.arg2 = arg2;
    }

    @Override
    // Vu: readable server log, e.g. "#ftpUpload photo.png" (no bytes)
    public String toString() {
        return command + " " + arg1;
    }
}
