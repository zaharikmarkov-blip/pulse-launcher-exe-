package local.pulse;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
public class PulseMenu extends Screen {
 private int tab = 0;
 private static final String[] tabs = {"Visuals","HUD","Utilities"};
 public PulseMenu() { super(Component.literal("Pulse Visuals")); }
 @Override protected void init() {
  int w = Math.min(300, width - 16), x = (width-w)/2, y = Math.max(12,(height-180)/2);
  for(int i=0;i<tabs.length;i++){
   final int n=i;
   addRenderableWidget(Button.builder(Component.literal((tab==i?"• ":"")+tabs[i]), b->{tab=n; rebuild();}).bounds(x+i*(w/3),y,w/3-2,20).build());
  }
  addRenderableWidget(Button.builder(Component.literal("Pulse Visuals | "+tabs[tab]), b->{}).bounds(x,y+30,w,20).build()).active=false;
  addRenderableWidget(Button.builder(Component.literal("Menu prototype — features pending"), b->{}).bounds(x,y+55,w,20).build()).active=false;
  addRenderableWidget(Button.builder(Component.literal("Close"), b->onClose()).bounds(x,y+90,w,20).build());
 }
 private void rebuild(){ clearWidgets(); init(); }
 @Override public void onClose(){ if(minecraft!=null) minecraft.setScreen(null); }
}
