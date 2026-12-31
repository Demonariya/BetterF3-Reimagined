package dev.betterf3.modules;

/**
 * Represents a single logical line within a debug module.
 */
public final class DebugLine {
    private final String key;
    private final String label;
    private String value;
    private boolean reducedDebugSafe;
    private boolean headerOnly;

    public DebugLine(String key, String label, boolean reducedDebugSafe) {
        this(key, label, "", reducedDebugSafe, false);
    }

    public DebugLine(String key, String label, String value, boolean reducedDebugSafe, boolean headerOnly) {
        this.key = key;
        this.label = label;
        this.value = value == null ? "" : value;
        this.reducedDebugSafe = reducedDebugSafe;
        this.headerOnly = headerOnly;
    }

    public String getKey() {
        return this.key;
    }

    public String getLabel() {
        return this.label;
    }

    public String getValue() {
        return this.value;
    }

    public void setValue(String value) {
        this.value = value == null ? "" : value;
    }

    public boolean isReducedDebugSafe() {
        return this.reducedDebugSafe;
    }

    public boolean isHeaderOnly() {
        return this.headerOnly;
    }
}
