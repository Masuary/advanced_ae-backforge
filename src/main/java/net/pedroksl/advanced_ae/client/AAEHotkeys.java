package net.pedroksl.advanced_ae.client;

import net.pedroksl.advanced_ae.AdvancedAE;

public class AAEHotkeys extends Hotkeys {

    public static final AAEHotkeys INSTANCE = new AAEHotkeys();

    AAEHotkeys() {
        super(AdvancedAE.MOD_ID);
    }
}
