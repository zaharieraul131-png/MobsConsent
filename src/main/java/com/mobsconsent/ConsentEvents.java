package com.mobsconsent;
import com.mobsconsent.network.ConsentNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class ConsentEvents {
 private ConsentEvents(){}
 @SubscribeEvent
 public static void target(LivingChangeTargetEvent e){
  if(!(e.getEntity() instanceof Monster mob)
    || !(e.getNewAboutToBeSetTarget() instanceof ServerPlayer p)) return;

  Boolean choice=ConsentManager.choice(p,mob);
  if(choice!=null){
   if(!choice) e.setCanceled(true);
   return;
  }

  e.setCanceled(true);
  if(ConsentManager.hasWaiting(p)) return;
  if(mob instanceof Creeper c) c.setSwellDir(-1);
  mob.setNoAi(true);
  int chance=mob.level().getRandom().nextInt(91)+5;
  ConsentManager.setWaiting(p,mob,chance);
  ConsentNetwork.prompt(p,mob,chance);
 }

 @SubscribeEvent
 public static void logout(PlayerEvent.PlayerLoggedOutEvent e){
  if(e.getEntity() instanceof ServerPlayer p) ConsentManager.logout(p);
 }
}
