package su.lightcloud.idogidog.api;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.enchantments.Enchantment;
import org.jetbrains.annotations.NotNull;
import su.lightcloud.idogidog.EnchantmentPlus;

public final class Enchantments {
    // Tool
    public static final TypedKey<@NotNull Enchantment> SMELTER = TypedKey.create(
            RegistryKey.ENCHANTMENT, Key.key(EnchantmentPlus.NAMESPACE, "smelter")
    );

    public static final TypedKey<@NotNull Enchantment> MAGNETISM = TypedKey.create(
            RegistryKey.ENCHANTMENT, Key.key(EnchantmentPlus.NAMESPACE, "magnetism")
    );

    public static final TypedKey<@NotNull Enchantment> TIMBER = TypedKey.create(
            RegistryKey.ENCHANTMENT, Key.key(EnchantmentPlus.NAMESPACE, "timber")
    );

    // Armor
    public static final TypedKey<@NotNull Enchantment> SHROUDED = TypedKey.create(
            RegistryKey.ENCHANTMENT, Key.key(EnchantmentPlus.NAMESPACE, "shrouded")
    );

    // Other
    public static final TypedKey<@NotNull Enchantment> REBOUND = TypedKey.create(
            RegistryKey.ENCHANTMENT, Key.key(EnchantmentPlus.NAMESPACE, "rebound")
    );

    public static final TypedKey<@NotNull Enchantment> EXPANSION = TypedKey.create(
            RegistryKey.ENCHANTMENT, Key.key(EnchantmentPlus.NAMESPACE, "expansion")
    );

    public static final TypedKey<@NotNull Enchantment> SOUL_BOND = TypedKey.create(
            RegistryKey.ENCHANTMENT, Key.key(EnchantmentPlus.NAMESPACE, "soul_bond")
    );

    public static final TypedKey<@NotNull Enchantment> MIDAS_TOUCH = TypedKey.create(
            RegistryKey.ENCHANTMENT, Key.key(EnchantmentPlus.NAMESPACE, "midas_touch")
    );

    public static final TypedKey<@NotNull Enchantment> ENDURANCE = TypedKey.create(
            RegistryKey.ENCHANTMENT, Key.key(EnchantmentPlus.NAMESPACE, "endurance")
    );

    public static final TypedKey<@NotNull Enchantment> REPRIEVE = TypedKey.create(
            RegistryKey.ENCHANTMENT, Key.key(EnchantmentPlus.NAMESPACE, "reprieve")
    );
}
