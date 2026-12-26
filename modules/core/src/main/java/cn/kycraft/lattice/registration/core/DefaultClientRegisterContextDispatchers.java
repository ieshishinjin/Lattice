package cn.kycraft.lattice.registration.core;

import net.minecraftforge.eventbus.api.EventPriority;

import io.micronaut.context.annotation.Context;
import jakarta.annotation.PostConstruct;
import jakarta.inject.Inject;
import cn.kycraft.lattice.inject.class_loader.BeanOnlyIn;
import cn.kycraft.lattice.registration.stages.BakingCompleteStage;
import cn.kycraft.lattice.registration.stages.FluidClientExtensionsStage;
import cn.kycraft.lattice.registration.stages.MenuScreenBindingStage;
import cn.kycraft.lattice.registration.stages.RegistrationStage;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Context
@BeanOnlyIn.Client()
public class DefaultClientRegisterContextDispatchers {
    @Inject() RegisterContextRegistry contextRegistry;


    @PostConstruct
    public void init() {
        contextRegistry.register(RegisterContextRegistry.Side.CLIENT, (registry, modEventBus)->{
            // Forge 1.20.1 has no RegisterMenuScreensEvent / RegisterClientExtensionsEvent.
            // Both stages are dispatched once during client setup: menu screens bind through
            // MenuScreens.register and fluid extensions are stored for FluidType#initializeClient.
            modEventBus.addListener(EventPriority.NORMAL, false, FMLClientSetupEvent.class, (event)->{
                contextRegistry.dispatch(RegisterContextRegistry.Side.CLIENT, registry, new RegisterContext<>(
                        RegistrationStage.MENU_SCREEN_BINDING,
                        new MenuScreenBindingStage.Instance()
                ));
                registry.dispatchRegister(new RegisterContext<>(
                        RegistrationStage.REGISTER_CLIENT_EXTENSIONS,
                        new FluidClientExtensionsStage()
                ));
            });

            modEventBus.addListener(EventPriority.NORMAL, false, ModelEvent.BakingCompleted.class, (event)->{
                contextRegistry.dispatch(RegisterContextRegistry.Side.CLIENT, registry, new RegisterContext<>(
                        RegistrationStage.BAKING_COMPLETE,
                        new BakingCompleteStage()
                ));
            });
        });
    }
}
