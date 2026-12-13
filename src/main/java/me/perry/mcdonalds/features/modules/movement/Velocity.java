package me.perry.mcdonalds.features.modules.movement;

import me.perry.mcdonalds.event.events.PacketEvent;
import me.perry.mcdonalds.event.events.PushEvent;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.Util;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.network.play.server.SPacketEntityStatus;
import net.minecraft.network.play.server.SPacketEntityVelocity;
import net.minecraft.network.play.server.SPacketExplosion;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Velocity extends Module {
   public Setting<Boolean> noPush = this.register(new Setting<>("NoPush", true));
   public Setting<Float> horizontal = this.register(new Setting<>("Horizontal", 0.0F, 0.0F, 100.0F));
   public Setting<Float> vertical = this.register(new Setting<>("Vertical", 0.0F, 0.0F, 100.0F));
   public Setting<Boolean> explosions = this.register(new Setting<>("Explosions", true));
   public Setting<Boolean> bobbers = this.register(new Setting<>("Bobbers", true));
   public Setting<Boolean> water = this.register(new Setting<>("Water", false));
   public Setting<Boolean> blocks = this.register(new Setting<>("Blocks", false));
   private static Velocity INSTANCE = new Velocity();

   public Velocity() {
      super("Velocity", "Allows you to control your velocity", Module.Category.MOVEMENT, true, false, false);
      this.setInstance();
   }

   private void setInstance() {
      INSTANCE = this;
   }

   public static Velocity getINSTANCE() {
      if (INSTANCE == null) {
         INSTANCE = new Velocity();
      }

      return INSTANCE;
   }

   @SubscribeEvent
   public void onPacketReceived(PacketEvent.Receive event) {
      if (event.getStage() == 0 && Util.mc.player != null) {
         if (event.getPacket() instanceof SPacketEntityVelocity) {
            SPacketEntityVelocity velocity = event.getPacket();
            if (velocity.getEntityID() == Util.mc.player.entityId) {
               if (this.horizontal.getValue() == 0.0F && this.vertical.getValue() == 0.0F) {
                  event.setCanceled(true);
                  return;
               }

               velocity.motionX = (int)((float)velocity.motionX * this.horizontal.getValue());
               velocity.motionY = (int)((float)velocity.motionY * this.vertical.getValue());
               velocity.motionZ = (int)((float)velocity.motionZ * this.horizontal.getValue());
            }
         }

         if (event.getPacket() instanceof SPacketEntityStatus && this.bobbers.getValue()) {
            SPacketEntityStatus packet = event.getPacket();
            if (packet.getOpCode() == 31) {
               Entity entity = packet.getEntity(Util.mc.world);
               if (entity instanceof EntityFishHook) {
                  EntityFishHook fishHook = (EntityFishHook)entity;
                  if (fishHook.caughtEntity == Util.mc.player) {
                     event.setCanceled(true);
                  }
               }
            }
         }

         if (this.explosions.getValue() && event.getPacket() instanceof SPacketExplosion) {
            if (this.horizontal.getValue() == 0.0F && this.vertical.getValue() == 0.0F) {
               event.setCanceled(true);
               return;
            }

            SPacketExplosion velocity = event.getPacket();
            velocity.motionX = velocity.motionX * this.horizontal.getValue();
            velocity.motionY = velocity.motionY * this.vertical.getValue();
            velocity.motionZ = velocity.motionZ * this.horizontal.getValue();
         }
      }
   }

   @SubscribeEvent
   public void onPush(PushEvent event) {
      if (event.getStage() == 0 && this.noPush.getValue() && event.entity.equals(Util.mc.player)) {
         if (this.horizontal.getValue() == 0.0F && this.vertical.getValue() == 0.0F) {
            event.setCanceled(true);
            return;
         }

         event.x = -event.x * (double)this.horizontal.getValue().floatValue();
         event.y = -event.y * (double)this.vertical.getValue().floatValue();
         event.z = -event.z * (double)this.horizontal.getValue().floatValue();
      } else if (event.getStage() == 1 && this.blocks.getValue()) {
         event.setCanceled(true);
      } else if (event.getStage() == 2 && this.water.getValue() && Util.mc.player != null && Util.mc.player.equals(event.entity)) {
         event.setCanceled(true);
      }
   }
}
