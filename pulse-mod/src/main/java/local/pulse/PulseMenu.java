package local.pulse;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;

public class PulseMenu extends Screen {
 private int tab = 0;
 private static final String[] tabs = {"Visuals","HUD","Utilities"};
 public PulseMenu() { super(Component.literal("Pulse Visuals")); }
 @Override protected void init() {
  int w=Math.min(300,width-16), x=(width-w)/2, y=Math.max(12,(height-180)/2);
  for(int i=0;i<tabs.length;i++){
   final int n=i;
   addRenderableWidget(Button.builder(Component.literal((tab==i?"> ":"")+tabs[i]), b->{tab=n; rebuild();}).bounds(x+i*(w/3),y,w/3-2,20).build());
  }
  var options=Minecraft.getInstance().options;
  if(tab==0){
   addRenderableWidget(Button.builder(Component.literal("Brightness: "+(options.gamma().get()>0.5?"High":"Normal")), b->{options.gamma().set(options.gamma().get()>0.5?0.0:1.0); options.save(); rebuild();}).bounds(x,y+30,w,20).build());
     addRenderableWidget(Button.builder(Component.literal("Render distance: "+options.renderDistance().get()), b->{int v=options.renderDistance().get(); options.renderDistance().set(v>=12?4:v+2); options.save(); rebuild();}).bounds(x,y+55,w,20).build());
   addRenderableWidget(Button.builder(Component.literal("Trails: "+PulseClient.trails), b->{PulseClient.trails=!PulseClient.trails; rebuild();}).bounds(x,y+80,w/2-2,20).build());
   addRenderableWidget(Button.builder(Component.literal("Jump circles: "+PulseClient.jumpCircles), b->{PulseClient.jumpCircles=!PulseClient.jumpCircles; rebuild();}).bounds(x+w/2,y+80,w/2,20).build());
  } else if(tab==1){
   addRenderableWidget(Button.builder(Component.literal("HUD: "+(options.hideGui?"Hidden":"Visible")), b->{options.hideGui=!options.hideGui; options.save(); rebuild();}).bounds(x,y+30,w,20).build());
   addRenderableWidget(Button.builder(Component.literal("FPS: "+PulseClient.watermark), b->{PulseClient.watermark=!PulseClient.watermark; rebuild();}).bounds(x,y+55,w/2-2,20).build());
   addRenderableWidget(Button.builder(Component.literal("XYZ: "+PulseClient.coords), b->{PulseClient.coords=!PulseClient.coords; rebuild();}).bounds(x+w/2,y+55,w/2,20).build());
   addRenderableWidget(Button.builder(Component.literal("Armor: "+PulseClient.armor), b->{PulseClient.armor=!PulseClient.armor; rebuild();}).bounds(x,y+75,w/2-2,20).build());
   addRenderableWidget(Button.builder(Component.literal("Effects: "+PulseClient.effects), b->{PulseClient.effects=!PulseClient.effects; rebuild();}).bounds(x+w/2,y+75,w/2,20).build());
   addRenderableWidget(Button.builder(Component.literal("Direction: "+PulseClient.direction), b->{PulseClient.direction=!PulseClient.direction; rebuild();}).bounds(x,y+100,w/2-2,20).build());
   addRenderableWidget(Button.builder(Component.literal("Speed: "+PulseClient.speed), b->{PulseClient.speed=!PulseClient.speed; rebuild();}).bounds(x+w/2,y+100,w/2,20).build());
   addRenderableWidget(Button.builder(Component.literal("Clock: "+PulseClient.clock), b->{PulseClient.clock=!PulseClient.clock; rebuild();}).bounds(x,y+125,w,20).build());
  } else {
   addRenderableWidget(Button.builder(Component.literal("Zoom (C): "+PulseClient.zoom), b->{PulseClient.toggleZoom(minecraft); rebuild();}).bounds(x,y+55,w,20).build());
   addRenderableWidget(Button.builder(Component.literal("Particles: "+options.particles().get().name()), b->{var v=options.particles().get(); var all=v.getClass().getEnumConstants(); options.particles().set(all[(v.ordinal()+1)%all.length]); options.save(); rebuild();}).bounds(x,y+30,w,20).build());
  }
  addRenderableWidget(Button.builder(Component.literal("Close"), b->onClose()).bounds(x,y+155,w,20).build());
 }
 private void rebuild(){clearWidgets(); init();}
 @Override public void onClose(){if(minecraft!=null) minecraft.setScreen(null);}
}
