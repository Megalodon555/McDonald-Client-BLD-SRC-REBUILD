package me.perry.mcdonalds.features.modules.movement;

import me.perry.mcdonalds.features.Feature;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import net.minecraft.client.entity.EntityPlayerSP;

public class ReverseStep extends Module {
   private final Setting<Integer> speed = this.register(new Setting<>("Speed", 10, 1, 20));

   public ReverseStep() {
      super("ReverseStep", "Go down", Module.Category.MOVEMENT, true, false, false);
   }

   @Override
   public void onUpdate() {
      if (!Feature.fullNullCheck() && !mc.player.isInWater() && !mc.player.isInLava() && !mc.player.isOnLadder()) {
         if (mc.player.onGround) {
            EntityPlayerSP player = mc.player;
            player.motionY = player.motionY - (double)((float)this.speed.getValue().intValue() / 10.0F);
         }
      }
   }

   @Override
   public void onDisable() {
      super.onDisable();
      mc.player.motionY = 0.0;
   }
}
