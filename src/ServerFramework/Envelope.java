package ServerFramework;

import java.io.Serializable;

public class Envelope implements Serializable {

    public static final String FTP_UPLOAD = "#ftpUpload";
    public static final String FTP_LIST = "#ftplist";
    public static final String FTP_GET = "#ftpget";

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
    public String toString() {
        return command + " " + arg1;
    }
}
