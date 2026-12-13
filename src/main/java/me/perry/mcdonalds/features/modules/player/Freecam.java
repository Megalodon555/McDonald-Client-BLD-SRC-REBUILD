package me.perry.mcdonalds.features.modules.player;

import me.perry.mcdonalds.event.events.MoveEvent;
import me.perry.mcdonalds.event.events.PacketEvent;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.client.CPacketInput;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraftforge.client.event.PlayerSPPushOutOfBlocksEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Freecam extends Module {
   private static Freecam INSTANCE = new Freecam();
   public Setting<Double> speed = this.register(new Setting<>("Speed", 0.5, 0.1, 5.0));
   public Setting<Boolean> packet = this.register(new Setting<>("Cancel Packets", true));
   private double posX;
   private double posY;
   private double posZ;
   private float pitch;
   private float yaw;
   private EntityOtherPlayerMP clonedPlayer;
   private boolean isRidingEntity;
   private Entity ridingEntity;

   public Freecam() {
      super("Freecam", "Look around freely.", Module.Category.PLAYER, true, false, false);
      this.setInstance();
   }

   public static Freecam getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new Freecam();
      }

      return INSTANCE;
   }

   private void setInstance() {
      INSTANCE = this;
   }

   @Override
   public void onEnable() {
      if (mc.player != null) {
         this.isRidingEntity = mc.player.getRidingEntity() != null;
         if (mc.player.getRidingEntity() == null) {
            this.posX = mc.player.posX;
            this.posY = mc.player.posY;
            this.posZ = mc.player.posZ;
         } else {
            this.ridingEntity = mc.player.getRidingEntity();
            mc.player.dismountRidingEntity();
         }

         this.pitch = mc.player.rotationPitch;
         this.yaw = mc.player.rotationYaw;
         (this.clonedPlayer = new EntityOtherPlayerMP(mc.world, mc.getSession().getProfile())).copyLocationAndAnglesFrom(mc.player);
         this.clonedPlayer.rotationYawHead = mc.player.rotationYawHead;
         mc.world.addEntityToWorld(-100, this.clonedPlayer);
         mc.player.capabilities.isFlying = true;
         mc.player.capabilities.setFlySpeed((float)(this.speed.getValue() / 100.0));
         mc.player.noClip = true;
      }
   }

   @Override
   public void onDisable() {
      EntityPlayer localPlayer = mc.player;
      if (localPlayer != null) {
         mc.player.setPositionAndRotation(this.posX, this.posY, this.posZ, this.yaw, this.pitch);
         mc.world.removeEntityFromWorld(-100);
         this.clonedPlayer = null;
         double posX = 0.0;
         this.posZ = 0.0;
         this.posY = 0.0;
         this.posX = 0.0;
         float n = 0.0F;
         this.yaw = 0.0F;
         this.pitch = 0.0F;
         mc.player.capabilities.isFlying = false;
         mc.player.capabilities.setFlySpeed(0.05F);
         mc.player.noClip = false;
         EntityPlayerSP player = mc.player;
         EntityPlayerSP player2 = mc.player;
         EntityPlayerSP player3 = mc.player;
         double motionX = 0.0;
         player3.motionZ = 0.0;
         player2.motionY = 0.0;
         player.motionX = 0.0;
         if (this.isRidingEntity) {
            mc.player.startRiding(this.ridingEntity, true);
         }
      }
   }

   @Override
   public void onUpdate() {
      mc.player.capabilities.isFlying = true;
      mc.player.capabilities.setFlySpeed((float)(this.speed.getValue() / 100.0));
      mc.player.noClip = true;
      mc.player.onGround = false;
      mc.player.fallDistance = 0.0F;
   }

   @SubscribeEvent
   public void onMove(MoveEvent event) {
      mc.player.noClip = true;
   }

   @SubscribeEvent
   public void onPlayerPushOutOfBlock(PlayerSPPushOutOfBlocksEvent event) {
      event.setCanceled(true);
   }

   @SubscribeEvent
   public void onPacketSend(PacketEvent event) {
      if ((event.getPacket() instanceof CPacketPlayer || event.getPacket() instanceof CPacketInput) && this.packet.getValue()) {
         event.setCanceled(true);
      }
   }
}
