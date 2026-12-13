package me.perry.mcdonalds.features.modules.movement;

import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.material.Material;
import net.minecraft.network.play.client.CPacketPlayer.Position;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class Step extends Module {
   public Setting<Boolean> vanilla = this.register(new Setting<>("Vanilla", false));
   public Setting<Float> stepHeightVanilla = this.register(new Setting<>("VHeight", 2.0F, 0.0F, 4.0F, v -> this.vanilla.getValue()));
   public Setting<Integer> stepHeight = this.register(new Setting<>("Height", 2, 1, 4, v -> !this.vanilla.getValue()));
   public Setting<Boolean> spoof = this.register(new Setting<>("Spoof", true, v -> !this.vanilla.getValue()));
   public Setting<Integer> ticks = this.register(new Setting<>("Delay", 0, 0, 25, v -> this.spoof.getValue() && !this.vanilla.getValue()));
   public Setting<Boolean> turnOff = this.register(new Setting<>("Disable", true, v -> !this.vanilla.getValue()));
   public Setting<Boolean> check = this.register(new Setting<>("Check", true, v -> !this.vanilla.getValue()));
   public Setting<Boolean> small = this.register(new Setting<>("Offset", false, v -> this.stepHeight.getValue() > 1 && !this.vanilla.getValue()));
   private final double[] oneblockPositions = new double[]{0.42, 0.75};
   private final double[] twoblockPositions = new double[]{0.4, 0.75, 0.5, 0.41, 0.83, 1.16, 1.41, 1.57, 1.58, 1.42};
   private final double[] futurePositions = new double[]{0.42, 0.78, 0.63, 0.51, 0.9, 1.21, 1.45, 1.43};
   final double[] twoFiveOffset = new double[]{0.425, 0.821, 0.699, 0.599, 1.022, 1.372, 1.652, 1.869, 2.019, 1.907};
   private final double[] threeBlockPositions = new double[]{0.42, 0.78, 0.63, 0.51, 0.9, 1.21, 1.45, 1.43, 1.78, 1.63, 1.51, 1.9, 2.21, 2.45, 2.43};
   private final double[] fourBlockPositions = new double[]{
      0.42, 0.78, 0.63, 0.51, 0.9, 1.21, 1.45, 1.43, 1.78, 1.63, 1.51, 1.9, 2.21, 2.45, 2.43, 2.78, 2.63, 2.51, 2.9, 3.21, 3.45, 3.43
   };
   private double[] selectedPositions = new double[0];
   private int packets;
   private static Step instance;

   public Step() {
      super("Step", "Allows you to step up blocks", Module.Category.MOVEMENT, true, false, false);
      instance = this;
   }

   public static Step getInstance() {
      if (instance == null) {
         instance = new Step();
      }

      return instance;
   }

   @Override
   public void onToggle() {
      mc.player.stepHeight = 0.6F;
   }

   @Override
   public void onUpdate() {
      if (this.vanilla.getValue()) {
         mc.player.stepHeight = this.stepHeightVanilla.getValue();
      } else {
         switch (this.stepHeight.getValue()) {
            case 1:
               this.selectedPositions = this.oneblockPositions;
               break;
            case 2:
               this.selectedPositions = this.small.getValue() ? this.twoblockPositions : this.futurePositions;
               break;
            case 3:
               this.selectedPositions = this.twoFiveOffset;
            case 4:
               this.selectedPositions = this.fourBlockPositions;
         }

         if (mc.player.collidedHorizontally && mc.player.onGround) {
            this.packets++;
         }

         AxisAlignedBB bb = mc.player.getEntityBoundingBox();
         if (this.check.getValue()) {
            for (int x = MathHelper.floor(bb.minX); x < MathHelper.floor(bb.maxX + 1.0); x++) {
               for (int z = MathHelper.floor(bb.minZ); z < MathHelper.floor(bb.maxZ + 1.0); z++) {
                  Block block = mc.world.getBlockState(new BlockPos((double)x, bb.maxY + 1.0, (double)z)).getBlock();
                  if (!(block instanceof BlockAir)) {
                     return;
                  }
               }
            }
         }

         if (mc.player.onGround
            && !mc.player.isInsideOfMaterial(Material.WATER)
            && !mc.player.isInsideOfMaterial(Material.LAVA)
            && mc.player.collidedVertically
            && mc.player.fallDistance == 0.0F
            && !mc.gameSettings.keyBindJump.pressed
            && mc.player.collidedHorizontally
            && !mc.player.isOnLadder()
            && (this.packets > this.selectedPositions.length - 2 || this.spoof.getValue() && this.packets > this.ticks.getValue())) {
            for (double position : this.selectedPositions) {
               mc.player
                  .connection
                  .sendPacket(new Position(mc.player.posX, mc.player.posY + position, mc.player.posZ, true));
            }

            mc.player
               .setPosition(
                  mc.player.posX,
                  mc.player.posY + this.selectedPositions[this.selectedPositions.length - 1],
                  mc.player.posZ
               );
            this.packets = 0;
            if (this.turnOff.getValue()) {
               this.disable();
            }
         }
      }
   }
}
