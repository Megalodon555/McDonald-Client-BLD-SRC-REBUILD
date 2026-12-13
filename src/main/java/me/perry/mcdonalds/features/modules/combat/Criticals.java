package me.perry.mcdonalds.features.modules.combat;

import java.util.Objects;
import me.perry.mcdonalds.event.events.PacketEvent;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.Timer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.network.play.client.CPacketUseEntity;
import net.minecraft.network.play.client.CPacketPlayer.Position;
import net.minecraft.network.play.client.CPacketUseEntity.Action;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Criticals extends Module {
   private Setting<Criticals.Mode> mode = this.register(new Setting<>("Mode", Criticals.Mode.PACKET));
   public Setting<Boolean> noDesync = this.register(new Setting<>("NoDesync", true));
   private Setting<Integer> packets = this.register(
      new Setting<>("Packets", 2, 1, 5, v -> this.mode.getValue() == Criticals.Mode.PACKET, "Amount of packets you want to send.")
   );
   private Setting<Integer> desyncDelay = this.register(
      new Setting<>("DesyncDelay", 10, 0, 500, v -> this.mode.getValue() == Criticals.Mode.PACKET, "Amount of packets you want to send.")
   );
   public Setting<Boolean> cancelFirst = this.register(new Setting<>("CancelFirst32k", true));
   public Setting<Integer> delay32k = this.register(new Setting<>("32kDelay", 25, 0, 500, v -> this.cancelFirst.getValue()));
   private Timer timer = new Timer();
   private Timer timer32k = new Timer();
   private boolean firstCanceled = false;
   private boolean resetTimer = false;

   public Criticals() {
      super("Criticals", "Scores criticals for you", Module.Category.COMBAT, true, false, false);
   }

   @SubscribeEvent
   public void onPacketSend(PacketEvent.Send event) {
      if (event.getPacket() instanceof CPacketUseEntity) {
         CPacketUseEntity packet = event.getPacket();
         if (packet.getAction() == Action.ATTACK) {
            if (this.firstCanceled) {
               this.timer32k.reset();
               this.resetTimer = true;
               this.timer.setMs((long)(this.desyncDelay.getValue() + 1));
               this.firstCanceled = false;
               return;
            }

            if (this.resetTimer && !this.timer32k.passedMs((long)this.delay32k.getValue().intValue())) {
               return;
            }

            if (this.resetTimer && this.timer32k.passedMs((long)this.delay32k.getValue().intValue())) {
               this.resetTimer = false;
            }

            if (!this.timer.passedMs((long)this.desyncDelay.getValue().intValue())) {
               return;
            }

            if (mc.player.onGround
               && !mc.gameSettings.keyBindJump.isKeyDown()
               && (packet.getEntityFromWorld(mc.world) instanceof EntityLivingBase || !this.noDesync.getValue())
               && !mc.player.isInWater()
               && !mc.player.isInLava()) {
               if (this.mode.getValue() == Criticals.Mode.PACKET) {
                  switch (this.packets.getValue()) {
                     case 1:
                        mc.player
                           .connection
                           .sendPacket(
                              new Position(mc.player.posX, mc.player.posY + 0.1F, mc.player.posZ, false)
                           );
                        mc.player
                           .connection
                           .sendPacket(new Position(mc.player.posX, mc.player.posY, mc.player.posZ, false));
                        break;
                     case 2:
                        mc.player
                           .connection
                           .sendPacket(
                              new Position(mc.player.posX, mc.player.posY + 0.0625101, mc.player.posZ, false)
                           );
                        mc.player
                           .connection
                           .sendPacket(new Position(mc.player.posX, mc.player.posY, mc.player.posZ, false));
                        mc.player
                           .connection
                           .sendPacket(
                              new Position(mc.player.posX, mc.player.posY + 1.1E-5, mc.player.posZ, false)
                           );
                        mc.player
                           .connection
                           .sendPacket(new Position(mc.player.posX, mc.player.posY, mc.player.posZ, false));
                        break;
                     case 3:
                        mc.player
                           .connection
                           .sendPacket(
                              new Position(mc.player.posX, mc.player.posY + 0.0625101, mc.player.posZ, false)
                           );
                        mc.player
                           .connection
                           .sendPacket(new Position(mc.player.posX, mc.player.posY, mc.player.posZ, false));
                        mc.player
                           .connection
                           .sendPacket(
                              new Position(mc.player.posX, mc.player.posY + 0.0125, mc.player.posZ, false)
                           );
                        mc.player
                           .connection
                           .sendPacket(new Position(mc.player.posX, mc.player.posY, mc.player.posZ, false));
                        break;
                     case 4:
                        mc.player
                           .connection
                           .sendPacket(
                              new Position(mc.player.posX, mc.player.posY + 0.05, mc.player.posZ, false)
                           );
                        mc.player
                           .connection
                           .sendPacket(new Position(mc.player.posX, mc.player.posY, mc.player.posZ, false));
                        mc.player
                           .connection
                           .sendPacket(
                              new Position(mc.player.posX, mc.player.posY + 0.03, mc.player.posZ, false)
                           );
                        mc.player
                           .connection
                           .sendPacket(new Position(mc.player.posX, mc.player.posY, mc.player.posZ, false));
                        break;
                     case 5:
                        mc.player
                           .connection
                           .sendPacket(
                              new Position(mc.player.posX, mc.player.posY + 0.1625, mc.player.posZ, false)
                           );
                        mc.player
                           .connection
                           .sendPacket(new Position(mc.player.posX, mc.player.posY, mc.player.posZ, false));
                        mc.player
                           .connection
                           .sendPacket(
                              new Position(mc.player.posX, mc.player.posY + 4.0E-6, mc.player.posZ, false)
                           );
                        mc.player
                           .connection
                           .sendPacket(new Position(mc.player.posX, mc.player.posY, mc.player.posZ, false));
                        mc.player
                           .connection
                           .sendPacket(
                              new Position(mc.player.posX, mc.player.posY + 1.0E-6, mc.player.posZ, false)
                           );
                        mc.player
                           .connection
                           .sendPacket(new Position(mc.player.posX, mc.player.posY, mc.player.posZ, false));
                        mc.player.connection.sendPacket(new CPacketPlayer());
                        mc.player.onCriticalHit(Objects.requireNonNull(packet.getEntityFromWorld(mc.world)));
                  }
               } else if (this.mode.getValue() == Criticals.Mode.BYPASS) {
                  mc.player
                     .connection
                     .sendPacket(new Position(mc.player.posX, mc.player.posY + 0.11, mc.player.posZ, false));
                  mc.player
                     .connection
                     .sendPacket(new Position(mc.player.posX, mc.player.posY + 0.11, mc.player.posZ, false));
                  mc.player
                     .connection
                     .sendPacket(
                        new Position(mc.player.posX, mc.player.posY + 0.1100013579, mc.player.posZ, false)
                     );
                  mc.player
                     .connection
                     .sendPacket(
                        new Position(mc.player.posX, mc.player.posY + 0.1100013579, mc.player.posZ, false)
                     );
                  mc.player
                     .connection
                     .sendPacket(
                        new Position(mc.player.posX, mc.player.posY + 0.1100013579, mc.player.posZ, false)
                     );
                  mc.player
                     .connection
                     .sendPacket(
                        new Position(mc.player.posX, mc.player.posY + 0.1100013579, mc.player.posZ, false)
                     );
                  mc.player
                     .connection
                     .sendPacket(new Position(mc.player.posX, mc.player.posY, mc.player.posZ, false));
               } else {
                  mc.player.jump();
                  if (this.mode.getValue() == Criticals.Mode.MINIJUMP) {
                     EntityPlayerSP player = mc.player;
                     player.motionY /= 2.0;
                  }
               }

               this.timer.reset();
            }
         }
      }
   }

   @Override
   public String getDisplayInfo() {
      return this.mode.currentEnumName();
   }

   public static enum Mode {
      JUMP,
      MINIJUMP,
      PACKET,
      BYPASS;
   }
}
