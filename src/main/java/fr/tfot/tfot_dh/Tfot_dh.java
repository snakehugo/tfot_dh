package fr.tfot.tfot_dh;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(Tfot_dh.MODID)
public class Tfot_dh {

    public static final String MODID = "tfot_dh";

    public Tfot_dh() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            DhToggleStorage.load();
            MinecraftForge.EVENT_BUS.register(ClientEvents.class);
        }
    }
}
