package su.lightcloud.idogidog.handler.enchantments;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import io.papermc.paper.registry.set.RegistrySet;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BundleMeta;
import org.jetbrains.annotations.NotNull;
import su.lightcloud.idogidog.api.Enchantments;
import su.lightcloud.idogidog.bootstrap.definitions.EnchantmentDefinition;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public class Expansion implements EnchantmentDefinition {
    @Override
    public TypedKey<@NotNull Enchantment> getKey() {
        return Enchantments.EXPANSION;
    }

    @Override
    public void configure(
            EnchantmentRegistryEntry.Builder builder,
            RegistryComposeEvent<@NotNull Enchantment, EnchantmentRegistryEntry.@NotNull Builder> event
    ) {
        builder.description(Component.text("Expansion"))
                .supportedItems(RegistrySet.keySet(RegistryKey.ITEM, ItemTypeKeys.BUNDLE))
                .anvilCost(1)
                .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(15, 0))
                .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(65, 0))
                .weight(2)
                .maxLevel(3)
                .exclusiveWith(RegistrySet.keySet(
                        RegistryKey.ENCHANTMENT,
                        this.getKey()
                ))
                .activeSlots(EquipmentSlotGroup.ANY);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBundleClick(InventoryClickEvent event) {
        if (event.getClick() != ClickType.RIGHT) return;

        ItemStack cursor = event.getCursor();
        ItemStack clicked = event.getCurrentItem();

        if (isBundle(clicked) && !cursor.getType().isAir()) {
            event.setCancelled(true);
            if (handleAddition(clicked, cursor)) {
                playBundleSound(event.getWhoClicked().getLocation());
            }
        }
        else if (isBundle(cursor) && clicked != null && !clicked.getType().isAir()) {
            event.setCancelled(true);
            if (handleAddition(cursor, clicked)) {
                playBundleSound(event.getWhoClicked().getLocation());
            }
        }
    }

    private boolean handleAddition(ItemStack bundle, ItemStack item) {
        BundleMeta meta = (BundleMeta) bundle.getItemMeta();
        if (meta == null) return false;

        List<ItemStack> items = new ArrayList<>(meta.getItems());
        int currentWeight = calculateWeight(items);

        int level = bundle.getEnchantmentLevel(getEnchantment());
        int maxCapacity = (level > 0) ? 64 * (2 * level + 1) : 64;

        int itemWeightPerUnit = 64 / item.getMaxStackSize();
        int canAddAmount = (maxCapacity - currentWeight) / itemWeightPerUnit;

        if (canAddAmount <= 0) return false;

        int amountToAdd = Math.min(item.getAmount(), canAddAmount);
        if (amountToAdd <= 0) return false;

        ItemStack toAdd = item.clone();
        toAdd.setAmount(amountToAdd);

        boolean merged = false;
        for (ItemStack inBundle : items) {
            if (inBundle.isSimilar(toAdd)) {
                int spaceInStack = inBundle.getMaxStackSize() - inBundle.getAmount();
                int transfer = Math.min(spaceInStack, toAdd.getAmount());
                if (transfer > 0) {
                    inBundle.setAmount(inBundle.getAmount() + transfer);
                    toAdd.setAmount(toAdd.getAmount() - transfer);
                }
            }
            if (toAdd.getAmount() <= 0) {
                merged = true;
                break;
            }
        }

        if (!merged && toAdd.getAmount() > 0) {
            items.addFirst(toAdd);
        }

        item.setAmount(item.getAmount() - amountToAdd);

        meta.setItems(items);
        bundle.setItemMeta(meta);
        return true;
    }

    private void playBundleSound(org.bukkit.Location loc) {
        loc.getWorld().playSound(loc, org.bukkit.Sound.ITEM_BUNDLE_INSERT, 1.0f, 1.0f);
    }

    private boolean isBundle(ItemStack item){
        return item != null && item.getType().equals(Material.BUNDLE);
    }

    private int getWeight(ItemStack item){
        return (64 / item.getMaxStackSize()) * item.getAmount();
    }

    private int calculateWeight(List<ItemStack> items){
        return items.stream().mapToInt(this::getWeight).sum();
    }
}
