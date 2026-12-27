package local.pulse;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
public class PulseClient implements ClientModInitializer {
 public void onInitializeClient() {
  var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("pulsevisuals","menu"));
  var key = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pulsevisuals.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
  ClientTickEvents.END_CLIENT_TICK.register(client -> {
   while (key.consumeClick()) if (client.screen == null && client.player != null) client.setScreen(new PulseMenu());
  });
 }
}
