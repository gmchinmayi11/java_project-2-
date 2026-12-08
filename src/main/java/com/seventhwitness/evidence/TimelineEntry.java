package com.seventhwitness.evidence;

public class TimelineEntry {
    private final String time;
    private final String event;
    private final int minLevel;

    public TimelineEntry(String time, String event, int minLevel) {
        this.time = time;
        this.event = event;
        this.minLevel = minLevel;
    }

    public String getTime() {
        return time;
    }

    public String getEvent() {
        return event;
    }

    public int getMinLevel() {
        return minLevel;
    }
}
