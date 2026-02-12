package su.lightcloud.idogidog;

import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import su.lightcloud.idogidog.handler.enchantments.*;
import su.lightcloud.idogidog.handler.enchantments.Rebound;
import su.lightcloud.idogidog.handler.enchantments.Smelter;
import su.lightcloud.idogidog.handler.enchantments.Timber;

import java.util.List;

public final class EnchantmentPlus extends JavaPlugin {
    public static final String NAMESPACE = "lightcloud";
    private static EnchantmentPlus instance;

    public static EnchantmentPlus getInstance() {
        return instance;
    }

    private static final List<Listener> ENCHANTMENTS = List.of(
            new Expansion(),
            new Endurance(),
            new Reprieve(),
            new SoulBond(),
            new MidasTouch(),
            new Smelter(),
            new Magnetism(),
            new Timber(),
            new Rebound()
    );

    @Override
    public void onEnable() {
        instance = this;

        for (var enchantment : ENCHANTMENTS){
            getServer().getPluginManager().registerEvents(enchantment, this);
        }
    }

    @Override
    public void onDisable() {
        // Logic
    }
}
