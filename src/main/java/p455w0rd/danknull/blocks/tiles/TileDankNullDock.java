package p455w0rd.danknull.blocks.tiles;

import javax.annotation.Nullable;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

import p455w0rd.danknull.inventory.DankNullHandler;
import p455w0rd.danknull.util.DankUtils;
import p455w0rd.danknull.util.inv.ItemHandlerHelper;
import p455w0rd.danknull.util.inv.ItemStackHandler;

public class TileDankNullDock extends TileEntity implements ISidedInventory {

    private DankNullHandler cachedHandler;
    private ItemStack cachedHandlerStack;

    private final ItemStackHandler inventory = new ItemStackHandler(1) {

        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
    };

    public TileDankNullDock() {}

    public ItemStackHandler getInventory() {
        return inventory;
    }

    private void clearHandlerCache() {
        cachedHandler = null;
        cachedHandlerStack = null;
    }

    @Nullable
    public DankNullHandler getDankHandler() {
        ItemStack dank = getDankNull();
        if (dank == null) {
            clearHandlerCache();
            return null;
        }

        if (cachedHandler == null || cachedHandlerStack != dank) {
            cachedHandler = DankNullHandler.fromStack(worldObj, dank, this);
            cachedHandlerStack = dank;
        }
        cachedHandler.updateSelectedSlot();
        return cachedHandler;
    }

    public ItemStack getDankNull() {
        return inventory.getStackInSlot(0);
    }

    public void setDankNull(ItemStack stack) {
        clearHandlerCache();
        inventory.setStackInSlot(0, stack);
        markDirty();
    }

    public void removeDankNull() {
        clearHandlerCache();
        inventory.setStackInSlot(0, null);
    }

    @Override
    @Nullable
    public Packet getDescriptionPacket() {
        NBTTagCompound nbt = new NBTTagCompound();
        this.writeToNBT(nbt);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, -1, nbt);
    }

    @Override
    public void onDataPacket(final NetworkManager net, final S35PacketUpdateTileEntity pkt) {
        this.readFromNBT(pkt.func_148857_g());
    }

    @Override
    public int getSizeInventory() {
        if (getDankHandler() != null) {
            return getDankHandler().getSlots();
        }
        return 0;
    }

    private int getHiddenAmount(DankNullHandler handler, int slot) {
        ItemStack real = handler.getStackInSlot(slot);
        if (real == null) return 0;
        int keep = handler.getExtractionMode(slot)
            .getNumberToKeep();
        return Math.min(keep, real.stackSize);
    }

    @Override
    public ItemStack getStackInSlot(int slotIn) {
        DankNullHandler handler = getDankHandler();
        if (handler == null) return null;

        ItemStack real = handler.getStackInSlot(slotIn);
        if (real == null) return null;

        int visible = real.stackSize - getHiddenAmount(handler, slotIn);
        if (visible <= 0) return null;

        return ItemHandlerHelper.copyStackWithSize(real, visible);
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        DankNullHandler handler = getDankHandler();
        if (handler == null || worldObj.isRemote) return null;

        ItemStack extracted = handler.extractItem(slot, amount, false);
        if (extracted != null) {
            markDirty();
        }
        return extracted;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int index) {
        return null;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        DankNullHandler handler = getDankHandler();
        if (handler == null || worldObj.isRemote) return;

        ItemStack real = handler.getStackInSlot(slot);
        int hidden = getHiddenAmount(handler, slot);

        if (stack == null || stack.stackSize <= 0) {
            handler
                .setInventorySlotContents(slot, hidden > 0 ? ItemHandlerHelper.copyStackWithSize(real, hidden) : null);
        } else {
            if (real != null && hidden > 0 && !DankUtils.areItemStacksEqualIgnoreSize(real, stack)) {
                return;
            }
            ItemStack toSet = stack.copy();
            toSet.stackSize = (int) Math.min((long) stack.stackSize + hidden, Integer.MAX_VALUE);
            handler.setInventorySlotContents(slot, toSet);
        }
        markDirty();
    }

    @Override
    public String getInventoryName() {
        return "Dock";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        if (getDankHandler() != null) {
            return getDankHandler().getTier()
                .getMaxStackSize();
        }
        return 0;
    }

    @Override
    public void markDirty() {
        super.markDirty();
        if (worldObj != null) {
            worldObj.markBlockRangeForRenderUpdate(
                this.xCoord,
                this.yCoord,
                this.zCoord,
                this.xCoord,
                this.yCoord,
                this.zCoord);
            worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
            worldObj.scheduleBlockUpdateWithPriority(this.xCoord, this.yCoord, this.zCoord, getBlockType(), 0, 0);
        }
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return true;
    }

    @Override
    public void openInventory() {

    }

    @Override
    public void closeInventory() {

    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        if (getDankHandler() != null) {
            return getDankHandler().isItemValid(index, stack);
        }
        return false;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        clearHandlerCache();
        inventory.deserializeNBT(compound.getCompoundTag("Inventory"));
    }

    @Override
    public void writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setTag("Inventory", inventory.serializeNBT());
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        int[] slots = new int[getSizeInventory()];
        for (int i = 0; i < slots.length; i++) {
            slots[i] = i;
        }
        return slots;
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return true;
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        DankNullHandler handler = getDankHandler();
        return handler != null && handler.extractItem(slot, 1, true) != null;
    }
}
