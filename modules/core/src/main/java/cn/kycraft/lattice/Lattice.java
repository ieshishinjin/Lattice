package cn.kycraft.lattice;

import net.minecraftforge.eventbus.api.EventPriority;

import io.micronaut.context.ApplicationContext;

import cn.kycraft.lattice.content.document.DocumentComponentRegistries;
import cn.kycraft.lattice.content.document.DocumentItem;
import cn.kycraft.lattice.inject.ModApplicationContext;
import net.minecraft.network.chat.Component;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoader;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import cn.kycraft.lattice.compat.network.RegisterPayloadHandlersEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModContainer;

/**
 * Core mod entry point and process-wide Micronaut context accessor.
 *
 * <p>The mod constructor initializes the shared {@link ApplicationContext} and publishes
 * {@link LatticeStartupEvent} on the mod event bus. Downstream mods that create their own
 * {@link cn.kycraft.lattice.registration.Registry} can use {@link #afterRunning(IEventBus, Runnable)}
 * to defer registration until the context is running.</p>
 *
 * <pre>{@code
 * Registry registry = LatticeRegistry.getRegistryOf(MODID);
 * registry.register(modEventBus);
 * if (FMLEnvironment.dist == Dist.CLIENT) {
 *     registry.registerClient(modEventBus);
 * }
 * }</pre>
 */
@Mod(Lattice.MODID)
public class Lattice {

    /** Process-wide Micronaut context created for Lattice's own beans. */
    public static final ApplicationContext context = ModApplicationContext.create(Lattice.class, "cn.kycraft.lattice");
    /** Lattice's mod id, also used as the default namespace for library registrations. */
    public static final String MODID = "lattice";

    public Lattice() {
        var loading = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get();
        IEventBus modEventBus = loading.getModEventBus();
        ModContainer modContainer = loading.getContainer();
        ModApplicationContext.init(context, modEventBus, modContainer);
        ModLoader.get().postEvent(new LatticeStartupEvent());
        modEventBus.addListener(EventPriority.NORMAL, false, FMLCommonSetupEvent.class, event -> {
            cn.kycraft.lattice.compat.network.PayloadChannel.channel();
            ModLoader.get().postEvent(new RegisterPayloadHandlersEvent());
        });
        NightlyUpdates.start(modContainer.getModInfo().getVersion().toString());
    }

    /**
     * Returns the shared Lattice application context.
     *
     * @return the process-wide Micronaut context
     */
    public static ApplicationContext getContext() {
        return context;
    }

    /**
     * Resolves a bean from the Lattice context.
     *
     * @param beanType the bean type to resolve
     * @param <T> the bean type
     * @return the running bean instance
     * @throws IllegalStateException if the context is not running yet
     */
    public static <T> T getBean(Class<T> beanType) {
        if(!context.isRunning())
            throw new IllegalStateException("Attempted to access Lattice bean before context was running");

        return context.getBean(beanType);
    }

    /**
     * Runs {@code hook} immediately when the context is already running, or once
     * {@link LatticeStartupEvent} is posted otherwise.
     *
     * @param eventBus the mod event bus used before startup completes
     * @param hook the action to run
     */
    public static void afterRunning(IEventBus eventBus, Runnable hook) {
        if(!isRunning()) {
            eventBus.addListener(EventPriority.NORMAL, false, LatticeStartupEvent.class, (ev)->hook.run());
        } else {
            hook.run();
        }
    }

    /**
     * Reports whether the Lattice context has started.
     *
     * @return {@code true} once the context is running
     */
    public static boolean isRunning() {
        return context.isRunning();
    }
}
