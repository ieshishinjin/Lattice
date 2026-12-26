package cn.kycraft.lattice.content.document;

import cn.kycraft.lattice.compat.component.ItemComponents;
import cn.kycraft.lattice.core.rendering.ISpecialRenderingItem;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Optional;

import static cn.kycraft.lattice.content.document.DocumentComponentRegistries.DOCUMENT_COMPONENT;

public class DocumentItem extends Item implements ISpecialRenderingItem {

    public DocumentItem(Properties properties) {
        super(properties);
        ItemComponents.setProperty(properties, DOCUMENT_COMPONENT.getEntry(), new HashMap<>());
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        ItemComponents.set(stack, DOCUMENT_COMPONENT.getEntry(), new HashMap<>());
        return stack;
    }

    @Override
    public int getRenderPriority(ItemStack mainHandItem, LocalPlayer player, InteractionHand interactionHand) {
        return 2;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return (ItemComponents.has(stack, DOCUMENT_COMPONENT::getEntry) && Optional.ofNullable(ItemComponents.get(stack, DOCUMENT_COMPONENT::getEntry)).filter(java.util.Map::isEmpty).isEmpty()) ? 1 : getMaxStackSize();
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    public boolean canComponentStore(ItemStack stack, DocumentComponentType<?> holder) {
        return true;
    }

    public static boolean isEmptyLike(ItemStack stack) {
        if(stack.isEmpty() || !(stack.getItem() instanceof DocumentItem documentItem)) {
            return false;
        }
        return (ItemComponents.has(stack, DOCUMENT_COMPONENT::getEntry) && Optional.ofNullable(ItemComponents.get(stack, DOCUMENT_COMPONENT::getEntry)).filter(java.util.Map::isEmpty).isPresent());
    }
}
