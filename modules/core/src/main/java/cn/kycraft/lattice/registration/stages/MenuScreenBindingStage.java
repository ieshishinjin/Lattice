package cn.kycraft.lattice.registration.stages;

import cn.kycraft.lattice.registration.minecraft.menu.MenuRendererBuilder;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.function.Supplier;

public interface MenuScreenBindingStage {
    public <T extends AbstractContainerMenu, U extends Screen & MenuAccess<T>> void register(MenuType<T> menuType, Supplier<MenuRendererBuilder<T, U>> builder);

    /**
     * Forge 1.20.1 implementation: binds the menu screen directly through {@link MenuScreens#register}.
     */
    @OnlyIn(Dist.CLIENT)
    public static class Instance implements MenuScreenBindingStage {
        public Instance() {
        }

        public <T extends AbstractContainerMenu, U extends Screen & MenuAccess<T>> void register(MenuType<T> menuType, Supplier<MenuRendererBuilder<T, U>> builderSupplier) {
            MenuScreens.register(menuType, builderSupplier.get()::create);
        }
    }
}
