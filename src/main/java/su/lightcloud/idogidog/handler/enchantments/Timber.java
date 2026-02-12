package su.lightcloud.idogidog.handler.enchantments;

import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import su.lightcloud.idogidog.api.Enchantments;
import su.lightcloud.idogidog.bootstrap.definitions.EnchantmentDefinition;

import java.util.*;

@SuppressWarnings("UnstableApiUsage")
public class Timber implements EnchantmentDefinition {
    @Override
    public TypedKey<@NotNull Enchantment> getKey() {
        return Enchantments.TIMBER;
    }

    @Override
    public void configure(
            EnchantmentRegistryEntry.Builder builder,
            RegistryComposeEvent<@NotNull Enchantment, EnchantmentRegistryEntry.@NotNull Builder> event
    ) {
        builder.description(Component.text("Timber"))
                .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.AXES))
                .anvilCost(1)
                .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(15, 0))
                .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(65, 0))
                .weight(2)
                .maxLevel(3)
                .activeSlots(EquipmentSlotGroup.MAINHAND);
    }
    private final Set<Location> processingBlocks = new HashSet<>();

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onTimberBreak(BlockBreakEvent event) {
        Block block = event.getBlock();

        if (processingBlocks.remove(block.getLocation())) return;

        Player player = event.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();

        if (!checkEnchantment(tool, getEnchantment())) return;
        if (!Tag.LOGS.isTagged(block.getType())) return;

        int level = getEnchantmentLevel(tool, getEnchantment());
        Set<Block> blocks = getTreeBlocks(block, level);
        blocks.remove(block);

        ItemMeta meta = tool.getItemMeta();
        if (!(meta instanceof Damageable damageable)) return;

        int unbreakingLevel = tool.getEnchantmentLevel(org.bukkit.enchantments.Enchantment.UNBREAKING);
        java.util.Random random = new java.util.Random();

        for (Block b : blocks) {
            if (damageable.getDamage() >= tool.getType().getMaxDurability()) break;
            processingBlocks.add(b.getLocation());

            player.breakBlock(b);

            if (unbreakingLevel <= 0 || random.nextInt(unbreakingLevel + 1) == 0) {
                damageable.setDamage(damageable.getDamage() + 1);
            }
        }
        tool.setItemMeta(damageable);
    }

    private boolean shouldReduceDurability(int unbreakingLevel) {
        if (unbreakingLevel <= 0) return true;
        return new java.util.Random().nextInt(unbreakingLevel + 1) == 0;
    }

    public Set<Block> getTreeBlocks(Block startBlock, int level) {
        Set<Block> treeBlocks = new LinkedHashSet<>();
        Queue<Block> toCheck = new LinkedList<>();

        if (!Tag.LOGS.isTagged(startBlock.getType())) return treeBlocks;

        toCheck.add(startBlock);

        while (!toCheck.isEmpty() && treeBlocks.size() < 20 * level) {
            Block current = toCheck.poll();

            if (treeBlocks.contains(current)) continue;
            treeBlocks.add(current);

            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        if (x == 0 && y == 0 && z == 0) continue;

                        Block relative = current.getRelative(x, y, z);
                        if (relative.getType() == startBlock.getType()) {
                            toCheck.add(relative);
                        }
                    }
                }
            }
        }
        return treeBlocks;
    }
}
