package p455w0rd.danknull.util.inv;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

public interface IItemHandler {

    int getSlots();

    @Nullable
    ItemStack getStackInSlot(int slot);

    @Nullable
    ItemStack insertItem(int slot, @Nullable ItemStack stack, boolean simulate);

    @Nullable
    ItemStack extractItem(int slot, int amount, boolean simulate);

    int getSlotLimit(int slot);

    default boolean isItemValid(int slot, @Nullable ItemStack stack) {
        return true;
    }

    @SuppressWarnings("unused")
    default List<ItemStack> getStacks() {
        List<ItemStack> ret = new ArrayList<>();
        for (int i = 0; i < getSlots(); i++) {
            ret.add(getStackInSlot(i));
        }
        return ret;
    }

    default boolean isSlotFromInventory(int index, IInventory inventory, int invIndex) {
        return false;
    }
}
