package su.lightcloud.idogidog.handler.enchantments;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import io.papermc.paper.registry.set.RegistrySet;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.jetbrains.annotations.NotNull;
import su.lightcloud.idogidog.api.Enchantments;
import su.lightcloud.idogidog.bootstrap.definitions.EnchantmentDefinition;

import java.util.Iterator;

@SuppressWarnings("UnstableApiUsage")
public class Smelter implements EnchantmentDefinition {
    @Override
    public TypedKey<@NotNull Enchantment> getKey() {
        return Enchantments.SMELTER;
    }

    @Override
    public void configure(
            EnchantmentRegistryEntry.Builder builder,
            RegistryComposeEvent<@NotNull Enchantment, EnchantmentRegistryEntry.@NotNull Builder> event
    ) {
        builder.description(Component.text("Smelter"))
                .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_MINING_LOOT))
                .anvilCost(1)
                .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(15, 0))
                .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(65, 0))
                .weight(2)
                .maxLevel(1)
                .exclusiveWith(RegistrySet.keySet(
                        RegistryKey.ENCHANTMENT,
                        this.getKey(),
                        EnchantmentKeys.SILK_TOUCH
                ))
                .activeSlots(EquipmentSlotGroup.MAINHAND);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBlockDropItem(BlockDropItemEvent event){
        ItemStack tool = event.getPlayer().getInventory().getItemInMainHand();
        if (!checkEnchantment(tool, getEnchantment())) return;

        for (Item item : event.getItems()){
            ItemStack result = getSmeltedResult(item.getItemStack());
            if (result != null)
                item.setItemStack(result);
        }
    }

    public ItemStack getSmeltedResult(ItemStack item){
        Iterator<Recipe> iterator = Bukkit.recipeIterator();
        while (iterator.hasNext()) {
            Recipe recipe = iterator.next();
            if (recipe instanceof FurnaceRecipe furnaceRecipe) {
                if (furnaceRecipe.getInputChoice().test(item)) {
                    ItemStack result = furnaceRecipe.getResult().clone();
                    result.setAmount(item.getAmount());
                    return result;
                }
            }
        }
        return null;
    }
}
