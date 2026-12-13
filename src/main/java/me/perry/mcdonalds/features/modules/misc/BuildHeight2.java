package me.perry.mcdonalds.features.modules.misc;

import me.perry.mcdonalds.event.events.PacketEvent;
import me.perry.mcdonalds.features.modules.Module;
import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class BuildHeight2 extends Module {
   public BuildHeight2() {
      super("BuildHeight", "Allows you to place at build height", Module.Category.MISC, true, false, false);
   }

   @SubscribeEvent
   public void onPacketSend(PacketEvent.Send event) {
      CPacketPlayerTryUseItemOnBlock packet;
      if (event.getStage() == 0
         && event.getPacket() instanceof CPacketPlayerTryUseItemOnBlock
         && (packet = event.getPacket()).getPos().getY() >= 255
         && packet.getDirection() == EnumFacing.UP) {
         packet.placedBlockDirection = EnumFacing.DOWN;
      }
   }
}
