package su.lightcloud.idogidog.handler.enchantments;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import io.papermc.paper.registry.set.RegistrySet;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import su.lightcloud.idogidog.api.Enchantments;
import su.lightcloud.idogidog.bootstrap.definitions.EnchantmentDefinition;

@SuppressWarnings("UnstableApiUsage")
public class Rebound implements EnchantmentDefinition {
    @Override
    public TypedKey<@NotNull Enchantment> getKey() {
        return Enchantments.REBOUND;
    }

    @Override
    public void configure(
            EnchantmentRegistryEntry.Builder builder,
            RegistryComposeEvent<@NotNull Enchantment, EnchantmentRegistryEntry.@NotNull Builder> event
    ) {
        builder.description(Component.text("Rebound"))
                .supportedItems(RegistrySet.keySet(RegistryKey.ITEM, ItemTypeKeys.SHIELD))
                .anvilCost(2)
                .weight(5)
                .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(15, 0))
                .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(65, 0))
                .maxLevel(3)
                .activeSlots(EquipmentSlotGroup.ANY);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShieldRebound(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;
        if (!victim.isBlocking()) return;

        int level = checkShieldEnchantment(victim);

        if (event.getDamager() instanceof LivingEntity attacker){
            Vector direction = attacker.getLocation().toVector()
                    .subtract(victim.getLocation().toVector())
                    .normalize()
                    .multiply(0.35 * level)
                    .setY(0.1 * level);

            attacker.setVelocity(direction);

            attacker.getWorld().spawnParticle(Particle.CLOUD, attacker.getLocation()
                    .add(0, 1, 0), 5, 0.2, 0.2, 0.2, 0.1);
            victim.getWorld().playSound(victim.getLocation(), Sound.ITEM_SHIELD_BLOCK, 1.0f, 0.8f);
        }
    }

    private Integer checkShieldEnchantment(Player player) {
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        ItemStack offHand = player.getInventory().getItemInOffHand();

        if (mainHand.getType().equals(Material.SHIELD) && checkEnchantment(mainHand, getEnchantment()))
            return getEnchantmentLevel(mainHand, getEnchantment());
        if (offHand.getType().equals(Material.SHIELD) && checkEnchantment(offHand, getEnchantment()))
            return getEnchantmentLevel(offHand, getEnchantment());

        return 0;
    }
}