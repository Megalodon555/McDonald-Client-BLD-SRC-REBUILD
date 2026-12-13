package me.perry.mcdonalds.features.modules.render;

import me.perry.mcdonalds.event.events.Packet;
import me.perry.mcdonalds.features.Feature;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import net.minecraft.network.play.client.CPacketAnimation;
import net.minecraft.util.EnumHand;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Swing extends Module {
   private Setting<Swing.Hand> hand = this.register(new Setting<>("Mode:", Swing.Hand.OFFHAND));

   public Swing() {
      super("06dModule", "Swing", Module.Category.RENDER, false, false, false);
   }

   @Override
   public void onUpdate() {
      if (mc.world != null) {
         if (this.hand.getValue().equals(Swing.Hand.OFFHAND)) {
            mc.player.swingingHand = EnumHand.OFF_HAND;
         }

         if (this.hand.getValue().equals(Swing.Hand.MAINHAND)) {
            mc.player.swingingHand = EnumHand.MAIN_HAND;
         }
      }
   }

   @SubscribeEvent
   public void onPacket(Packet event) {
      if (!Feature.nullCheck() && event.getType() != Packet.Type.INCOMING) {
         if (event.getPacket() instanceof CPacketAnimation) {
            event.setCanceled(true);
         }
      }
   }

   public static enum Hand {
      OFFHAND,
      MAINHAND;
   }
}
