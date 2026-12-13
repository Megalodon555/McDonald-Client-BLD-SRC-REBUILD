package me.perry.mcdonalds.features.modules.misc;

import io.netty.buffer.Unpooled;
import me.perry.mcdonalds.event.events.PacketEvent;
import me.perry.mcdonalds.features.modules.Module;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.CPacketCustomPayload;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.internal.FMLProxyPacket;

public class NoHandShake extends Module {
   public NoHandShake() {
      super("NoHandshake", "Doesn't send your mod list to the server :troll:.", Module.Category.MISC, true, false, false);
   }

   @SubscribeEvent
   public void onPacketSend(PacketEvent.Send event) {
      if (event.getPacket() instanceof FMLProxyPacket && !mc.isSingleplayer()) {
         event.setCanceled(true);
      }

      if (event.getPacket() instanceof CPacketCustomPayload) {
         CPacketCustomPayload packet = event.getPacket();
         if (packet.getChannelName().equals("MC|Brand")) {
            packet.data = new PacketBuffer(Unpooled.buffer()).writeString("vanilla");
         }
      }
   }
}
