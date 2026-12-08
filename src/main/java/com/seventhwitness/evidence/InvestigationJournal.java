package com.seventhwitness.evidence;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Tracks witness profiles, visited locations, reconstructed timeline, unresolved questions,
 * custom case notes, and Evidence Board connections.
 */
public class InvestigationJournal {
    private final List<WitnessProfile> profiles = new ArrayList<>();
    private final List<TimelineEntry> timeline = new ArrayList<>();
    private final List<EvidenceConnection> boardConnections = new ArrayList<>();
    private final List<String> notes = new ArrayList<>();

    public InvestigationJournal() {
        initProfiles();
        initTimeline();
        initBoardConnections();
    }

    private void initProfiles() {
        profiles.add(new WitnessProfile(
                "W_THOMAS", "Thomas Reed", 54, "Witness #1 — Former Building Manager", true,
                "Claimed the service passage stayed locked all evening.",
                "Disabled the corridor/service-staircase camera (CAM-03) so Elena could exit unseen."));
        profiles.add(new WitnessProfile(
                "W_MAYA", "Maya Sen", 27, "Witness #2 — Teacher & Elena's Best Friend", true,
                "Spoke with Elena at 7:15 PM and later backed the voluntary departure finding.",
                "Kept Elena's final letter safe for seven years."));
        profiles.add(new WitnessProfile(
                "W_RAGHAV", "Raghav Menon", 48, "Witness #3 — Former Security Guard", true,
                "Claimed the rear gate remained closed after 8:00 PM.",
                "Entered a false 8:05 PM visitor-register entry to conceal Elena's departure."));
        profiles.add(new WitnessProfile(
                "W_DANIEL", "Daniel Price", 39, "Witness #4 — Maintenance Technician", true,
                "Stated no maintenance work was scheduled that night.",
                "Quietly unlocked the service passage for Elena."));
        profiles.add(new WitnessProfile(
                "W_NOOR", "Noor Patel", 42, "Witness #5 — Former Neighbour", true,
                "Reported seeing a figure walking away in the rain.",
                "Recognized Elena's blue umbrella with the white triangular mark on its handle."));
        profiles.add(new WitnessProfile(
                "W_EVELYN", "Evelyn D'Souza", 61, "Witness #6 — Retired Archive Clerk", true,
                "Maintained the municipal records index under strict archive rules.",
                "Preserved the sealed seventh statement reference in the fourth drawer."));
        profiles.add(new WitnessProfile(
                "INV_DEV", "Inspector Dev Malhotra", 45, "Investigator — Original Case Officer", false,
                "Closed Case A-111 as a voluntary departure.",
                "Sealed the seventh witness statement under protection until Elena was safe."));
        profiles.add(new WitnessProfile(
                "SUBJ_ELENA", "Elena Vale", 24, "Missing Subject — Research Analyst", false,
                "Vanished from Ashwood Residency seven years ago.",
                "Left voluntarily because staying had become dangerous; now safe and kept her promise."));
        profiles.add(new WitnessProfile(
                "W_ALEX", "Alex Rowan", 26, "Player / Independent Researcher (Witness #7)", false,
                "Received an anonymous envelope reopening the case.",
                "Helped Elena leave through the service passage; gave the protected seventh statement."));
    }

    private void initTimeline() {
        timeline.add(new TimelineEntry("6:40 PM", "Elena's last office visit before returning to Ashwood.", 1));
        timeline.add(new TimelineEntry("7:15 PM", "Maya Sen calls Elena to confirm final arrangements.", 1));
        timeline.add(new TimelineEntry("7:55 PM", "Thomas Reed disables CAM-03 overlooking the service staircase.", 2));
        timeline.add(new TimelineEntry("8:00 PM", "Daniel Price unbolts the service passage door.", 3));
        timeline.add(new TimelineEntry("8:05 PM", "Raghav records a false visitor entry; Alex escorts Elena out.", 2));
        timeline.add(new TimelineEntry("8:12 PM", "Noor Patel spots Elena's blue umbrella near the rear gate.", 2));
        timeline.add(new TimelineEntry("9:30 PM", "Formal disappearance report logged; Dev seals the 7th file.", 4));
    }

    private void initBoardConnections() {
        boardConnections.add(new EvidenceConnection(
                "CONN_SEVEN_WITNESSES",
                "Seven Witness References",
                "Archive File A-111 lists seven witness entries, yet only six statements are public.",
                "EV_CASE_FILE_A111"));
        boardConnections.add(new EvidenceConnection(
                "CONN_CAMERA_OUTAGE",
                "Camera Outage (CAM-03)",
                "CAM-03 was disabled from 7:55 PM to 8:25 PM by building management (Thomas Reed).",
                "EV_CCTV_LOG"));
        boardConnections.add(new EvidenceConnection(
                "CONN_SERVICE_PASSAGE",
                "Service Passage & False Log",
                "Daniel unlocked the service passage while Raghav falsified the 8:05 PM visitor log.",
                "EV_MAINTENANCE_RECORD"));
        boardConnections.add(new EvidenceConnection(
                "CONN_DEPARTURE_PLAN",
                "Elena's Planned Departure",
                "Maya held Elena's letter confirming she left voluntarily with someone who promised to help.",
                "EV_ELENA_PERSONAL_LETTER"));
        boardConnections.add(new EvidenceConnection(
                "CONN_SEALED_STATEMENT",
                "Sealed Statement in Vault",
                "Inspector Dev Malhotra preserved the seventh statement inside safe 713 for Alex Rowan.",
                "EV_SAFE_CASE_FILE"));
        boardConnections.add(new EvidenceConnection(
                "CONN_ALEX_TESTIMONY",
                "Alex Rowan's Testimony",
                "The seventh witness was Alex Rowan, who escorted Elena through the passage and kept the promise.",
                "EV_ALEX_SEALED_STATEMENT"));
    }

    public List<WitnessProfile> getProfiles() {
        return Collections.unmodifiableList(profiles);
    }

    public List<TimelineEntry> getVisibleTimeline(int unlockedLevel) {
        List<TimelineEntry> visible = new ArrayList<>();
        for (TimelineEntry entry : timeline) {
            if (entry.getMinLevel() <= unlockedLevel) {
                visible.add(entry);
            }
        }
        return visible;
    }

    public List<EvidenceConnection> getBoardConnections() {
        return Collections.unmodifiableList(boardConnections);
    }

    public boolean isConnectionDiscovered(EvidenceConnection conn, EvidenceManager evidenceManager) {
        return evidenceManager != null && evidenceManager.hasCollected(conn.getRequiredPuzzleOrEvidenceId());
    }

    public List<String> getUnresolvedQuestions(int currentLevel, Set<String> solvedPuzzles) {
        List<String> questions = new ArrayList<>();
        if (!solvedPuzzles.contains("L1_HIDDEN_MESSAGE")) {
            questions.add("Why are only six witness statements available in File A-111?");
        }
        if (currentLevel >= 2 && !solvedPuzzles.contains("L2_CCTV_RECONSTRUCTION")) {
            questions.add("What happened to the Ashwood service-staircase camera at 8:05 PM?");
        }
        if (currentLevel >= 3 && !solvedPuzzles.contains("L3_PERSONAL_LETTER")) {
            questions.add("Why do Thomas, Raghav, and Daniel contradict the maintenance record?");
        }
        if (currentLevel >= 4 && !solvedPuzzles.contains("L4_AUDIO_RECONSTRUCTION")) {
            questions.add("Who did Inspector Dev Malhotra protect under the sealed seventh file?");
        }
        if (currentLevel >= 5 && !solvedPuzzles.contains("L5_FINAL_PROMISE")) {
            questions.add("Who waited by the old staircase and made the promise to Elena?");
        }
        if (questions.isEmpty()) {
            questions.add("All questions answered. Truth reconstructed.");
        }
        return questions;
    }

    public List<String> getVisitedLocations(int unlockedLevel) {
        List<String> locs = new ArrayList<>();
        locs.add("1. Municipal Records Archive");
        if (unlockedLevel >= 2) locs.add("2. Ashwood Residency Security Office & Grounds");
        if (unlockedLevel >= 3) locs.add("3. Elena Vale's Former Apartment");
        if (unlockedLevel >= 4) locs.add("4. Courthouse Records Basement");
        if (unlockedLevel >= 5) locs.add("5. Original Interrogation Room");
        return locs;
    }

    public void addNote(String note) {
        if (note != null && !note.isBlank() && !notes.contains(note)) {
            notes.add(note);
        }
    }

    public List<String> getNotes() {
        return Collections.unmodifiableList(notes);
    }

    public void loadNotes(List<String> savedNotes) {
        notes.clear();
        if (savedNotes != null) {
            notes.addAll(savedNotes);
        }
    }
}
