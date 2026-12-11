package p455w0rd.danknull.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import p455w0rd.danknull.api.DankNullItemModes.ItemExtractionMode;

public class DankNullHandlerTest {

    private DankNullHandler dankNull;
    private ItemStack dummyDank;
    private World mockWorld;

    @BeforeEach
    public void setup() {
        mockWorld = Mockito.mock(World.class);
        mockWorld.isRemote = false;

        dummyDank = new ItemStack(new Item(), 1);

        dankNull = new DankNullHandler(mockWorld, dummyDank, null);
    }

    @Test
    public void testInsertionAndExtraction() {
        ItemStack stack = new ItemStack(new Item(), 64);

        dankNull.setExtractionMode(0, ItemExtractionMode.KEEP_NONE);

        ItemStack remainder = dankNull.insertItem(0, stack.copy(), false);
        assertNull(remainder, "Stack should be fully inserted");

        assertEquals(64, dankNull.getStackInSlot(0).stackSize);

        ItemStack extracted = dankNull.extractItem(0, 32, false);
        assertNotNull(extracted);
        assertEquals(32, extracted.stackSize);
        assertEquals(32, dankNull.getStackInSlot(0).stackSize);
    }

    @Test
    public void testKeepModeExtraction() {
        ItemStack stack = new ItemStack(new Item(), 64);

        dankNull.setExtractionMode(0, ItemExtractionMode.KEEP_16);
        dankNull.insertItem(0, stack, false);

        ItemStack extracted = dankNull.extractItem(0, 64, false);

        assertNotNull(extracted);
        assertEquals(48, extracted.stackSize);
        assertEquals(16, dankNull.getStackInSlot(0).stackSize);
    }

    @Test
    public void testKeep1WithSingleItemExtractsNothing() {
        dankNull.setExtractionMode(0, ItemExtractionMode.KEEP_1);
        dankNull.insertItem(0, new ItemStack(new Item(), 1), false);

        assertNull(dankNull.extractItem(0, 1, false), "Keep 1 with 1 item must extract nothing");
        assertNull(dankNull.extractItem(0, 1, true), "Simulated extract must also return null");
        assertEquals(1, dankNull.getStackInSlot(0).stackSize);
    }

    @Test
    public void testStackBelowKeepThresholdDoesNotGrow() {
        dankNull.setExtractionMode(0, ItemExtractionMode.KEEP_16);
        dankNull.insertItem(0, new ItemStack(new Item(), 1), false);

        assertNull(dankNull.extractItem(0, 64, false));
        assertEquals(1, dankNull.getStackInSlot(0).stackSize, "Stack must stay at 1, not grow");
    }

    @Test
    public void testKeepAllNeverExtracts() {
        dankNull.setExtractionMode(0, ItemExtractionMode.KEEP_ALL);
        dankNull.insertItem(0, new ItemStack(new Item(), 64), false);

        assertNull(dankNull.extractItem(0, 64, false));
        assertEquals(64, dankNull.getStackInSlot(0).stackSize);
    }
}
