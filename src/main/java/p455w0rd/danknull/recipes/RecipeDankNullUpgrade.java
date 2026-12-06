package p455w0rd.danknull.recipes;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.ShapedOreRecipe;

import p455w0rd.danknull.inventory.DankNullHandler;
import p455w0rd.danknull.items.ItemDankNull;

public class RecipeDankNullUpgrade extends ShapedOreRecipe {

    public RecipeDankNullUpgrade(ItemStack output, Object... recipe) {
        super(output, recipe);
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        ItemStack oldDank = null;

        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack slotStack = inv.getStackInSlot(i);
            if (slotStack != null && ItemDankNull.isDankNull(slotStack)) {
                oldDank = slotStack;
                break;
            }
        }

        ItemStack result = super.getCraftingResult(inv);

        if (oldDank != null && result != null && oldDank.hasTagCompound()) {

            NBTTagCompound nbt = (NBTTagCompound) oldDank.getTagCompound()
                .copy();

            if (result.getItem() instanceof ItemDankNull dankNull) {
                int newSize = dankNull.getTier()
                    .getSlots();
                if (nbt.hasKey(DankNullHandler.NBT.DANKNULL_CAP)) {
                    {
                        nbt.getCompoundTag(DankNullHandler.NBT.DANKNULL_CAP)
                            .setInteger("Size", newSize);
                    }
                }
            }
            result.setTagCompound(nbt);
        }
        return result;
    }
}
