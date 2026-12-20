package dev.jason.gboardpatches.extension.shiftdelete;

public final class ShiftDeleteSession {
    public static final int SHIFT_DOWN = -0x2730, SHIFT_UP = -0x2731, DELETE = 67, FORWARD_DELETE = 112;
    private boolean shiftHeld;
    public boolean isShiftHeld() { return shiftHeld; }
    public void cancel() { shiftHeld = false; }
    public int key(String action, int code) {
        if (code == SHIFT_DOWN && "DOWN".equals(action)) shiftHeld = true;
        if (code == SHIFT_UP && "UP".equals(action)) shiftHeld = false;
        return shiftHeld && code == DELETE && "PRESS".equals(action) ? FORWARD_DELETE : code;
    }
}
