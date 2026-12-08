package com.seventhwitness.evidence;

/**
 * Canonical profile for each witness, investigator, and key person in the case.
 */
public class WitnessProfile {
    private final String id;
    private final String name;
    private final int age;
    private final String role;
    private final boolean isOfficialWitness;
    private final String publicStatement;
    private final String concealedTruth;

    public WitnessProfile(
            String id,
            String name,
            int age,
            String role,
            boolean isOfficialWitness,
            String publicStatement,
            String concealedTruth) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.role = role;
        this.isOfficialWitness = isOfficialWitness;
        this.publicStatement = publicStatement;
        this.concealedTruth = concealedTruth;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getRole() {
        return role;
    }

    public boolean isOfficialWitness() {
        return isOfficialWitness;
    }

    public String getPublicStatement() {
        return publicStatement;
    }

    public String getConcealedTruth() {
        return concealedTruth;
    }
}
