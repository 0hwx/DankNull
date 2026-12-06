package p455w0rd.danknull.inventory.slot;

import javax.annotation.Nonnull;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import p455w0rd.danknull.inventory.DankNullHandler;
import p455w0rd.danknull.util.inv.IItemHandler;

public class SlotDankNullDock extends SlotDankNull {

    private final int cachedIndex;

    public SlotDankNullDock(final IItemHandler handler, final int index, final int x, final int y) {
        super(handler, index, x, y);
        cachedIndex = index;
    }

    @Override
    @Nonnull
    public ItemStack getStack() {
        return getDankNullHandler().getStackInSlot(cachedIndex);
    }

    public DankNullHandler getDankNullHandler() {
        return (DankNullHandler) getItemHandler();
    }

    @Override
    public void putStack(@Nonnull final ItemStack stack) {
        getDankNullHandler().setStackInSlot(cachedIndex, stack);
        onSlotChanged();
    }

    @Override
    public int getItemStackLimit(@Nonnull final ItemStack stack) {
        final ItemStack maxAdd = stack.copy();
        final int maxInput = stack.getMaxStackSize();
        maxAdd.stackSize = (maxInput);
        final ItemStack currentStack = getDankNullHandler().getStackInSlot(cachedIndex);
        getDankNullHandler().setStackInSlot(cachedIndex, null);
        final ItemStack remainder = getDankNullHandler().insertItem(cachedIndex, maxAdd, true);
        getDankNullHandler().setStackInSlot(cachedIndex, currentStack);
        return maxInput - remainder.stackSize;
    }

    @Override
    public boolean canTakeStack(final EntityPlayer playerIn) {
        return getDankNullHandler().extractItemIngoreExtractionMode(cachedIndex, 1, true) != null;
    }

    @Override
    @Nonnull
    public ItemStack decrStackSize(final int amount) {
        return getDankNullHandler().extractItemIngoreExtractionMode(cachedIndex, amount, false);
    }

}
