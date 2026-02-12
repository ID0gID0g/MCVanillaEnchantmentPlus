package su.lightcloud.idogidog.handler.enchantments;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import io.papermc.paper.registry.set.RegistrySet;
import net.kyori.adventure.text.Component;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import su.lightcloud.idogidog.api.Enchantments;
import su.lightcloud.idogidog.bootstrap.definitions.EnchantmentDefinition;

import java.util.Iterator;
import java.util.Map;

@SuppressWarnings("UnstableApiUsage")
public class Magnetism implements EnchantmentDefinition {
    @Override
    public TypedKey<@NotNull Enchantment> getKey() {
        return Enchantments.MAGNETISM;
    }

    @Override
    public void configure(
            EnchantmentRegistryEntry.Builder builder,
            RegistryComposeEvent<@NotNull Enchantment, EnchantmentRegistryEntry.@NotNull Builder> event
    ) {
        builder.description(Component.text("Magnetism"))
                .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_MINING_LOOT))
                .anvilCost(1)
                .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(15, 0))
                .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(65, 0))
                .weight(2)
                .maxLevel(1)
                .exclusiveWith(RegistrySet.keySet(
                        RegistryKey.ENCHANTMENT,
                        this.getKey()
                ))
                .activeSlots(EquipmentSlotGroup.MAINHAND);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockDropItem(BlockDropItemEvent event){
        Player player = event.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();

        if (!checkEnchantment(tool, getEnchantment())) return;

        event.getItems().removeIf(item -> applyMagnetism(player, item));
    }

    public boolean applyMagnetism(Player player, Item item) {
        ItemStack stack = item.getItemStack();
        Map<Integer, ItemStack> remaining = player.getInventory().addItem(stack);

        if (remaining.isEmpty()) {
            return true;
        } else {
            item.setItemStack(remaining.get(0));
            return false;
        }
    }
}
