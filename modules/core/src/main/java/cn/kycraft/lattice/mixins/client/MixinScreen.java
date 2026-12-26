package cn.kycraft.lattice.mixins.client;

import cn.kycraft.lattice.core.rendering.IBlurControl;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Screen.class)
public abstract class MixinScreen implements IBlurControl {

    private boolean ksgBlurEnabled = true;

    @Unique
    public boolean ksgB$isBlurEnabled() {
        return ksgBlurEnabled;
    }

    @Unique
    public void ksg$SetBlurEnabled(boolean ksgBlurEnabled) {
        this.ksgBlurEnabled = ksgBlurEnabled;
    }

    @Unique
    public Screen ksg$GetSelf() {
        return (Screen)(Object)this;
    }
}
