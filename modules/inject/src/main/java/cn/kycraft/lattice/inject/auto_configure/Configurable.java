package cn.kycraft.lattice.inject.auto_configure;

import io.micronaut.context.ApplicationContext;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Opt-in interface for Micronaut beans that contribute NeoForge configuration entries.
 *
 * <p>During {@link #configure(ApplicationContext, IEventBus, ModContainer)}, every
 * {@code Configurable} bean receives one builder per {@link ModConfig.Type}. Empty builders
 * are discarded, so a bean only needs to override the categories it uses. Because the bean is
 * created at context startup, its configuration values are ready before registries dispatch.</p>
 */
public interface Configurable {
    /**
     * Collects configuration from all beans and registers every non-empty config category.
     *
     * @param context running Micronaut context containing configurable beans
     * @param modEventBus mod event bus used by the owning mod
     * @param modContainer container receiving the generated config specifications
     */
    public static void configure(ApplicationContext context, IEventBus modEventBus, ModContainer modContainer) {
        ForgeConfigSpec.Builder specClient = new ForgeConfigSpec.Builder();
        ForgeConfigSpec.Builder specServer = new ForgeConfigSpec.Builder();
        ForgeConfigSpec.Builder specCommon = new ForgeConfigSpec.Builder();
        ForgeConfigSpec.Builder specStartUp = new ForgeConfigSpec.Builder();
        for (Configurable configurable : context.getBeansOfType(Configurable.class)) {
            configurable.onConfigure(ModConfig.Type.CLIENT, specClient);
            configurable.onConfigure(ModConfig.Type.SERVER, specServer);
            configurable.onConfigure(ModConfig.Type.COMMON, specCommon);
            configurable.onConfigure(ModConfig.Type.STARTUP, specStartUp);
        }
        registerConfig(modContainer, ModConfig.Type.CLIENT, specClient);
        registerConfig(modContainer, ModConfig.Type.SERVER, specServer);
        registerConfig(modContainer, ModConfig.Type.COMMON, specCommon);
        registerConfig(modContainer, ModConfig.Type.STARTUP, specStartUp);
    }


    private static void registerConfig(ModContainer modContainer, ModConfig.Type type, ForgeConfigSpec.Builder specBuilder) {
        IConfigSpec spec = specBuilder.build();
        if(spec.isEmpty())
            return;
        modContainer.registerConfig(type, spec);
    }

    /**
     * Dispatches to the category-specific callback for {@code type}.
     *
     * @param type the configuration category being built
     * @param builder the shared builder for that category
     */
    public default void onConfigure(ModConfig.Type type, ForgeConfigSpec.Builder builder) {
        if(type == ModConfig.Type.CLIENT)
            configureClient(builder);
        else if(type == ModConfig.Type.SERVER)
            configureServer(builder);
        else if(type == ModConfig.Type.COMMON)
            configureCommon(builder);
        else if(type == ModConfig.Type.STARTUP)
            configureStartup(builder);
    }

    /**
     * Adds client-only settings to the client configuration.
     *
     * @param builder client configuration builder
     */
    public default void configureClient(ForgeConfigSpec.Builder builder){}
    /**
     * Adds server-authoritative settings to the server configuration.
     *
     * @param builder server configuration builder
     */
    public default void configureServer(ForgeConfigSpec.Builder builder){}
    /**
     * Adds settings shared by client and server.
     *
     * @param builder common configuration builder
     */
    public default void configureCommon(ForgeConfigSpec.Builder builder){}
    /**
     * Adds startup settings that must be available before world loading.
     *
     * @param builder startup configuration builder
     */
    public default void configureStartup(ForgeConfigSpec.Builder builder){}
}
