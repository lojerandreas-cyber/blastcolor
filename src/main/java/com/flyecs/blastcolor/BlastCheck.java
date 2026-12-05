package com.flyecs.blastcolor;

import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;

public final class BlastCheck {
    private BlastCheck() {}

    public static boolean hasBlastProtection(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        ItemEnchantmentsComponent enchantments = stack.getEnchantments();
        if (enchantments == null || enchantments.isEmpty()) return false;
        for (RegistryEntry<Enchantment> entry : enchantments.getEnchantments()) {
            if (entry.matchesKey(Enchantments.BLAST_PROTECTION)) return true;
        }
        return false;
    }
}
