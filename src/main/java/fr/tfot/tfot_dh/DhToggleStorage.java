package fr.tfot.tfot_dh;

import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class DhToggleStorage {
    private static final String KEY_RENDERING = "dhRenderingEnabled";
    private static final String KEY_QUALITY = "dhQualityProfile";
    private static final String KEY_CHUNK_RADIUS = "dhChunkRenderDistanceRadius";

    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("tfot_dh.properties");

    private static boolean desiredEnabled = true;
    private static DhQualityProfile qualityProfile = DhQualityProfile.LOW;
    private static DhChunkDistanceProfile chunkDistanceProfile = DhChunkDistanceProfile.RADIUS_40;

    private DhToggleStorage() {
    }

    public static void load() {
        Properties props = new Properties();

        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) {
                props.load(in);

                desiredEnabled = Boolean.parseBoolean(props.getProperty(KEY_RENDERING, "true"));

                String qualityName = props.getProperty(KEY_QUALITY, DhQualityProfile.LOW.name());
                try {
                    qualityProfile = DhQualityProfile.valueOf(qualityName);
                } catch (IllegalArgumentException ex) {
                    qualityProfile = DhQualityProfile.LOW;
                }

                int radius = Integer.parseInt(props.getProperty(KEY_CHUNK_RADIUS, "40"));
                chunkDistanceProfile = DhChunkDistanceProfile.fromRadius(radius);

            } catch (IOException | NumberFormatException e) {
                e.printStackTrace();
                desiredEnabled = true;
                qualityProfile = DhQualityProfile.LOW;
                chunkDistanceProfile = DhChunkDistanceProfile.RADIUS_40;
            }
        } else {
            desiredEnabled = true;
            qualityProfile = DhQualityProfile.LOW;
            chunkDistanceProfile = DhChunkDistanceProfile.RADIUS_40;
            save();
        }
    }

    public static void save() {
        Properties props = new Properties();
        props.setProperty(KEY_RENDERING, Boolean.toString(desiredEnabled));
        props.setProperty(KEY_QUALITY, qualityProfile.name());
        props.setProperty(KEY_CHUNK_RADIUS, Integer.toString(chunkDistanceProfile.getRadius()));

        try {
            if (FILE.getParent() != null) {
                Files.createDirectories(FILE.getParent());
            }

            try (OutputStream out = Files.newOutputStream(FILE)) {
                props.store(out, "TFOT DH Rendering config");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static boolean getDesiredEnabled() {
        return desiredEnabled;
    }

    public static void setDesiredEnabled(boolean value) {
        desiredEnabled = value;
        save();
    }

    public static DhQualityProfile getQualityProfile() {
        return qualityProfile;
    }

    public static void setQualityProfile(DhQualityProfile profile) {
        qualityProfile = profile;
        save();
    }

    public static DhChunkDistanceProfile getChunkDistanceProfile() {
        return chunkDistanceProfile;
    }

    public static void setChunkDistanceProfile(DhChunkDistanceProfile profile) {
        chunkDistanceProfile = profile;
        save();
    }
}