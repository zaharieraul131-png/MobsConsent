package com.mobsconsent;
import com.mobsconsent.network.ConsentNetwork;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
@Mod(MobsConsentMod.MOD_ID)
public final class MobsConsentMod {
 public static final String MOD_ID="mobsconsent";
 public MobsConsentMod(IEventBus modBus) {
  modBus.addListener(ConsentNetwork::register);
  NeoForge.EVENT_BUS.register(ConsentEvents.class);
  NeoForge.EVENT_BUS.register(ConsentCommands.class);
 }
}
