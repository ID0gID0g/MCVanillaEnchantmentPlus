package su.lightcloud.idogidog.handler.enchantments;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import io.papermc.paper.registry.set.RegistrySet;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import su.lightcloud.idogidog.api.Enchantments;
import su.lightcloud.idogidog.bootstrap.definitions.EnchantmentDefinition;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@SuppressWarnings("UnstableApiUsage")
public class MidasTouch implements EnchantmentDefinition {
    @Override
    public TypedKey<@NotNull Enchantment> getKey() {
        return Enchantments.MIDAS_TOUCH;
    }

    @Override
    public void configure(
            EnchantmentRegistryEntry.Builder builder,
            RegistryComposeEvent<@NotNull Enchantment, EnchantmentRegistryEntry.@NotNull Builder> event
    ) {
        builder.description(Component.text("Midas touch"))
                .supportedItems(RegistrySet.keySet(RegistryKey.ITEM, ItemTypeKeys.NETHERITE_HOE))
                .anvilCost(1)
                .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(15, 0))
                .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(65, 0))
                .weight(1)
                .maxLevel(5)
                .exclusiveWith(RegistrySet.keySet(
                        RegistryKey.ENCHANTMENT,
                        this.getKey()
                ))
                .activeSlots(EquipmentSlotGroup.MAINHAND);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockDropItem(BlockDropItemEvent event){
        ItemStack tool = event.getPlayer().getInventory().getItemInMainHand();
        List<Item> items = event.getItems();

        if (checkEnchantment(tool, getEnchantment())){
            if (getEnchantmentLevel(tool, getEnchantment()) <= 0) return;
            for (var item : items){
                ItemStack drop = item.getItemStack();

                double random = ThreadLocalRandom.current().nextDouble();
                double gold = 0.08 * getEnchantmentLevel(tool, getEnchantment());

                if (drop.getType().equals(Material.APPLE)){
                    if (random < gold) {
                        ItemStack result = new ItemStack(Material.GOLDEN_APPLE, drop.getAmount());

                        double notch = ThreadLocalRandom.current().nextDouble();
                        if (getEnchantmentLevel(tool, getEnchantment()) == 4 && notch < 0.01){
                            result = new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, drop.getAmount());
                        } else if (getEnchantmentLevel(tool, getEnchantment()) == 5 && notch < 0.02) {
                            result = new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, drop.getAmount());
                        }

                        item.setItemStack(result);
                        event.getBlock().getWorld().playSound(event.getBlock().getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 1);
                    }
                } else if (drop.getType().equals(Material.CARROT)) {
                    if (random < gold){
                        ItemStack result = new ItemStack(Material.GOLDEN_CARROT, drop.getAmount());
                        item.setItemStack(result);
                        event.getBlock().getWorld().playSound(event.getBlock().getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1, 1);
                    }
                }
            }
        }
    }
}
