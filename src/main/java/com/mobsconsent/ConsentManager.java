package com.mobsconsent;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Monster;
public final class ConsentManager {
 public record Waiting(Monster mob, boolean originalNoAi, int chance) {}
 private static final Map<UUID,Map<UUID,Boolean>> ENTITIES=new HashMap<>();
 private static final Map<UUID,Map<String,Boolean>> TYPES=new HashMap<>();
 private static final Map<UUID,Waiting> WAITING=new HashMap<>();
 private ConsentManager(){}
 public static Boolean choice(ServerPlayer p,Monster m){
  Map<String,Boolean> t=TYPES.get(p.getUUID());
  if(t!=null && t.containsKey(m.getType().toString())) return t.get(m.getType().toString());
  Map<UUID,Boolean> e=ENTITIES.get(p.getUUID());
  return e==null?null:e.get(m.getUUID());
 }
 public static boolean hasWaiting(ServerPlayer p){return WAITING.containsKey(p.getUUID());}
 public static Waiting waiting(ServerPlayer p){return WAITING.get(p.getUUID());}
 public static void setWaiting(ServerPlayer p,Monster m,int chance){WAITING.put(p.getUUID(),new Waiting(m,m.isNoAi(),chance));}
 public static Waiting clearWaiting(ServerPlayer p){return WAITING.remove(p.getUUID());}
 public static void remember(ServerPlayer p,Monster m,boolean allow,boolean type){
  if(type) TYPES.computeIfAbsent(p.getUUID(),k->new HashMap<>()).put(m.getType().toString(),allow);
  else ENTITIES.computeIfAbsent(p.getUUID(),k->new HashMap<>()).put(m.getUUID(),allow);
 }
 public static void reset(ServerPlayer p){ENTITIES.remove(p.getUUID());TYPES.remove(p.getUUID());release(p);}
 public static void logout(ServerPlayer p){ENTITIES.remove(p.getUUID());TYPES.remove(p.getUUID());release(p);}
 private static void release(ServerPlayer p){
  Waiting w=clearWaiting(p);
  if(w!=null && w.mob().isAlive()){w.mob().setNoAi(w.originalNoAi());if(!w.originalNoAi())w.mob().setTarget(null);}
 }
}
