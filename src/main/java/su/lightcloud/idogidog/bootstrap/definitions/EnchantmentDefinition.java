package su.lightcloud.idogidog.bootstrap.definitions;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("UnstableApiUsage")
public interface EnchantmentDefinition extends Listener {
    TypedKey<@NotNull Enchantment> getKey();

    void configure(EnchantmentRegistryEntry.Builder builder,
                   RegistryComposeEvent<@NotNull Enchantment, EnchantmentRegistryEntry.@NotNull Builder> event);

    default Enchantment getEnchantment(){
        return RegistryAccess.registryAccess()
                .getRegistry(RegistryKey.ENCHANTMENT)
                .get(getKey());
    }

    default boolean checkEnchantment(ItemStack item, Enchantment enchantment){
        return item.containsEnchantment(enchantment);
    }

    default Integer getEnchantmentLevel(ItemStack item, Enchantment enchantment){
        return item.getEnchantmentLevel(enchantment);
    }
}
