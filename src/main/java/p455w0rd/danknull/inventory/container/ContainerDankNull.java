package p455w0rd.danknull.inventory.container;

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
import p455w0rd.danknull.util.inv.ClickType;
import p455w0rd.danknull.util.inv.ItemHandlerHelper;

/**
 * @author BrockWS
 */
public abstract class ContainerDankNull extends Container {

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
            // dragType 2 is sent by GuiDankNull for Ctrl+Shift+Click (move the full stored stack).
            // Ordinary Shift+Click is deliberately capped to one vanilla stack (64).
            return transferStackInSlot(player, index, dragType == 2);
        }

        if (clickType == ClickType.QUICK_CRAFT) {
            // This allows the vanilla drag-distribute logic to run
            // but it will respect your SlotDankNull#getSlotStackLimit and isItemValid overrides.
            return super.slotClick(index, dragType, click, player);
        }

        if (slot instanceof SlotDankNull) {
            InventoryPlayer inventoryPlayer = player.inventory;
            ItemStack heldStack = inventoryPlayer.getItemStack();
            ItemStack slotStack = slot.getStack();

            // Prevent putting a Dank/Null inside another Dank/Null
            if (ItemDankNull.isDankNull(heldStack)) return null;

            if (click == 0) { // PICKUP (Standard Click)
                if (heldStack != null) { // Insert into Dank/Null
                    ItemStack toAdd = heldStack.copy();
                    if (dragType == 1) toAdd.stackSize = 1;

                    ItemStack leftover = addStack(toAdd);

                    if (dragType == 0) {
                        inventoryPlayer.setItemStack(leftover); // Returns null or leftover
                    } else if (dragType == 1) {
                        if (leftover == null) {
                            heldStack.stackSize--;
                        }
                        inventoryPlayer.setItemStack(heldStack.stackSize <= 0 ? null : heldStack);
                    }
                    this.detectAndSendChanges();
                    return null;
                } else if (slotStack != null) { // Take out of Dank/Null
                    int amount = Math.min(slotStack.stackSize, slotStack.getMaxStackSize());
                    if (dragType == 1) amount = Math.max(1, amount / 2);

                    ItemStack extracted = slot.decrStackSize(amount);
                    inventoryPlayer.setItemStack(extracted);
                    this.detectAndSendChanges();
                    return null;
                }
            }
        }

        // Fallback to vanilla for player inventory slots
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
            // Never extract more than the requested transfer amount. In particular, a normal
            // Shift+Click must not drain a Dank's entire virtual stack into the player inventory.
            int amount = moveAll ? stack.stackSize : Math.min(64, stack.stackSize);
            ItemStack toMove = slot.decrStackSize(amount);
            if (toMove == null || toMove.stackSize <= 0) return null;

            boolean moved = this.mergeItemStack(toMove, 0, 36, true);
            int remainder = toMove.stackSize;

            // mergeItemStack mutates toMove to the amount that did not fit. Restore that exact
            // remainder to the source slot instead of silently discarding it.
            if (remainder > 0) {
                ItemStack restored = handler.insertItem(slot.getSlotIndex(), toMove, false);
                if (restored != null && restored.stackSize > 0) {
                    // Defensive fallback: preserve any unexpected remainder alongside the
                    // stack already left in the source slot. Never overwrite/void either part.
                    ItemStack stillStored = handler.getStackInSlot(slot.getSlotIndex());
                    if (stillStored != null && ItemHandlerHelper.canItemStacksStack(stillStored, restored)) {
                        stillStored.stackSize += restored.stackSize;
                        handler.setStackInSlot(slot.getSlotIndex(), stillStored);
                    } else if (stillStored == null) {
                        handler.setStackInSlot(slot.getSlotIndex(), restored);
                    }
                }
            }

            if (!moved) {
                // Nothing could be inserted into the player inventory. The extraction was
                // already reversed above, so report no transfer.
                return null;
            }
        }

        handler.onContentsChanged(-1);
        handler.updateSelectedSlot();
        slot.onSlotChanged();
        detectAndSendChanges();
        return original;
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
