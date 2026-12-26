package cn.kycraft.lattice.core.saved;

import net.minecraftforge.eventbus.api.EventPriority;


import cn.kycraft.lattice.compat.network.ByteBufCodecs;
import cn.kycraft.lattice.compat.component.DataComponentRegistry;
import io.micronaut.context.annotation.Context;
import jakarta.inject.Named;
import net.minecraftforge.eventbus.api.IEventBus;
import cn.kycraft.lattice.compat.network.RegisterPayloadHandlersEvent;
import cn.kycraft.lattice.LatticeApplication;
import cn.kycraft.lattice.registration.minecraft.data_component.DataComponentReg;
import net.minecraft.core.UUIDUtil;

import java.util.UUID;

@Context()
public class SavedSystem {
    public SavedSystem(@Named("modEventBus") IEventBus events) {
        events.addListener(EventPriority.NORMAL, false, RegisterPayloadHandlersEvent.class, ExternalNbtView::register);
    }

    public static DataComponentReg<UUID> ITEM_SAVE_ID = new DataComponentReg<UUID>("item_external_id",
            (builder)->builder.persistent(UUIDUtil.CODEC).networkSynchronized(ByteBufCodecs.UUID)
    ).setParent(LatticeApplication.REGISTRY);
}
