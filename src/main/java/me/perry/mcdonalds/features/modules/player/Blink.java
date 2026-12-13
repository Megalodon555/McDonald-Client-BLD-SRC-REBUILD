package me.perry.mcdonalds.features.modules.player;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import me.perry.mcdonalds.event.events.PacketEvent;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.Timer;
import me.perry.mcdonalds.util.Util;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.CPacketChatMessage;
import net.minecraft.network.play.client.CPacketClientStatus;
import net.minecraft.network.play.client.CPacketConfirmTeleport;
import net.minecraft.network.play.client.CPacketKeepAlive;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.network.play.client.CPacketTabComplete;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Blink extends Module {
   private static Blink INSTANCE = new Blink();
   public Setting<Boolean> cPacketPlayer = this.register(new Setting<>("Packet", true));
   private final Timer timer = new Timer();
   private final Queue<Packet<?>> packets = new ConcurrentLinkedQueue<>();
   private EntityOtherPlayerMP entity;
   private int packetsCanceled = 0;
   private BlockPos startPos = null;

   public Blink() {
      super("Blink", "Exploite", Module.Category.PLAYER, true, false, false);
      this.setInstance();
   }

   public static Blink getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new Blink();
      }

      return INSTANCE;
   }

   private void setInstance() {
      INSTANCE = this;
   }

   @Override
   public void onEnable() {
      if (!fullNullCheck()) {
         this.entity = new EntityOtherPlayerMP(mc.world, mc.session.getProfile());
         this.entity.copyLocationAndAnglesFrom(mc.player);
         this.entity.rotationYaw = mc.player.rotationYaw;
         this.entity.rotationYawHead = mc.player.rotationYawHead;
         this.entity.inventory.copyInventory(mc.player.inventory);
         mc.world.addEntityToWorld(6942069, this.entity);
         this.startPos = mc.player.getPosition();
      } else {
         this.disable();
      }

      this.packetsCanceled = 0;
      this.timer.reset();
   }

   @Override
   public void onLogout() {
      if (this.isOn()) {
         this.disable();
      }
   }

   @SubscribeEvent
   public void onSendPacket(PacketEvent.Send event) {
      if (event.getStage() == 0 && mc.world != null && !Util.mc.isSingleplayer()) {
         Object packet = event.getPacket();
         if (this.cPacketPlayer.getValue() && packet instanceof CPacketPlayer) {
            event.setCanceled(true);
            this.packets.add((Packet<?>)packet);
            this.packetsCanceled++;
         }

         if (!this.cPacketPlayer.getValue()) {
            if (packet instanceof CPacketChatMessage
               || packet instanceof CPacketConfirmTeleport
               || packet instanceof CPacketKeepAlive
               || packet instanceof CPacketTabComplete
               || packet instanceof CPacketClientStatus) {
               return;
            }

            this.packets.add((Packet<?>)packet);
            event.setCanceled(true);
            this.packetsCanceled++;
         }
      }
   }

   @Override
   public void onDisable() {
      if (!fullNullCheck()) {
         mc.world.removeEntity(this.entity);

         while (!this.packets.isEmpty()) {
            mc.player.connection.sendPacket(this.packets.poll());
         }
      }

      this.startPos = null;
   }

   public static enum Mode {
      MANUAL,
      TIME,
      DISTANCE,
      PACKETS;
   }
}
