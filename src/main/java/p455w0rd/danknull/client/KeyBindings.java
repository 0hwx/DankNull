package p455w0rd.danknull.client;

import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import cpw.mods.fml.client.registry.ClientRegistry;

public class KeyBindings {

    private static final String CATEGORY = "key.categories.danknull";
    public static KeyBinding nextItem = new KeyBinding("key.next_item.desc", Keyboard.CHAR_NONE, CATEGORY);
    public static KeyBinding previousItem = new KeyBinding("key.previous_item.desc", Keyboard.CHAR_NONE, CATEGORY);
    public static KeyBinding openDankNull = new KeyBinding("key.open_danknull.desc", Keyboard.CHAR_NONE, CATEGORY);
    public static KeyBinding toggleHUDOverlay = new KeyBinding("key.togglehud.desc", Keyboard.CHAR_NONE, CATEGORY);
    public static KeyBinding extractionMode = new KeyBinding("key.extraction_mode.desc", Keyboard.KEY_R, CATEGORY);
    public static KeyBinding selectSlot = new KeyBinding("key.select_slot.desc", Keyboard.KEY_V, CATEGORY);

    public static void register() {
        ClientRegistry.registerKeyBinding(nextItem);
        ClientRegistry.registerKeyBinding(previousItem);
        ClientRegistry.registerKeyBinding(openDankNull);
        ClientRegistry.registerKeyBinding(toggleHUDOverlay);
        ClientRegistry.registerKeyBinding(extractionMode);
        ClientRegistry.registerKeyBinding(selectSlot);
    }

    public static boolean isAnyModKeybindPressed() {
        return nextItem.isPressed() || previousItem.isPressed()
            || openDankNull.isPressed()
            || toggleHUDOverlay.isPressed();
    }

    public static boolean isHeld(KeyBinding binding) {
        int code = binding.getKeyCode();
        if (code == 0) return false;
        if (code < 0) return Mouse.isButtonDown(code + 100);
        return Keyboard.isKeyDown(code);
    }

    public static String getDisplayName(KeyBinding binding) {
        return GameSettings.getKeyDisplayString(binding.getKeyCode());
    }

}
