package com.glyphcountdown.app;
public class TimerState {
    public static final int SET = 0, RUN = 1, PAUSE = 2, DONE = 3;
    public int mode; public long totalMs; public boolean blink;
    public long remainingNow() { return 0; }
}
