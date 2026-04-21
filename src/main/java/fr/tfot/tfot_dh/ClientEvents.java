package fr.tfot.tfot_dh;

import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.api.enums.config.EDhApiHorizontalQuality;
import com.seibel.distanthorizons.api.enums.config.EDhApiMaxHorizontalResolution;
import com.seibel.distanthorizons.api.enums.config.EDhApiVerticalQuality;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiTransparency;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ClientEvents {
    private static boolean appliedOnce = false;

    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END)
            return;

        if (appliedOnce)
            return;

        if (DhApi.Delayed.configs == null)
            return;

        applyAllSavedSettingsIfReady();
        appliedOnce = true;
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof OptionsScreen screen))
            return;

        int xLeft = screen.width / 2 - 155;
        int yBase = screen.height / 6 + 120;

        Button renderingButton = Button.builder(buildRenderingButtonText(), btn -> {
            boolean next = !getCurrentEffectiveRenderingState();

            DhToggleStorage.setDesiredEnabled(next);
            applyRenderingIfReady(next);

            btn.setMessage(buildRenderingButtonText());
        }).pos(xLeft, yBase).size(150, 20).build();

        Button qualityButton = Button.builder(buildQualityButtonText(), btn -> {
            DhQualityProfile next = DhToggleStorage.getQualityProfile().next();

            DhToggleStorage.setQualityProfile(next);
            applyQualityIfReady(next);

            btn.setMessage(buildQualityButtonText());
        }).pos(xLeft, yBase + 24).size(150, 20).build();

        Button radiusButton = Button.builder(buildChunkDistanceButtonText(), btn -> {
            DhChunkDistanceProfile next = DhToggleStorage.getChunkDistanceProfile().next();

            DhToggleStorage.setChunkDistanceProfile(next);
            applyChunkDistanceIfReady(next);

            btn.setMessage(buildChunkDistanceButtonText());
        }).pos(xLeft, yBase + 48).size(150, 20).build();

        event.addListener(renderingButton);
        event.addListener(qualityButton);
        event.addListener(radiusButton);
    }

    private static void applyAllSavedSettingsIfReady() {
        if (DhApi.Delayed.configs == null)
            return;

        applyRenderingIfReady(DhToggleStorage.getDesiredEnabled());
        applyQualityIfReady(DhToggleStorage.getQualityProfile());
        applyChunkDistanceIfReady(DhToggleStorage.getChunkDistanceProfile());
    }

    private static void applyRenderingIfReady(boolean value) {
        if (DhApi.Delayed.configs == null)
            return;

        var renderingConfig = DhApi.Delayed.configs.graphics().renderingEnabled();
        if (renderingConfig.getCanBeOverrodeByApi())
            renderingConfig.setValue(value);
    }

    private static void applyQualityIfReady(DhQualityProfile profile) {
        if (DhApi.Delayed.configs == null)
            return;

        var graphics = DhApi.Delayed.configs.graphics();

        var maxHorizontalResolution = graphics.maxHorizontalResolution();
        var verticalQuality = graphics.verticalQuality();
        var horizontalQuality = graphics.horizontalQuality();
        var transparency = graphics.transparency();

        if (!maxHorizontalResolution.getCanBeOverrodeByApi()
                || !verticalQuality.getCanBeOverrodeByApi()
                || !horizontalQuality.getCanBeOverrodeByApi()
                || !transparency.getCanBeOverrodeByApi()) {
            return;
        }

        switch (profile) {
            case LOW -> {
                maxHorizontalResolution.setValue(EDhApiMaxHorizontalResolution.HALF_CHUNK);
                verticalQuality.setValue(EDhApiVerticalQuality.LOW);
                horizontalQuality.setValue(EDhApiHorizontalQuality.LOW);
                transparency.setValue(EDhApiTransparency.FAKE);
            }
            case MEDIUM -> {
                maxHorizontalResolution.setValue(EDhApiMaxHorizontalResolution.FOUR_BLOCKS);
                verticalQuality.setValue(EDhApiVerticalQuality.MEDIUM);
                horizontalQuality.setValue(EDhApiHorizontalQuality.MEDIUM);
                transparency.setValue(EDhApiTransparency.COMPLETE);
            }
            case HIGH -> {
                maxHorizontalResolution.setValue(EDhApiMaxHorizontalResolution.TWO_BLOCKS);
                verticalQuality.setValue(EDhApiVerticalQuality.HIGH);
                horizontalQuality.setValue(EDhApiHorizontalQuality.HIGH);
                transparency.setValue(EDhApiTransparency.COMPLETE);
            }
            case EXTREME -> {
                maxHorizontalResolution.setValue(EDhApiMaxHorizontalResolution.BLOCK);
                verticalQuality.setValue(EDhApiVerticalQuality.EXTREME);
                horizontalQuality.setValue(EDhApiHorizontalQuality.EXTREME);
                transparency.setValue(EDhApiTransparency.COMPLETE);
            }
        }
    }

    private static void applyChunkDistanceIfReady(DhChunkDistanceProfile profile) {
        if (DhApi.Delayed.configs == null)
            return;

        var chunkDistance = DhApi.Delayed.configs.graphics().chunkRenderDistance();
        if (chunkDistance.getCanBeOverrodeByApi())
            chunkDistance.setValue(profile.getRadius());
    }

    private static boolean getCurrentEffectiveRenderingState() {
        if (DhApi.Delayed.configs != null) {
            Boolean active = DhApi.Delayed.configs.graphics().renderingEnabled().getValue();
            if (active != null)
                return active;
        }

        return DhToggleStorage.getDesiredEnabled();
    }

    private static Component buildRenderingButtonText() {
        return Component.literal("Distant Horizons : " + (getCurrentEffectiveRenderingState() ? "Activé" : "Désactivé"));
    }

    private static Component buildQualityButtonText() {
        return switch (DhToggleStorage.getQualityProfile()) {
            case LOW -> Component.literal("Qualité : Faible");
            case MEDIUM -> Component.literal("Qualité : Moyenne");
            case HIGH -> Component.literal("Qualité : Élevée");
            case EXTREME -> Component.literal("Qualité : Extrême");
        };
    }

    private static Component buildChunkDistanceButtonText() {
        return Component.literal("Distance d'affichage : " + DhToggleStorage.getChunkDistanceProfile().getRadius());
    }
}