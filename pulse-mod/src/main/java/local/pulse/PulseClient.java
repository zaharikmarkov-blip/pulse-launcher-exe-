package local.pulse;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
public class PulseClient implements ClientModInitializer {
 public static boolean watermark = true;
 public static boolean coords = true;
 public static boolean armor = true;
 public static boolean effects = true;
 public static boolean crosshair = true;
 public void onInitializeClient() {
  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(
   Identifier.fromNamespaceAndPath("pulsevisuals","hud"), (graphics, delta) -> {
    var mc = net.minecraft.client.Minecraft.getInstance();
    if (mc.player == null || mc.options.hideGui) return;
    int y=5;
    if(watermark) { graphics.drawString(mc.font,"Pulse | FPS: "+mc.getFps(),5,y,0xFFFFFFFF); y+=12; }
    if(coords) { var p=mc.player.blockPosition(); graphics.drawString(mc.font,"XYZ: "+p.getX()+" "+p.getY()+" "+p.getZ(),5,y,0xFFFFFFFF); y+=12; }
    if(armor) { graphics.drawString(mc.font,"Armor: "+mc.player.getArmorValue(),5,y,0xFFFFFFFF); y+=12; }
    if(effects) { for(var e:mc.player.getActiveEffects()) { graphics.drawString(mc.font,e.getEffect().value().getDisplayName().getString()+" "+(e.getDuration()/20)+"s",5,y,0xFFFFFFFF); y+=12; } }
   });
  var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("pulsevisuals","menu"));
  var key = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pulsevisuals.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
  ClientTickEvents.END_CLIENT_TICK.register(client -> {
   while (key.consumeClick()) if (client.screen == null && client.player != null) client.setScreen(new PulseMenu());
  });
 }
}
