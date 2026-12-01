package com.mobsconsent;
import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
public final class ConsentCommands {
 private ConsentCommands(){}
 @SubscribeEvent public static void register(RegisterCommandsEvent e){
  e.getDispatcher().register(Commands.literal("mobsconsent").then(Commands.literal("reset").executes(c->{
   ServerPlayer p=c.getSource().getPlayerOrException();ConsentManager.reset(p);
   c.getSource().sendSuccess(()->Component.literal("Mobs Consent preferences reset."),false);
   return Command.SINGLE_SUCCESS;
  })));
 }
}
