package dev.chroniclelab.incident;

public enum Severity {
    LOW(1, "Low", "sev-low"),
    MEDIUM(2, "Medium", "sev-medium"),
    HIGH(3, "High", "sev-high"),
    CRITICAL(4, "Critical", "sev-critical");

    private final int rank;
    private final String label;
    private final String token;

    Severity(int rank, String label, String token) {
        this.rank = rank;
        this.label = label;
        this.token = token;
    }

    public int rank() {
        return rank;
    }

    public String label() {
        return label;
    }

    public String token() {
        return token;
    }
}
