package su.lightcloud.idogidog.handler.enchantments;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import io.papermc.paper.registry.set.RegistrySet;
import net.kyori.adventure.text.Component;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerItemBreakEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import su.lightcloud.idogidog.api.Enchantments;
import su.lightcloud.idogidog.bootstrap.definitions.EnchantmentDefinition;

@SuppressWarnings("UnstableApiUsage")
public class Endurance implements EnchantmentDefinition {
    @Override
    public TypedKey<@NotNull Enchantment> getKey() {
        return Enchantments.ENDURANCE;
    }

    @Override
    public void configure(
            EnchantmentRegistryEntry.Builder builder,
            RegistryComposeEvent<@NotNull Enchantment, EnchantmentRegistryEntry.@NotNull Builder> event
    ) {
        builder.description(Component.text("Endurance"))
                .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.CHEST_ARMOR))
                .anvilCost(1)
                .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(15, 0))
                .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(65, 0))
                .weight(1)
                .maxLevel(3)
                .exclusiveWith(RegistrySet.keySet(
                        RegistryKey.ENCHANTMENT,
                        this.getKey()
                ))
                .activeSlots(EquipmentSlotGroup.ANY);
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onItemBreak(PlayerItemBreakEvent event){
        Player player = event.getPlayer();
        ItemStack broken = event.getBrokenItem();

        if (checkEnchantment(broken, getEnchantment())){
            player.addPotionEffect(new PotionEffect(
                    PotionEffectType.RESISTANCE,
                    20 * 10 * getEnchantmentLevel(broken, getEnchantment()),
                    1,
                    true,
                    false
            ));
        }
    }
}
