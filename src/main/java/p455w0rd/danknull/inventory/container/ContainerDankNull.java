package p455w0rd.danknull.inventory.container;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import p455w0rd.danknull.inventory.DankNullHandler;
import p455w0rd.danknull.inventory.slot.SlotDankNull;
import p455w0rd.danknull.inventory.slot.SlotDankNullDock;
import p455w0rd.danknull.inventory.slot.SlotLocked;
import p455w0rd.danknull.items.ItemDankNull;
import p455w0rd.danknull.util.DankUtils;
import p455w0rd.danknull.util.inv.ClickType;
import p455w0rd.danknull.util.inv.ItemHandlerHelper;

public abstract class ContainerDankNull extends Container {

    private static final int PLAYER_MAIN_SLOTS = 36;

    protected final EntityPlayer player;

    public ContainerDankNull(final EntityPlayer player) {
        this.player = player;
    }

    protected void init() {
        final InventoryPlayer playerInv = player.inventory;
        final DankNullHandler handler = getHandler();
        int lockedSlot = -1;
        final int numRows = handler.getTier()
            .getNumRows();
        for (int i = 0; i < playerInv.getSizeInventory(); i++) {
            final ItemStack currStack = playerInv.getStackInSlot(i);
            if (ItemStack.areItemStacksEqual(currStack, getDankNullStack())) {
                lockedSlot = i;
            }

        }
        for (int i = 0; i < 9; i++) {
            addSlotToContainer(
                new SlotLocked(playerInv, i, i * 20 + 9 + i, 90 + numRows - 1 + numRows * 20 + 6, lockedSlot == i));
        }
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                int slotIndex = j + i * 9 + 9;
                addSlotToContainer(
                    new SlotLocked(
                        playerInv,
                        slotIndex,
                        j * 20 + 9 + j,
                        149 + numRows - 1 + i - (6 - numRows) * 20 + i * 20,
                        lockedSlot == slotIndex));
            }
        }
        for (int i = 0; i < handler.getTier()
            .getNumRows(); i++) {
            for (int j = 0; j < 9; j++) {
                addSlotToContainer(createDankNullSlot(handler, i, j));
            }
        }
    }

    public abstract DankNullHandler getHandler();

    public abstract ItemStack getDankNullStack();

    public boolean isDock() {
        return false;
    }

    private SlotDankNull createDankNullSlot(final DankNullHandler handler, final int i, final int j) {
        return isDock() ? new SlotDankNullDock(handler, j + i * 9, j * 20 + 9 + j, 19 + i + i * 20)
            : new SlotDankNull(handler, j + i * 9, j * 20 + 9 + j, 19 + i + i * 20);
    }

    @Override
    public boolean canInteractWith(final EntityPlayer player) {
        return getHandler() != null;
    }

    @Override
    public Slot getSlot(final int slotId) {
        if (slotId < inventorySlots.size() && slotId >= 0) {
            return inventorySlots.get(slotId);
        }
        return null;
    }

    @Override
    public ItemStack slotClick(final int index, final int dragType, final int click, final EntityPlayer player) {
        ClickType clickType = ClickType.fromNumber(click);
        final Slot slot = getSlot(index);

        if (clickType == ClickType.QUICK_MOVE) {
            if (dragType == 3) {
                return transferAllOfItem(player, index);
            }
            return transferStackInSlot(player, index, dragType == 2);
        }

        if (clickType == ClickType.QUICK_CRAFT) {

            return super.slotClick(index, dragType, click, player);
        }

        if (slot instanceof SlotDankNull) {
            InventoryPlayer inventoryPlayer = player.inventory;
            ItemStack heldStack = inventoryPlayer.getItemStack();
            ItemStack slotStack = slot.getStack();

            if (ItemDankNull.isDankNull(heldStack)) return null;

            if (click == 0) {
                if (heldStack != null) {
                    ItemStack toAdd = heldStack.copy();
                    if (dragType == 1) toAdd.stackSize = 1;

                    ItemStack leftover = addStack(toAdd);

                    if (dragType == 0) {
                        inventoryPlayer.setItemStack(leftover);
                    } else if (dragType == 1) {
                        if (leftover == null) {
                            heldStack.stackSize--;
                        }
                        inventoryPlayer.setItemStack(heldStack.stackSize <= 0 ? null : heldStack);
                    }
                    this.detectAndSendChanges();
                    return null;
                } else if (slotStack != null) {
                    int amount = Math.min(slotStack.stackSize, slotStack.getMaxStackSize());
                    if (dragType == 1) amount = Math.max(1, amount / 2);

                    ItemStack extracted = slot.decrStackSize(amount);
                    inventoryPlayer.setItemStack(extracted);
                    this.detectAndSendChanges();
                    return null;
                }
            }
        }

        return super.slotClick(index, dragType, click, player);

    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        return transferStackInSlot(playerIn, index, false);
    }

    private ItemStack transferStackInSlot(EntityPlayer playerIn, int index, boolean moveAll) {
        if (index < 0 || index >= this.inventorySlots.size()) return null;

        Slot slot = this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;

        ItemStack stack = slot.getStack();
        if (stack == null) return null;
        ItemStack original = stack.copy();
        DankNullHandler handler = getHandler();

        if (!(slot instanceof SlotDankNull)) {
            int originalSize = stack.stackSize;
            ItemStack remainder = transferToDankNull(stack);
            if (remainder != null && remainder.stackSize == originalSize) return null;
            slot.putStack(remainder != null && remainder.stackSize > 0 ? remainder : null);
        } else {
            int amount = moveAll ? stack.stackSize : Math.min(64, stack.stackSize);
            if (moveToPlayer(playerIn, handler, slot.getSlotIndex(), amount) <= 0) return null;
        }

        handler.onContentsChanged(-1);
        handler.updateSelectedSlot();
        slot.onSlotChanged();
        detectAndSendChanges();
        return original;
    }

    private ItemStack transferAllOfItem(EntityPlayer playerIn, int index) {
        if (index < 0 || index >= this.inventorySlots.size()) return null;

        Slot clicked = this.inventorySlots.get(index);
        if (!(clicked instanceof SlotDankNull) || !clicked.getHasStack()) return null;

        ItemStack reference = clicked.getStack()
            .copy();
        DankNullHandler handler = getHandler();
        boolean movedAny = false;

        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack inSlot = handler.getStackInSlot(i);
            if (inSlot == null || !DankUtils.areItemStacksEqualIgnoreSize(inSlot, reference)) continue;
            if (moveToPlayer(playerIn, handler, i, inSlot.stackSize) > 0) {
                movedAny = true;
            }
        }

        if (movedAny) {
            handler.onContentsChanged(-1);
            handler.updateSelectedSlot();
            detectAndSendChanges();
        }
        return null;
    }

    private int moveToPlayer(EntityPlayer playerIn, DankNullHandler handler, int slotIndex, int amount) {
        ItemStack inSlot = handler.getStackInSlot(slotIndex);
        if (inSlot == null) return 0;

        int toMove = Math.min(amount, getPlayerCapacity(playerIn, inSlot));
        if (toMove <= 0) return 0;

        ItemStack extracted = handler.extractItem(slotIndex, toMove, false);
        if (extracted == null || extracted.stackSize <= 0) return 0;

        int moved = extracted.stackSize;
        ItemStack remainder = insertIntoPlayerInventory(playerIn, extracted);
        if (remainder != null) {
            moved -= remainder.stackSize;
            ItemStack leftover = handler.insertItem(slotIndex, remainder, false);
            if (leftover != null && !playerIn.worldObj.isRemote) {
                EntityItem entityItem = new EntityItem(
                    playerIn.worldObj,
                    playerIn.posX,
                    playerIn.posY + 0.5D,
                    playerIn.posZ,
                    leftover);
                entityItem.delayBeforeCanPickup = 40;
                playerIn.worldObj.spawnEntityInWorld(entityItem);
            }
        }
        return moved;
    }

    private int getPlayerMainSlotCount(EntityPlayer playerIn) {
        return Math.min(PLAYER_MAIN_SLOTS, playerIn.inventory.mainInventory.length);
    }

    private int getPlayerCapacity(EntityPlayer playerIn, ItemStack stack) {
        int limit = Math.min(playerIn.inventory.getInventoryStackLimit(), stack.getMaxStackSize());
        int total = 0;
        ItemStack[] main = playerIn.inventory.mainInventory;
        int slotCount = getPlayerMainSlotCount(playerIn);
        for (int i = 0; i < slotCount; i++) {
            ItemStack existing = main[i];
            if (existing == null) {
                total += limit;
            } else if (ItemHandlerHelper.canItemStacksStack(existing, stack)) {
                total += Math.max(0, limit - existing.stackSize);
            }
        }
        return total;
    }

    private ItemStack insertIntoPlayerInventory(EntityPlayer playerIn, ItemStack stack) {
        ItemStack remaining = stack.copy();
        ItemStack[] main = playerIn.inventory.mainInventory;
        int slotCount = getPlayerMainSlotCount(playerIn);
        int limit = Math.min(playerIn.inventory.getInventoryStackLimit(), remaining.getMaxStackSize());

        for (int i = 0; i < slotCount && remaining.stackSize > 0; i++) {
            ItemStack existing = main[i];
            if (existing != null && ItemHandlerHelper.canItemStacksStack(existing, remaining)) {
                int space = limit - existing.stackSize;
                if (space > 0) {
                    int moved = Math.min(space, remaining.stackSize);
                    existing.stackSize += moved;
                    remaining.stackSize -= moved;
                }
            }
        }

        for (int i = 0; i < slotCount && remaining.stackSize > 0; i++) {
            if (main[i] == null) {
                int moved = Math.min(limit, remaining.stackSize);
                main[i] = ItemHandlerHelper.copyStackWithSize(remaining, moved);
                remaining.stackSize -= moved;
            }
        }

        playerIn.inventory.markDirty();
        return remaining.stackSize > 0 ? remaining : null;
    }

    protected ItemStack transferToDankNull(ItemStack stackToInsert) {
        DankNullHandler handler = getHandler();

        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack inSlot = handler.getStackInSlot(i);
            if (inSlot != null && ItemHandlerHelper.canItemStacksStack(stackToInsert, inSlot)) {
                int limit = handler.getSlotLimit(i);
                int canAdd = limit - inSlot.stackSize;

                if (canAdd > 0) {
                    int toAdd = Math.min(stackToInsert.stackSize, canAdd);
                    inSlot.stackSize += toAdd;
                    stackToInsert.stackSize -= toAdd;
                }
            }
            if (stackToInsert.stackSize <= 0) return null;
        }

        for (int i = 0; i < handler.getSlots(); i++) {
            if (handler.getStackInSlot(i) == null && handler.isItemValid(i, stackToInsert)) {
                int limit = handler.getSlotLimit(i);
                if (stackToInsert.stackSize > limit) {
                    handler.setStackInSlot(i, stackToInsert.splitStack(limit));
                } else {
                    handler.setStackInSlot(i, stackToInsert);
                    return null;
                }
            }
        }
        return stackToInsert;
    }

    private ItemStack addStack(final ItemStack stack) {
        if (stack == null) return null;
        ItemStack leftover = stack.copy();
        DankNullHandler handler = getHandler();

        for (int i = 0; i < handler.getSlots(); i++) {
            if (handler.isItemValid(i, leftover)) {
                leftover = handler.insertItem(i, leftover, false);
                if (leftover == null) break;
            }
        }

        if (leftover != null) {
            for (int i = 0; i < handler.getSlots(); i++) {
                if (handler.getStackInSlot(i) == null && handler.isItemValid(i, leftover)) {
                    handler.setStackInSlot(i, leftover);
                    leftover = null;
                    break;
                }
            }
        }

        handler.updateSelectedSlot();

        return leftover;
    }
}
