package com.seventhwitness.dialogue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Canonical dialogue scripts for all witnesses, Inspector Dev Malhotra, and Elena's recordings.
 */
public final class DialogueRegistry {
    private static final Map<String, DialogueSequence> SEQUENCES = new HashMap<>();

    static {
        // LEVEL 1: EVELYN D'SOUZA
        register(new DialogueSequence("DLG_EVELYN_INTRO", List.of(
                new DialogueLine("Evelyn D'Souza", "I wondered when somebody would come looking for this."),
                new DialogueLine("Alex Rowan", "You know what happened to Elena?"),
                new DialogueLine("Evelyn D'Souza", "I know what the file says. That is not necessarily what happened.",
                        List.of(
                                new DialogueChoice("Where is Case File A-111?", 3),
                                new DialogueChoice("Why are only six statements open?", 4)
                        ), null, null),
                new DialogueLine("Evelyn D'Souza", "Cabinet Aisle A holds the original folders—odd-numbered between A-107 and A-112, excluding A-109. Check the timeline ledger and index card after.",
                        List.of(), null, "Evelyn hinted File A-111 is in Aisle A and mentioned an encoded index card."),
                new DialogueLine("Evelyn D'Souza", "Because someone with authority asked me to keep the seventh reference quiet until the time was right. Solve the index card if you want the fourth drawer.",
                        List.of(), null, "Evelyn preserved the seventh reference in the restricted fourth drawer.")
        )));

        register(new DialogueSequence("DLG_EVELYN_COMPLETE", List.of(
                new DialogueLine("Evelyn D'Souza", "You found the restricted slip. Look at what it says: 'You are looking in the wrong place. Check the building where it all began.'"),
                new DialogueLine("Alex Rowan", "Ashwood Residency."),
                new DialogueLine("Evelyn D'Souza", "Go speak to Raghav Menon at the security desk. Don't judge any of us until you know why we stayed quiet.")
        )));

        // LEVEL 2: RAGHAV MENON & NOOR PATEL & THOMAS REED
        register(new DialogueSequence("DLG_RAGHAV_INTRO", List.of(
                new DialogueLine("Raghav Menon", "I already answered every question they asked me."),
                new DialogueLine("Alex Rowan", "Then why doesn't your logbook match your statement?",
                        List.of(
                                new DialogueChoice("Check the 8:05 PM gap in your register.", 2),
                                new DialogueChoice("What happened to the staircase camera?", 3)
                        ), null, null),
                new DialogueLine("Raghav Menon", "Inspect the visitor register on the desk yourself. Look closely at the entry thirty minutes after Visitor B."),
                new DialogueLine("Raghav Menon", "Look at the four CCTV monitors behind me. One feed went dark right before eight o'clock. That wasn't an accident.")
        )));

        register(new DialogueSequence("DLG_RAGHAV_CONFESSION", List.of(
                new DialogueLine("Raghav Menon", "You checked the camera log, the register, and Noor's photographs."),
                new DialogueLine("Raghav Menon", "I didn't see her disappear. I saw her leave.",
                        List.of(), "EV_SERVICE_PASSAGE_KEYLOG", "Raghav confirmed he saw Elena leave safely, not vanish."),
                new DialogueLine("Alex Rowan", "And the blue umbrella?"),
                new DialogueLine("Raghav Menon", "Noor saw it heading out the rear gate. If you want to understand why Elena walked out of her own free will, go up to her old apartment. Maya Sen is waiting there.")
        )));

        register(new DialogueSequence("DLG_NOOR_WITNESS", List.of(
                new DialogueLine("Noor Patel", "That night was pouring rain. Around ten past eight, I looked down toward the rear gate."),
                new DialogueLine("Noor Patel", "Someone was walking swiftly with Elena's blue umbrella—the one with the little white triangular mark on the handle. They weren't struggling. They were shielding her.")
        )));

        register(new DialogueSequence("DLG_THOMAS_WITNESS", List.of(
                new DialogueLine("Thomas Reed", "I managed Ashwood for sixteen years. When Elena came to me, she didn't ask for sympathy—only ten minutes without a camera looking at the service stairs."),
                new DialogueLine("Thomas Reed", "I told the police the passage stayed locked because that's what kept the wrong people from looking down that alley.")
        )));

        // LEVEL 3: MAYA SEN & DANIEL PRICE
        register(new DialogueSequence("DLG_MAYA_INTRO", List.of(
                new DialogueLine("Maya Sen", "You still think somebody took her?"),
                new DialogueLine("Alex Rowan", "The evidence says she left. But everyone is hiding something."),
                new DialogueLine("Maya Sen", "Maybe because you don't understand what they were protecting.",
                        List.of(
                                new DialogueChoice("Why did Thomas, Raghav, and Daniel contradict the maintenance record?", 3),
                                new DialogueChoice("What did Elena leave behind in this apartment?", 4)
                        ), null, null),
                new DialogueLine("Maya Sen", "Because every one of us protected one piece of her exit. Compare their statements to Daniel's maintenance log on the counter."),
                new DialogueLine("Maya Sen", "Check her wall calendar and her desk. Elena never trusted easily—except for one person.")
        )));

        register(new DialogueSequence("DLG_MAYA_REVELATION", List.of(
                new DialogueLine("Maya Sen", "You reconstructed the letter... Elena knew she was in danger if she stayed here."),
                new DialogueLine("Maya Sen", "She planned to leave Ashwood and trusted someone more than anyone else—someone waiting by the old staircase."),
                new DialogueLine("Maya Sen", "You really don't remember that night, do you?",
                        List.of(), null, "Maya revealed Elena trusted someone completely to help her leave—and looked right at Alex."),
                new DialogueLine("Alex Rowan", "I... remember rain by the stairwell. Nothing clear."),
                new DialogueLine("Maya Sen", "Then go to the Courthouse Records Basement. Inspector Dev Malhotra kept the sealed seventh file there.")
        )));

        register(new DialogueSequence("DLG_DANIEL_WITNESS", List.of(
                new DialogueLine("Daniel Price", "I told the inquiry there was no maintenance scheduled after 7 PM. Technically, it wasn't on the city sheet—it was a favor for Elena."),
                new DialogueLine("Daniel Price", "I unbolted the rear service passage at 8:00 PM sharp and left the latch clear.")
        )));

        // LEVEL 4: INSPECTOR DEV MALHOTRA
        register(new DialogueSequence("DLG_DEV_INTRO", List.of(
                new DialogueLine("Inspector Dev Malhotra", "You should have left this case closed."),
                new DialogueLine("Alex Rowan", "An anonymous envelope brought me back. Why is there a seventh witness statement sealed in this basement?",
                        List.of(
                                new DialogueChoice("Did you cover up a crime?", 2),
                                new DialogueChoice("Why protect the seventh witness?", 3)
                        ), null, null),
                new DialogueLine("Inspector Dev Malhotra", "There was no crime at Ashwood. Elena Vale was in real danger if her departure path became public."),
                new DialogueLine("Inspector Dev Malhotra", "I sealed the seventh statement under protection until the threat against her passed. If you insist on opening that safe, remember the case numbers: seven witnesses, one disabled camera, three missing pages.")
        )));

        register(new DialogueSequence("DLG_DEV_AFTER_TAPE", List.of(
                new DialogueLine("Recording — Elena Vale", "\"Alex, if you are listening to this, it means you finally came back.\""),
                new DialogueLine("Inspector Dev Malhotra", "The envelope inside the safe was addressed to you, Alex Rowan. The original interrogation room upstairs is unlocked now. Finish reconstructing the night—and remember your promise.")
        )));

        // LEVEL 5: INTERROGATION ROOM
        register(new DialogueSequence("DLG_LEVEL5_BRIEFING", List.of(
                new DialogueLine("Alex Rowan", "Six empty chairs... and one set apart. I've sat in this room before."),
                new DialogueLine("Alex Rowan", "I need to reconstruct the full sequence of that night on the evidence display, identify the seventh witness, and unseal the testimony on the central monitor.")
        )));
    }

    private DialogueRegistry() {}

    private static void register(DialogueSequence seq) {
        SEQUENCES.put(seq.getId(), seq);
    }

    public static DialogueSequence get(String id) {
        return SEQUENCES.get(id);
    }
}
