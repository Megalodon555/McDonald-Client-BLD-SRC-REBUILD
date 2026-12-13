package me.perry.mcdonalds.features.modules.combat;

import com.mojang.realmsclient.gui.ChatFormatting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.features.command.Command;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.BlockUtil;
import me.perry.mcdonalds.util.EntityUtil;
import me.perry.mcdonalds.util.InventoryUtil;
import me.perry.mcdonalds.util.MathUtil;
import me.perry.mcdonalds.util.Timer;
import net.minecraft.block.BlockWeb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class AutoWeb extends Module {
   public static boolean isPlacing = false;
   private final Setting<Integer> delay = this.register(new Setting<>("Delay", 50, 0, 250));
   private final Setting<Integer> blocksPerPlace = this.register(new Setting<>("BlocksPerTick", 8, 1, 30));
   private final Setting<Boolean> packet = this.register(new Setting<>("Packet", false));
   private final Setting<Boolean> disable = this.register(new Setting<>("AutoDisable", false));
   private final Setting<Boolean> rotate = this.register(new Setting<>("Rotate", true));
   private final Setting<Boolean> raytrace = this.register(new Setting<>("Raytrace", false));
   private final Setting<Boolean> lowerbody = this.register(new Setting<>("Feet", true));
   private final Setting<Boolean> upperBody = this.register(new Setting<>("Face", false));
   private final Timer timer = new Timer();
   public EntityPlayer target;
   private boolean didPlace = false;
   private boolean switchedItem;
   private boolean isSneaking;
   private int lastHotbarSlot;
   private int placements = 0;
   private boolean smartRotate = false;
   private BlockPos startPos = null;

   public AutoWeb() {
      super("AutoWeb", "Traps other players in webs", Module.Category.COMBAT, true, false, false);
   }

   @Override
   public void onEnable() {
      if (!fullNullCheck()) {
         this.startPos = EntityUtil.getRoundedBlockPos(mc.player);
         this.lastHotbarSlot = mc.player.inventory.currentItem;
      }
   }

   @Override
   public void onTick() {
      this.smartRotate = false;
      this.doTrap();
   }

   @Override
   public String getDisplayInfo() {
      return this.target != null ? this.target.getName() : null;
   }

   @Override
   public void onDisable() {
      isPlacing = false;
      this.isSneaking = EntityUtil.stopSneaking(this.isSneaking);
      this.switchItem(true);
   }

   private void doTrap() {
      if (!this.check()) {
         this.doWebTrap();
         if (this.didPlace) {
            this.timer.reset();
         }
      }
   }

   private void doWebTrap() {
      List<Vec3d> placeTargets = this.getPlacements();
      this.placeList(placeTargets);
   }

   private List<Vec3d> getPlacements() {
      ArrayList<Vec3d> list = new ArrayList<>();
      Vec3d baseVec = this.target.getPositionVector();
      if (this.lowerbody.getValue()) {
         list.add(baseVec);
      }

      if (this.upperBody.getValue()) {
         list.add(baseVec.addVector(0.0, 1.0, 0.0));
      }

      return list;
   }

   private void placeList(List<Vec3d> list) {
      list.sort(
         (vec3d, vec3d2) -> Double.compare(
               mc.player.getDistanceSq(vec3d2.x, vec3d2.y, vec3d2.z),
               mc.player.getDistanceSq(vec3d.x, vec3d.y, vec3d.z)
            )
      );
      list.sort(Comparator.comparingDouble(vec3d -> vec3d.y));

      for (Vec3d vec3d3 : list) {
         BlockPos position = new BlockPos(vec3d3);
         int placeability = BlockUtil.isPositionPlaceable(position, this.raytrace.getValue());
         if (placeability == 3 || placeability == 1) {
            this.placeBlock(position);
         }
      }
   }

   private boolean check() {
      isPlacing = false;
      this.didPlace = false;
      this.placements = 0;
      int obbySlot = InventoryUtil.findHotbarBlock(BlockWeb.class);
      if (this.isOff()) {
         return true;
      } else if (this.disable.getValue() && !this.startPos.equals(EntityUtil.getRoundedBlockPos(mc.player))) {
         this.disable();
         return true;
      } else if (obbySlot == -1) {
         Command.sendMessage("<" + this.getDisplayName() + "> " + ChatFormatting.RED + "No Webs in hotbar disabling...");
         this.toggle();
         return true;
      } else {
         if (mc.player.inventory.currentItem != this.lastHotbarSlot && mc.player.inventory.currentItem != obbySlot) {
            this.lastHotbarSlot = mc.player.inventory.currentItem;
         }

         this.switchItem(true);
         this.isSneaking = EntityUtil.stopSneaking(this.isSneaking);
         this.target = this.getTarget(10.0);
         return this.target == null || !this.timer.passedMs((long)this.delay.getValue().intValue());
      }
   }

   private EntityPlayer getTarget(double range) {
      EntityPlayer target = null;
      double distance = Math.pow(range, 2.0) + 1.0;

      for (EntityPlayer player : mc.world.playerEntities) {
         if (!EntityUtil.isntValid(player, range) && !player.isInWeb && !(McDonalds.speedManager.getPlayerSpeed(player) > 30.0)) {
            if (target == null) {
               target = player;
               distance = mc.player.getDistanceSq(player);
            } else if (!(mc.player.getDistanceSq(player) >= distance)) {
               target = player;
               distance = mc.player.getDistanceSq(player);
            }
         }
      }

      return target;
   }

   private void placeBlock(BlockPos pos) {
      if (this.placements < this.blocksPerPlace.getValue() && mc.player.getDistanceSq(pos) <= MathUtil.square(6.0) && this.switchItem(false)) {
         isPlacing = true;
         this.isSneaking = this.smartRotate
            ? BlockUtil.placeBlockSmartRotate(pos, EnumHand.MAIN_HAND, true, this.packet.getValue(), this.isSneaking)
            : BlockUtil.placeBlock(pos, EnumHand.MAIN_HAND, this.rotate.getValue(), this.packet.getValue(), this.isSneaking);
         this.didPlace = true;
         this.placements++;
      }
   }

   private boolean switchItem(boolean back) {
      boolean[] value = InventoryUtil.switchItem(back, this.lastHotbarSlot, this.switchedItem, InventoryUtil.Switch.NORMAL, BlockWeb.class);
      this.switchedItem = value[0];
      return value[1];
   }
}
