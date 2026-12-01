package com.mobsconsent.network;
import com.mobsconsent.ConsentManager;
import com.mobsconsent.client.MobConsentScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Monster;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public final class ConsentNetwork {
 private ConsentNetwork(){}
 public record Prompt(int entityId,String name,boolean creeper,int chance) implements CustomPacketPayload {
  public static final Type<Prompt> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("mobsconsent","prompt"));
  public static final StreamCodec<RegistryFriendlyByteBuf,Prompt> CODEC=StreamCodec.composite(
   ByteBufCodecs.INT,Prompt::entityId,ByteBufCodecs.STRING_UTF8,Prompt::name,
   ByteBufCodecs.BOOL,Prompt::creeper,ByteBufCodecs.INT,Prompt::chance,Prompt::new);
  public Type<? extends CustomPacketPayload> type(){return TYPE;}
 }
 public record Response(int entityId,int decision,boolean rememberType) implements CustomPacketPayload {
  public static final Type<Response> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("mobsconsent","response"));
  public static final StreamCodec<RegistryFriendlyByteBuf,Response> CODEC=StreamCodec.composite(
   ByteBufCodecs.INT,Response::entityId,ByteBufCodecs.INT,Response::decision,
   ByteBufCodecs.BOOL,Response::rememberType,Response::new);
  public Type<? extends CustomPacketPayload> type(){return TYPE;}
 }
 public static void register(RegisterPayloadHandlersEvent e){
  var r=e.registrar("1");
  r.playToClient(Prompt.TYPE,Prompt.CODEC,(p,c)->c.enqueueWork(()->Minecraft.getInstance().setScreen(new MobConsentScreen(p))));
  r.playToServer(Response.TYPE,Response.CODEC,ConsentNetwork::handle);
 }
 public static void prompt(ServerPlayer p,Monster m,int chance){
  PacketDistributor.sendToPlayer(p,new Prompt(m.getId(),m.getDisplayName().getString(),
   m instanceof net.minecraft.world.entity.monster.Creeper,chance));
 }
 public static void respond(int id,int decision,boolean remember){PacketDistributor.sendToServer(new Response(id,decision,remember));}
 private static void handle(Response packet,IPayloadContext context){
  context.enqueueWork(()->{
   if(!(context.player() instanceof ServerPlayer p))return;
   var w=ConsentManager.waiting(p);
   if(w==null||w.mob().getId()!=packet.entityId())return;
   Monster mob=w.mob();
   if(!mob.isAlive()||mob.level()!=p.level()){ConsentManager.clearWaiting(p);return;}
   boolean allow;
   if(packet.decision()==2){
    allow=mob.level().getRandom().nextInt(100)<w.chance();
    p.displayClientMessage(Component.literal(allow
     ?"[GAMBLE WON! ("+w.chance()+"% odds)] The "+mob.getName().getString()+" backed off!"
     :"[GAMBLE LOST! ("+w.chance()+"% odds)] The "+mob.getName().getString()+" is coming for you!"),true);
   } else allow=packet.decision()==1;
   ConsentManager.remember(p,mob,allow,packet.rememberType());
   ConsentManager.clearWaiting(p);
   mob.setNoAi(w.originalNoAi());
   mob.setTarget(allow?p:null);
  });
 }
}
