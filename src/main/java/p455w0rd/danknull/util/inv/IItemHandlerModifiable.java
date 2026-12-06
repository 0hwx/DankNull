package p455w0rd.danknull.util.inv;

import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

public interface IItemHandlerModifiable extends IItemHandler {

    void setStackInSlot(int slot, @Nullable ItemStack stack);
}
