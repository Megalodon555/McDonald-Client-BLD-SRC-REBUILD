package me.perry.mcdonalds.features.modules.movement;

import java.util.HashMap;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.HoleUtil;
import me.perry.mcdonalds.util.Util;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;

public class Anchor extends Module {
   public Setting<Integer> activateHeight;
   public Setting<Boolean> onground = this.register(new Setting<>("Guarantee", true));
   BlockPos playerPos;

   public Anchor() {
      super("Anchor", "Disables movement over holes", Module.Category.MOVEMENT, true, false, false);
      this.activateHeight = this.register(new Setting<>("ActivateHeight", 2, 1, 5));
   }

   @Override
   public void onUpdate() {
      if (Util.mc.player != null) {
         if (!(Util.mc.player.posY < 0.0)) {
            double blockX = Math.floor(Util.mc.player.posX);
            double blockZ = Math.floor(Util.mc.player.posZ);
            double offsetX = Math.abs(Util.mc.player.posX - blockX);
            double offsetZ = Math.abs(Util.mc.player.posZ - blockZ);
            if (!this.onground.getValue() || !(offsetX < 0.3F) && !(offsetX > 0.7F) && !(offsetZ < 0.3F) && !(offsetZ > 0.7F)) {
               this.playerPos = new BlockPos(blockX, Util.mc.player.posY, blockZ);
               if (Util.mc.world.getBlockState(this.playerPos).getBlock() == Blocks.AIR) {
                  BlockPos currentBlock = this.playerPos.down();

                  for (int i = 0; i < this.activateHeight.getValue(); i++) {
                     currentBlock = currentBlock.down();
                     if (Util.mc.world.getBlockState(currentBlock).getBlock() != Blocks.AIR) {
                        HashMap<HoleUtil.BlockOffset, HoleUtil.BlockSafety> sides = HoleUtil.getUnsafeSides(currentBlock.up());
                        sides.entrySet().removeIf(entry -> entry.getValue() == HoleUtil.BlockSafety.RESISTANT);
                        if (sides.size() == 0) {
                           Util.mc.player.motionX = 0.0;
                           Util.mc.player.motionZ = 0.0;
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
