package fr.tfot.tfot_dh;

public enum DhChunkDistanceProfile {
    RADIUS_32(32),
    RADIUS_40(40),
    RADIUS_48(48),
    RADIUS_56(56),
    RADIUS_64(64);

    private final int radius;

    DhChunkDistanceProfile(int radius) {
        this.radius = radius;
    }

    public int getRadius() {
        return radius;
    }

    public DhChunkDistanceProfile next() {
        DhChunkDistanceProfile[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }

    public static DhChunkDistanceProfile fromRadius(int radius) {
        for (DhChunkDistanceProfile value : values()) {
            if (value.radius == radius) {
                return value;
            }
        }
        return RADIUS_40;
    }
}
