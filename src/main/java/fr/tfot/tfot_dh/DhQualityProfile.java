package fr.tfot.tfot_dh;

public enum DhQualityProfile {
    LOW,
    MEDIUM,
    HIGH,
    EXTREME;

    public DhQualityProfile next() {
        DhQualityProfile[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }
}