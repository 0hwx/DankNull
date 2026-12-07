package p455w0rd.danknull.init;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;

import com.google.common.collect.ImmutableList;

import cpw.mods.fml.client.event.ConfigChangedEvent;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import p455w0rd.danknull.DankNull;
import p455w0rd.danknull.client.KeyBindings;
import p455w0rd.danknull.client.render.HUDRenderer;
import p455w0rd.danknull.inventory.DankNullHandler;
import p455w0rd.danknull.items.ItemDankNull;
import p455w0rd.danknull.network.NetworkHandler;
import p455w0rd.danknull.network.packet.CChangeMode;
import p455w0rd.danknull.network.packet.COpenGui;
import p455w0rd.danknull.util.DankUtils;

public class ModEvents {

    @SubscribeEvent
    public void onItemPickUp(final EntityItemPickupEvent event) {
        final EntityPlayer player = event.entityPlayer;
        final ItemStack entityStack = event.item.getEntityItem();
        if (entityStack == null || !(player instanceof EntityPlayerMP)) {
            return;
        }

        if (event.item.getEntityData()
            .hasKey("PreventRemoteMovement")) {
            return;
        }
        final ImmutableList<ItemStack> dankNulls = getDankNullForStack(player, entityStack);
        if (dankNulls.isEmpty()) {
            return;
        }

        final int originalSize = entityStack.stackSize;
        ItemStack remaining = entityStack;
        boolean someInteraction = false;
        boolean voidOverflow = false;

        for (ItemStack dankStack : dankNulls) {
            if (remaining == null) {
                break;
            }
            DankNullHandler handler = DankNullHandler.fromStack(player.worldObj, dankStack);
            if (handler == null) {
                continue;
            }
            ImmutableList<Integer> positions = handler.findItemStacks(entityStack);
            if (positions.isEmpty()) {
                continue;
            }
            someInteraction = true;
            if (handler.isVoidOverflow()) {
                voidOverflow = true;
            }
            for (int position : positions) {
                if (remaining == null) {
                    break;
                }
                remaining = handler.insertItem(position, remaining, false);
            }
        }

        if (!someInteraction) {
            return;
        }

        if (remaining != null && voidOverflow) {
            remaining = null;
        }

        if (remaining == null) {
            entityStack.stackSize = 0;
            event.setResult(Event.Result.ALLOW);
        } else if (remaining.stackSize < originalSize) {
            entityStack.stackSize = remaining.stackSize;
        }
    }

    private static ImmutableList<ItemStack> getDankNullForStack(final EntityPlayer player, final ItemStack stack) {
        final List<ItemStack> dankNulls = DankUtils.getDankNullsForPlayer(player);

        ImmutableList.Builder<ItemStack> validDankNulls = ImmutableList.builder();

        for (ItemStack itemStack : dankNulls) {
            if (itemStack != null && itemStack.getItem() instanceof ItemDankNull) {

                if (DankUtils.canDankNullAcceptItem(itemStack, stack)) {
                    validDankNulls.add(itemStack);
                }
            }
        }
        return validDankNulls.build();
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onKeyInput(final InputEvent.KeyInputEvent event) {

        if (Minecraft.getMinecraft().currentScreen != null) {
            return;
        }
        if (KeyBindings.toggleHUDOverlay.getIsKeyPressed()) {
            HUDRenderer.toggleHUD();
        }

        final EntityPlayer player = Minecraft.getMinecraft().thePlayer;

        if (KeyBindings.openDankNull.isPressed()) {
            final List<ItemStack> dankNulls = DankUtils.getDankNullsForPlayer(player);

            if (!dankNulls.isEmpty()) {

                int x = (int) Math.floor(player.posX);
                int y = (int) Math.floor(player.posY);
                int z = (int) Math.floor(player.posZ);
                NetworkHandler.sendToServer(new COpenGui(ModGuiHandler.GUIType.DANKNULL, x, y, z));
            }
        }

        if (KeyBindings.nextItem.isPressed() || KeyBindings.previousItem.isPressed()) {
            ItemStack held = player.getHeldItem();
            if (held != null && held.getItem() instanceof ItemDankNull) {
                DankNullHandler handler = DankNullHandler.fromStack(player.worldObj, held);
                handler.cycleSelected(KeyBindings.nextItem.getIsKeyPressed());
                NetworkHandler
                    .sendToServer(new CChangeMode(CChangeMode.ChangeType.SELECTED, handler.getSelected(), false));
            }
        }
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMouseEvent(final MouseEvent event) {
        if (event.dwheel == 0 && event.button == -1) return;

        final Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        ItemStack heldStack = mc.thePlayer.getHeldItem();
        if (heldStack == null || !(heldStack.getItem() instanceof ItemDankNull)) return;

        if (handleMiddleClickPick(mc, event, heldStack)) return;

        handleMouseCycling(mc, event, heldStack);
    }

    @SideOnly(Side.CLIENT)
    private void handleMouseCycling(Minecraft mc, MouseEvent event, ItemStack heldStack) {
        boolean isScroll = event.dwheel != 0 && mc.thePlayer.isSneaking();
        boolean isKeyCycle = event.dwheel == 0 && KeyBindings.isAnyModKeybindPressed();

        if (!isScroll && !isKeyCycle) return;

        DankNullHandler handler = DankNullHandler.fromStack(mc.theWorld, heldStack);
        if (handler.stackCount() <= 1) return;

        boolean forward = false;
        boolean shouldCycle = false;

        if (isScroll) {
            forward = event.dwheel < 0;
            shouldCycle = true;
        } else {
            if (KeyBindings.nextItem.getIsKeyPressed()) {
                forward = true;
                shouldCycle = true;
            } else if (KeyBindings.previousItem.getIsKeyPressed()) {
                forward = false;
                shouldCycle = true;
            }
        }

        if (shouldCycle) {
            handler.cycleSelected(forward);
            NetworkHandler.sendToServer(new CChangeMode(CChangeMode.ChangeType.SELECTED, handler.getSelected(), false));
            event.setCanceled(true);
        }
    }

    @SideOnly(Side.CLIENT)
    private boolean handleMiddleClickPick(Minecraft mc, MouseEvent event, ItemStack heldStack) {
        if (event.button != 2 || !event.buttonstate) return false;

        final MovingObjectPosition target = mc.objectMouseOver;
        if (target == null || target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return false;

        World world = mc.theWorld;
        if (world.isAirBlock(target.blockX, target.blockY, target.blockZ)) return false;

        Block block = world.getBlock(target.blockX, target.blockY, target.blockZ);
        ItemStack stackToSelect = block
            .getPickBlock(target, world, target.blockX, target.blockY, target.blockZ, mc.thePlayer);

        if (stackToSelect != null) {
            DankNullHandler handler = DankNullHandler.fromStack(world, heldStack);
            int newIndex = handler.findItemStack(stackToSelect);

            if (newIndex != -1) {
                handler.setSelected(newIndex);
                NetworkHandler.sendToServer(new CChangeMode(CChangeMode.ChangeType.SELECTED, newIndex, false));
                event.setCanceled(true);
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onPostRenderOverlay(final RenderGameOverlayEvent.Post event) {
        if (event.type == ElementType.HOTBAR) {
            final Minecraft mc = Minecraft.getMinecraft();
            HUDRenderer.renderHUD(mc, new ScaledResolution(mc, mc.displayWidth, mc.displayHeight));
        }
    }

    @SubscribeEvent
    @SideOnly(Side.SERVER)
    public void onPlayerLoggedIn(final PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            ModConfig.sendConfigsToClient((EntityPlayerMP) event.player);
        }
    }

    @SubscribeEvent
    public void onConfigChange(final ConfigChangedEvent.OnConfigChangedEvent event) {
        if (event.modID.equals(DankNull.MODID)) {
            ModConfig.sync();
        }
    }
}
