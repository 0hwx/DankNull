package p455w0rd.danknull.client.gui;

import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import codechicken.nei.guihook.IContainerTooltipHandler;
import p455w0rd.danknull.inventory.slot.SlotDankNull;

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
