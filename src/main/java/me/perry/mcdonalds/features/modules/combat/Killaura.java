package me.perry.mcdonalds.features.modules.combat;

import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.event.events.UpdateWalkingPlayerEvent;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.DamageUtil;
import me.perry.mcdonalds.util.EntityUtil;
import me.perry.mcdonalds.util.MathUtil;
import me.perry.mcdonalds.util.Timer;
import me.perry.mcdonalds.util.Util;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Killaura extends Module {
   public static Entity target;
   private final Timer timer = new Timer();
   public Setting<Float> range = this.register(new Setting<>("Range", 6.0F, 0.1F, 7.0F));
   public Setting<Boolean> delay = this.register(new Setting<>("HitDelay", true));
   public Setting<Boolean> rotate = this.register(new Setting<>("Rotate", true));
   public Setting<Boolean> onlySharp = this.register(new Setting<>("SwordOnly", true));
   public Setting<Float> raytrace = this.register(new Setting<>("Raytrace", 6.0F, 0.1F, 7.0F, "Wall Range."));
   public Setting<Boolean> players = this.register(new Setting<>("Players", true));
   public Setting<Boolean> mobs = this.register(new Setting<>("Mobs", false));
   public Setting<Boolean> animals = this.register(new Setting<>("Animals", false));
   public Setting<Boolean> vehicles = this.register(new Setting<>("Entities", false));
   public Setting<Boolean> projectiles = this.register(new Setting<>("Projectiles", false));
   public Setting<Boolean> tps = this.register(new Setting<>("TpsSync", true));
   public Setting<Boolean> packet = this.register(new Setting<>("Packet", false));

   public Killaura() {
      super("Killaura", "Kills aura.", Module.Category.COMBAT, true, false, false);
   }

   @Override
   public void onTick() {
      if (!this.rotate.getValue()) {
         this.doKillaura();
      }
   }

   @SubscribeEvent
   public void onUpdateWalkingPlayerEvent(UpdateWalkingPlayerEvent event) {
      if (event.getStage() == 0 && this.rotate.getValue()) {
         this.doKillaura();
      }
   }

   private void doKillaura() {
      if (this.onlySharp.getValue() && !EntityUtil.holdingWeapon(Util.mc.player)) {
         target = null;
      } else {
         int wait = !this.delay.getValue()
            ? 0
            : (int)((float)DamageUtil.getCooldownByWeapon(Util.mc.player) * (this.tps.getValue() ? McDonalds.serverManager.getTpsFactor() : 1.0F));
         if (this.timer.passedMs((long)wait)) {
            target = this.getTarget();
            if (target != null) {
               if (this.rotate.getValue()) {
                  McDonalds.rotationManager.lookAtEntity(target);
               }

               EntityUtil.attackEntity(target, this.packet.getValue(), true);
               this.timer.reset();
            }
         }
      }
   }

   private Entity getTarget() {
      Entity target = null;
      double distance = (double)this.range.getValue().floatValue();
      double maxHealth = 36.0;

      for (Entity entity : Util.mc.world.playerEntities) {
         if ((
               this.players.getValue() && entity instanceof EntityPlayer
                  || this.animals.getValue() && EntityUtil.isPassive(entity)
                  || this.mobs.getValue() && EntityUtil.isMobAggressive(entity)
                  || this.vehicles.getValue() && EntityUtil.isVehicle(entity)
                  || this.projectiles.getValue() && EntityUtil.isProjectile(entity)
            )
            && (!(entity instanceof EntityLivingBase) || !EntityUtil.isntValid(entity, distance))
            && (
               Util.mc.player.canEntityBeSeen(entity)
                  || EntityUtil.canEntityFeetBeSeen(entity)
                  || !(Util.mc.player.getDistanceSq(entity) > MathUtil.square((double)this.raytrace.getValue().floatValue()))
            )) {
            if (target == null) {
               target = entity;
               distance = Util.mc.player.getDistanceSq(entity);
               maxHealth = (double)EntityUtil.getHealth(entity);
            } else {
               if (entity instanceof EntityPlayer && DamageUtil.isArmorLow((EntityPlayer)entity, 18)) {
                  target = entity;
                  break;
               }

               if (Util.mc.player.getDistanceSq(entity) < distance) {
                  target = entity;
                  distance = Util.mc.player.getDistanceSq(entity);
                  maxHealth = (double)EntityUtil.getHealth(entity);
               }

               if ((double)EntityUtil.getHealth(entity) < maxHealth) {
                  target = entity;
                  distance = Util.mc.player.getDistanceSq(entity);
                  maxHealth = (double)EntityUtil.getHealth(entity);
               }
            }
         }
      }

      return target;
   }

   @Override
   public String getDisplayInfo() {
      return target instanceof EntityPlayer ? target.getName() : null;
   }
}
