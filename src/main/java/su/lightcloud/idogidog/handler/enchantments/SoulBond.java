package su.lightcloud.idogidog.handler.enchantments;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import io.papermc.paper.registry.set.RegistrySet;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import com.destroystokyo.paper.event.player.PlayerPostRespawnEvent;
import su.lightcloud.idogidog.api.Enchantments;
import su.lightcloud.idogidog.bootstrap.definitions.EnchantmentDefinition;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@SuppressWarnings("UnstableApiUsage")
public class SoulBond implements EnchantmentDefinition {
    private final Map<UUID, Map<Integer, ItemStack>> savedInventories = new HashMap<>();

    @Override
    public TypedKey<@NotNull Enchantment> getKey() {
        return Enchantments.SOUL_BOND;
    }

    @Override
    public void configure(
            EnchantmentRegistryEntry.Builder builder,
            RegistryComposeEvent<@NotNull Enchantment, EnchantmentRegistryEntry.@NotNull Builder> event
    ) {
        builder.description(Component.text("Soul bond"))
                .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_VANISHING))
                .anvilCost(4)
                .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(20, 10))
                .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(50, 10))
                .weight(1)
                .maxLevel(3)
                .activeSlots(EquipmentSlotGroup.ANY);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Enchantment soulBond = getEnchantment();
        var vanishingCurse = RegistryAccess.registryAccess()
                .getRegistry(RegistryKey.ENCHANTMENT)
                .get(NamespacedKey.minecraft("vanishing_curse"));

        Map<Integer, ItemStack> toSave = new HashMap<>();

        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack item = player.getInventory().getItem(i);

            if (item != null && item.getType() != Material.AIR && item.containsEnchantment(soulBond)) {
                processSoulBondLogic(item, soulBond, vanishingCurse);

                event.getDrops().remove(item);

                toSave.put(i, item.clone());
            }
        }

        if (!toSave.isEmpty()) {
            savedInventories.put(player.getUniqueId(), toSave);
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerPostRespawnEvent event) {
        Player player = event.getPlayer();
        Map<Integer, ItemStack> items = savedInventories.remove(player.getUniqueId());

        if (items != null) {
            items.forEach((slot, item) -> {
                player.getInventory().setItem(slot, item);
            });
        }
    }

    private void processSoulBondLogic(ItemStack item, Enchantment soulBond, Enchantment vanishingCurse) {
        int level = item.getEnchantmentLevel(soulBond);
        ItemMeta meta = item.getItemMeta();

        meta.removeEnchant(soulBond);
        if (level > 1) {
            meta.addEnchant(soulBond, level - 1, true);
        } else {
            if (vanishingCurse != null) {
                meta.addEnchant(vanishingCurse, 1, true);
            }
        }
        item.setItemMeta(meta);
    }
}