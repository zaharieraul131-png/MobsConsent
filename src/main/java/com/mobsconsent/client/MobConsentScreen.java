package com.mobsconsent.client;
import com.mobsconsent.network.ConsentNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
public final class MobConsentScreen extends Screen {
 private final ConsentNetwork.Prompt prompt;
 private boolean remember;
 public MobConsentScreen(ConsentNetwork.Prompt prompt){super(Component.literal("Mob Consent"));this.prompt=prompt;}
 @Override protected void init(){
  int x=width/2+12,w=Math.max(100,Math.min(190,width/2-24)),y=height/2-12;
  addRenderableWidget(Button.builder(Component.literal("Yeah"),b->answer(1)).bounds(x,y,w,20).build());
  addRenderableWidget(Button.builder(Component.literal("Nope"),b->answer(0)).bounds(x,y+25,w,20).build());
  addRenderableWidget(Button.builder(Component.literal("GAMBLE BITCH!"),b->answer(2)).bounds(x,y+50,w,20).build());
  addRenderableWidget(Button.builder(label(),b->{remember=!remember;b.setMessage(label());}).bounds(x,y+78,w,20).build());
 }
 private Component label(){return Component.literal("Remember for all: "+(remember?"ON":"OFF"));}
 private void answer(int d){ConsentNetwork.respond(prompt.entityId(),d,remember);closeWithoutResponse();}
 private void closeWithoutResponse(){super.onClose();}
 @Override public void onClose(){ConsentNetwork.respond(prompt.entityId(),0,remember);super.onClose();}
 @Override public boolean isPauseScreen(){return false;}
 @Override public void render(GuiGraphics g,int mx,int my,float pt){
  g.fill(0,0,width,height,0xD8000000);
  g.fill(width/2-1,height/10,width/2+1,height*9/10,0xFF7A7A7A);
  g.drawCenteredString(font,"A "+prompt.name().toLowerCase()+" is asking for permission to "+(prompt.creeper()?"explode":"attack")+".",width*3/4,height/2-76,0xFFFFFFFF);
  g.drawCenteredString(font,"Make your decision!",width*3/4,height/2-52,0xFFFFFFFF);
  g.drawCenteredString(font,"Gamble Win Chance: "+prompt.chance()+"%",width*3/4,height/2-38,0xFFFFD84A);
  g.drawCenteredString(font,prompt.creeper()?"Can I explode, please?":"Can I attack, please?",width/4,height/2+58,0xFFFFFFFF);
  super.render(g,mx,my,pt);
 }
}
