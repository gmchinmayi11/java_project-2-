package com.seventhwitness.characters;

public enum CharacterId {
    EVELYN_DSOUZA("Evelyn D'Souza", "Retired Archive Clerk (61)"),
    RAGHAV_MENON("Raghav Menon", "Former Security Guard (48)"),
    MAYA_SEN("Maya Sen", "Teacher & Elena's Best Friend (27)"),
    DEV_MALHOTRA("Inspector Dev Malhotra", "Original Investigating Officer (45)"),
    THOMAS_REED("Thomas Reed", "Former Building Manager (54)"),
    DANIEL_PRICE("Daniel Price", "Maintenance Technician (39)"),
    NOOR_PATEL("Noor Patel", "Former Neighbour (42)");

    private final String displayName;
    private final String subtitle;

    CharacterId(String displayName, String subtitle) {
        this.displayName = displayName;
        this.subtitle = subtitle;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSubtitle() {
        return subtitle;
    }
}
