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
 public static boolean direction = false;
 public static boolean speed = false;
 public static boolean clock = false;
 public static boolean zoom = false;
 public static boolean trails = false;
 public static boolean jumpCircles = false;
 private static boolean wasGrounded = true;
 private static int previousFov = 70;
 public void onInitializeClient() {
  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(
   Identifier.fromNamespaceAndPath("pulsevisuals","hud"), (graphics, delta) -> {
    var mc = net.minecraft.client.Minecraft.getInstance();
    if (mc.player == null || mc.options.hideGui) return;
    int y=5;
    if(watermark) { graphics.drawString(mc.font,"Pulse | FPS: "+mc.getFps(),5,y,0xFFFFFFFF); y+=12; }
    if(coords) { var p=mc.player.blockPosition(); graphics.drawString(mc.font,"XYZ: "+p.getX()+" "+p.getY()+" "+p.getZ(),5,y,0xFFFFFFFF); y+=12; }
    if(armor) { graphics.drawString(mc.font,"Armor: "+mc.player.getArmorValue(),5,y,0xFFFFFFFF); y+=12; }
    if(direction) { graphics.drawString(mc.font,"Facing: "+mc.player.getDirection().getName(),5,y,0xFFFFFFFF); y+=12; }
    if(speed) { var v=mc.player.getDeltaMovement(); graphics.drawString(mc.font,String.format(java.util.Locale.ROOT,"Speed: %.1f b/s",Math.hypot(v.x,v.z)*20),5,y,0xFFFFFFFF); y+=12; }
    if(clock) { graphics.drawString(mc.font,java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")),5,y,0xFFFFFFFF); y+=12; }
    if(effects) { for(var e:mc.player.getActiveEffects()) { graphics.drawString(mc.font,e.getEffect().value().getDisplayName().getString()+" "+(e.getDuration()/20)+"s",5,y,0xFFFFFFFF); y+=12; } }
   });
  var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("pulsevisuals","menu"));
  var key = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pulsevisuals.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
  var zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.pulsevisuals.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));
  ClientTickEvents.END_CLIENT_TICK.register(client -> {
   if(client.player != null && client.level != null && client.screen == null) {
    var p=client.player;
    var level=client.level;
    if(trails && p.getDeltaMovement().horizontalDistanceSqr()>0.0025) {
     level.addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD,p.getX(),p.getY()+0.1,p.getZ(),0,0.01,0);
    }
    boolean grounded=p.onGround();
    if(jumpCircles && wasGrounded && !grounded && p.getDeltaMovement().y>0.2) {
     for(int i=0;i<16;i++) {
      double a=i*Math.PI/8;
      level.addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD,p.getX()+Math.cos(a)*0.6,p.getY(),p.getZ()+Math.sin(a)*0.6,0,0.01,0);
     }
    }
    wasGrounded=grounded;
   } else { wasGrounded=true; }
   while (zoomKey.consumeClick()) if(client.screen == null && client.player != null) toggleZoom(client);
   while (key.consumeClick()) if (client.screen == null && client.player != null) client.setScreen(new PulseMenu());
  });
 }
 public static void toggleZoom(net.minecraft.client.Minecraft mc) {
  if(!zoom) { previousFov=mc.options.fov().get(); mc.options.fov().set(30); zoom=true; }
  else { mc.options.fov().set(previousFov); zoom=false; }
 }
}
