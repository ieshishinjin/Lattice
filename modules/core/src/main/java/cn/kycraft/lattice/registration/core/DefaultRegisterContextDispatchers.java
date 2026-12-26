package cn.kycraft.lattice.registration.core;

import io.micronaut.context.annotation.Context;
import jakarta.annotation.PostConstruct;
import jakarta.inject.Inject;
import cn.kycraft.lattice.registration.CreativeTabContentRegistration;
import cn.kycraft.lattice.registration.stages.CapabilityRegistration;
import cn.kycraft.lattice.registration.stages.PayloadRegistrationStage;
import cn.kycraft.lattice.registration.stages.RegisterStageContext;
import cn.kycraft.lattice.registration.stages.RegistrationStage;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import cn.kycraft.lattice.compat.network.RegisterPayloadHandlersEvent;
import net.minecraftforge.registries.NewRegistryEvent;
import net.minecraftforge.registries.RegisterEvent;

@Context
public class DefaultRegisterContextDispatchers {
    @Inject() RegisterContextRegistry registry;

    @PostConstruct
    public void init() {
        registry.register(RegisterContextRegistry.Side.COMMON, (registry, modEventBus)->{

            modEventBus.addListener(EventPriority.HIGHEST, false, RegisterEvent.class, (event)->{
                this.registry.dispatch(RegisterContextRegistry.Side.COMMON, registry, new RegisterContext<>(
                        RegistrationStage.REGISTER_EVENT,
                        new RegisterStageContext(event)
                ));
            });

            modEventBus.addListener(EventPriority.NORMAL, false, RegisterPayloadHandlersEvent.class, (event)->{
                this.registry.dispatch(RegisterContextRegistry.Side.COMMON, registry, new RegisterContext<>(
                        RegistrationStage.PAYLOAD_REGISTRATION,
                        new PayloadRegistrationStage(event::registrar)
                ));
            });

            modEventBus.addListener(EventPriority.NORMAL, false, RegisterCapabilitiesEvent.class, (event)->{
                this.registry.dispatch(RegisterContextRegistry.Side.COMMON, registry, new RegisterContext<CapabilityRegistration>(
                        RegistrationStage.REGISTER_CAPABILITIES,
                        new CapabilityRegistration(event)
                ));
            });


            modEventBus.addListener(EventPriority.NORMAL, false, BuildCreativeModeTabContentsEvent.class, (event)->{
                this.registry.dispatch(RegisterContextRegistry.Side.COMMON, registry, new RegisterContext<>(
                        RegistrationStage.CREATIVE_TAB_CONTENT_REGISTRATION,
                        new CreativeTabContentRegistration(event.getTabKey(), event.getTab(), event)
                ));
            });

            modEventBus.addListener(EventPriority.NORMAL, false, NewRegistryEvent.class,
                    s->this.registry.dispatch(RegisterContextRegistry.Side.COMMON, registry,
                            new RegisterContext<>(RegistrationStage.NEW_REGISTRY, s))
            );
        });
    }
}
