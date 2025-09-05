package ru.kratosmc.utils;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class PlayerInventory {
    public static void dropAll(Player p) {
        for (ItemStack is : p.getInventory().getContents()) {
            if (is != null)
                p.getWorld().dropItemNaturally(p.getLocation(), is);
        }
        p.getInventory().setContents(new ItemStack[] {});
    }

    public static void clearAll(Player p, Material mat) {
        p.getInventory().remove(mat);
        if (p.getInventory().getItemInOffHand().getType() == mat) {
            p.getInventory().setItemInOffHand(new ItemStack(Material.AIR));
        }
    }
}
