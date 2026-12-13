package me.perry.mcdonalds.features.modules.combat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.event.events.UpdateWalkingPlayerEvent;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.BlockUtil;
import me.perry.mcdonalds.util.EntityUtil;
import me.perry.mcdonalds.util.InventoryUtil;
import me.perry.mcdonalds.util.MathUtil;
import me.perry.mcdonalds.util.Timer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemEndCrystal;
import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
import net.minecraft.network.play.client.CPacketPlayer.Rotation;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class AntiTrap extends Module {
   public Setting<AntiTrap.Rotate> rotate = this.register(new Setting<>("Rotate", AntiTrap.Rotate.NORMAL));
   private final Setting<Integer> coolDown = this.register(new Setting<>("CoolDown", 400, 0, 1000));
   private final Setting<InventoryUtil.Switch> switchMode = this.register(new Setting<>("Switch", InventoryUtil.Switch.NORMAL));
   public Setting<Boolean> sortY = this.register(new Setting<>("SortY", true));
   public static Set<BlockPos> placedPos = new HashSet<>();
   private final Vec3d[] surroundTargets = new Vec3d[]{
      new Vec3d(1.0, 0.0, 0.0),
      new Vec3d(0.0, 0.0, 1.0),
      new Vec3d(-1.0, 0.0, 0.0),
      new Vec3d(0.0, 0.0, -1.0),
      new Vec3d(1.0, 0.0, -1.0),
      new Vec3d(1.0, 0.0, 1.0),
      new Vec3d(-1.0, 0.0, -1.0),
      new Vec3d(-1.0, 0.0, 1.0),
      new Vec3d(1.0, 1.0, 0.0),
      new Vec3d(0.0, 1.0, 1.0),
      new Vec3d(-1.0, 1.0, 0.0),
      new Vec3d(0.0, 1.0, -1.0),
      new Vec3d(1.0, 1.0, -1.0),
      new Vec3d(1.0, 1.0, 1.0),
      new Vec3d(-1.0, 1.0, -1.0),
      new Vec3d(-1.0, 1.0, 1.0)
   };
   private int lastHotbarSlot = -1;
   private boolean switchedItem;
   private boolean offhand = false;
   private final Timer timer = new Timer();

   public AntiTrap() {
      super("AntiTrap", "Places a crystal to prevent you getting trapped.", Module.Category.COMBAT, true, false, false);
   }

   @Override
   public void onEnable() {
      if (!fullNullCheck() && this.timer.passedMs((long)this.coolDown.getValue().intValue())) {
         this.lastHotbarSlot = mc.player.inventory.currentItem;
      } else {
         this.disable();
      }
   }

   @Override
   public void onDisable() {
      if (!fullNullCheck()) {
         this.switchItem(true);
      }
   }

   @SubscribeEvent
   public void onUpdateWalkingPlayer(UpdateWalkingPlayerEvent event) {
      if (!fullNullCheck() && event.getStage() == 0) {
         this.doAntiTrap();
      }
   }

   public void doAntiTrap() {
      boolean bl = this.offhand = mc.player.getHeldItemOffhand().getItem() == Items.END_CRYSTAL;
      if (!this.offhand && InventoryUtil.findHotbarBlock(ItemEndCrystal.class) == -1) {
         this.disable();
      } else {
         this.lastHotbarSlot = mc.player.inventory.currentItem;
         ArrayList<Vec3d> targets = new ArrayList<>();
         Collections.addAll(targets, BlockUtil.convertVec3ds(mc.player.getPositionVector(), this.surroundTargets));
         EntityPlayer closestPlayer = EntityUtil.getClosestEnemy(6.0);
         if (closestPlayer != null) {
            targets.sort(
               (vec3d, vec3d2) -> Double.compare(
                     closestPlayer.getDistanceSq(vec3d2.x, vec3d2.y, vec3d2.z),
                     closestPlayer.getDistanceSq(vec3d.x, vec3d.y, vec3d.z)
                  )
            );
            if (this.sortY.getValue()) {
               targets.sort(Comparator.comparingDouble(vec3d -> vec3d.y));
            }
         }

         for (Vec3d vec3d3 : targets) {
            BlockPos pos = new BlockPos(vec3d3);
            if (BlockUtil.canPlaceCrystal(pos)) {
               this.placeCrystal(pos);
               this.disable();
               break;
            }
         }
      }
   }

   private void placeCrystal(BlockPos pos) {
      boolean mainhand = mc.player.getHeldItemMainhand().getItem() == Items.END_CRYSTAL;
      if (!mainhand && !this.offhand && !this.switchItem(false)) {
         this.disable();
      } else {
         RayTraceResult result = mc.world
            .rayTraceBlocks(
               new Vec3d(
                  mc.player.posX, mc.player.posY + (double)mc.player.getEyeHeight(), mc.player.posZ
               ),
               new Vec3d((double)pos.getX() + 0.5, (double)pos.getY() - 0.5, (double)pos.getZ() + 0.5)
            );
         EnumFacing facing = result != null && result.sideHit != null ? result.sideHit : EnumFacing.UP;
         float[] angle = MathUtil.calcAngle(
            mc.player.getPositionEyes(mc.getRenderPartialTicks()),
            new Vec3d((double)((float)pos.getX() + 0.5F), (double)((float)pos.getY() - 0.5F), (double)((float)pos.getZ() + 0.5F))
         );
         switch ((AntiTrap.Rotate)this.rotate.getValue()) {
            case NONE:
            default:
               break;
            case NORMAL:
               McDonalds.rotationManager.setPlayerRotations(angle[0], angle[1]);
               break;
            case PACKET:
               mc.player
                  .connection
                  .sendPacket(new Rotation(angle[0], (float)MathHelper.normalizeAngle((int)angle[1], 360), mc.player.onGround));
         }

         placedPos.add(pos);
         mc.player
            .connection
            .sendPacket(new CPacketPlayerTryUseItemOnBlock(pos, facing, this.offhand ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND, 0.0F, 0.0F, 0.0F));
         mc.player.swingArm(EnumHand.MAIN_HAND);
         this.timer.reset();
      }
   }

   private boolean switchItem(boolean back) {
      if (this.offhand) {
         return true;
      } else {
         boolean[] value = InventoryUtil.switchItemToItem(back, this.lastHotbarSlot, this.switchedItem, this.switchMode.getValue(), Items.END_CRYSTAL);
         this.switchedItem = value[0];
         return value[1];
      }
   }

   public static enum Rotate {
      NONE,
      NORMAL,
      PACKET;
   }
}
