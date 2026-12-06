package p455w0rd.danknull.client.gui;

import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import codechicken.nei.guihook.IContainerTooltipHandler;
import p455w0rd.danknull.inventory.slot.SlotDankNull;

/**
 * Adds the dank/null specific lines to the tooltip NEI is already building. This handler never draws anything itself,
 * so other tooltip handlers (like Waila's mod name line) can not cause a second tooltip to be drawn on top of ours.
 */
public class NEITooltipHandler implements IContainerTooltipHandler {

    @Override
    public List<String> handleTooltip(GuiContainer gui, int mousex, int mousey, List<String> currenttip) {
        return currenttip;
    }

    @Override
    public List<String> handleItemDisplayName(GuiContainer gui, ItemStack itemstack, List<String> currenttip) {
        return currenttip;
    }

    @Override
    public List<String> handleItemTooltip(GuiContainer gui, ItemStack itemstack, int mousex, int mousey,
        List<String> currenttip) {
        if (itemstack != null && gui instanceof GuiDankNull guiDankNull) {
            Slot s = guiDankNull.getSlotAtPosition(mousex, mousey);
            if (s instanceof SlotDankNull && s.getHasStack()) {
                guiDankNull.appendDankNullLines(currenttip, s, itemstack);
            }
        }
        return currenttip;
    }
}
