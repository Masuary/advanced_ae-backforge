package net.pedroksl.advanced_ae.xmod.apoth;

import net.minecraft.world.entity.player.Player;

public class ApoEnchPlugin {

    public enum Enchantment {
        STABLE_FOOTING
    }

    public static boolean isSameAs(Enchantment enchantment, Enchantment ench) {
        return false;
//        return switch (ench) {
//            case STABLE_FOOTING -> enchantment instanceof StableFootingEnchant;
//        };
    }

    public static Enchantment getEnchantment(Enchantment enchantment) {
        return enchantment;
//        return switch (enchantment) {
//            case STABLE_FOOTING -> new StableFootingEnchant();
//        };
    }

    public static boolean checkForEnchant(Player player, Enchantment enchantment) {
        return false;
//        var armor = player.getArmorSlots();
//        for (var stack : armor) {
//            if (stack.getEnchantmentLevel(getEnchantment(enchantment)) > 0) {
//                return true;
//            }
//        }
//        return false;
    }
}
