package dev.adenvt.sharediscount;

import org.bukkit.plugin.java.JavaPlugin;

public final class ShareDiscountPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(new CureDiscountListener(this), this);
        getLogger().info("ShareDiscount enabled - villager cure discounts are shared with all players.");
    }
}
