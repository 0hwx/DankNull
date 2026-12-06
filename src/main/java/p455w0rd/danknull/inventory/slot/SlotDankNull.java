package p455w0rd.danknull.inventory.slot;

import p455w0rd.danknull.util.inv.IItemHandler;
import p455w0rd.danknull.util.inv.SlotItemHandler;

public class SlotDankNull extends SlotItemHandler {

    private final int index;

    public SlotDankNull(final IItemHandler handler, final int index, final int x, final int y) {
        super(handler, index, x, y);
        this.index = index;
    }

}
