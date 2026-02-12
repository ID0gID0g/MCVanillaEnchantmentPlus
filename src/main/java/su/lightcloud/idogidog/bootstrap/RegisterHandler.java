package su.lightcloud.idogidog.bootstrap;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.registry.event.RegistryEvents;
import su.lightcloud.idogidog.bootstrap.definitions.EnchantmentDefinition;
import su.lightcloud.idogidog.handler.enchantments.*;
import su.lightcloud.idogidog.handler.enchantments.Smelter;
import su.lightcloud.idogidog.handler.enchantments.Timber;

import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public class RegisterHandler {
    private static final List<EnchantmentDefinition> ENCHANTMENT_DEFINITIONS = List.of(
            new Expansion(),
            new Endurance(),
            new Reprieve(),
            new MidasTouch(),
            new SoulBond(),
            new Smelter(),
            new Magnetism(),
            new Timber(),
            new Rebound(),
            new Shrouded()
    );

    public static void init(BootstrapContext context){
        context.getLifecycleManager().registerEventHandler(
                RegistryEvents.ENCHANTMENT.compose().newHandler(
                event -> {
                    for (EnchantmentDefinition definition : ENCHANTMENT_DEFINITIONS){
                        event.registry().register(
                                definition.getKey(),
                                builder -> definition.configure(builder, event));
                    }
                }));
    }
}
