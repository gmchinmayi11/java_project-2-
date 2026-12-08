package com.seventhwitness.evidence;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EvidenceManagerTest {

    @Test
    void preventsDuplicateCollectionAndTracksCategories() {
        EvidenceManager em = new EvidenceManager();
        assertTrue(em.collect("EV_ANONYMOUS_ENVELOPE"));
        assertFalse(em.collect("EV_ANONYMOUS_ENVELOPE"));
        assertEquals(1, em.getCollectedCount());

        assertTrue(em.collect("EV_ASHWOOD_OLD_PHOTO"));
        assertEquals(1, em.getCollectedByCategory(EvidenceCategory.PHOTOGRAPH).size());
        assertFalse(em.collect("NON_EXISTENT_ID"));
    }
}
