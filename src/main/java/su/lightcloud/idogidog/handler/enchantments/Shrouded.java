package su.lightcloud.idogidog.handler.enchantments;

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.jetbrains.annotations.NotNull;
import su.lightcloud.idogidog.api.Enchantments;
import su.lightcloud.idogidog.bootstrap.definitions.EnchantmentDefinition;

import java.util.Objects;

@SuppressWarnings("UnstableApiUsage")
public class Shrouded implements EnchantmentDefinition {
    private final String TEAM_NAME = "shrouded";

    @Override
    public TypedKey<@NotNull Enchantment> getKey() {
        return Enchantments.SHROUDED;
    }

    @Override
    public void configure(
            EnchantmentRegistryEntry.Builder builder,
            RegistryComposeEvent<@NotNull Enchantment, EnchantmentRegistryEntry.@NotNull Builder> event
    ) {
        builder.description(Component.text("Shrouded"))
                .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_HEAD_ARMOR))
                .anvilCost(1)
                .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(15, 0))
                .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(65, 0))
                .weight(2)
                .maxLevel(1)
                .activeSlots(EquipmentSlotGroup.MAINHAND);
    }

    @EventHandler
    public void onArmorChange(PlayerArmorChangeEvent event) {
        Player player = event.getPlayer();
        ItemStack newItem = event.getNewItem();
        ItemStack oldItem = event.getOldItem();

        boolean newHasShrouded = newItem.containsEnchantment(Objects.requireNonNull(RegistryAccess.registryAccess()
                .getRegistry(RegistryKey.ENCHANTMENT)
                .get(Enchantments.SHROUDED)));
        boolean oldHasShrouded = oldItem.containsEnchantment(Objects.requireNonNull(RegistryAccess.registryAccess()
                .getRegistry(RegistryKey.ENCHANTMENT)
                .get(Enchantments.SHROUDED)));

        if (newHasShrouded)
            applyShrouded(player);
        else if (oldHasShrouded)
            removeShrouded(player);
    }

    public void applyShrouded(Player player) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        Team team = scoreboard.getTeam(TEAM_NAME);

        if (team == null) {
            team = scoreboard.registerNewTeam(TEAM_NAME);
            team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
        }
        team.addEntry(player.getName());
    }

    public void removeShrouded(Player player) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        Team team = scoreboard.getTeam(TEAM_NAME);

        if (team != null && team.hasEntry(player.getName())) {
            team.removeEntry(player.getName());
        }
    }
}
