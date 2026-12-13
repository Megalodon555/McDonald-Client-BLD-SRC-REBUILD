package me.perry.mcdonalds.features.modules.combat;

import com.mojang.realmsclient.gui.ChatFormatting;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.features.command.Command;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.BlockUtil;
import me.perry.mcdonalds.util.EntityUtil;
import me.perry.mcdonalds.util.InventoryUtil;
import me.perry.mcdonalds.util.MathUtil;
import me.perry.mcdonalds.util.Timer;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.BlockObsidian;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class AutoTrap extends Module {
   public static boolean isPlacing = false;
   private final Setting<Integer> delay = this.register(new Setting<>("Delay", 50, 0, 250));
   private final Setting<Integer> blocksPerPlace = this.register(new Setting<>("BlocksPerTick", 8, 1, 30));
   private final Setting<Boolean> rotate = this.register(new Setting<>("Rotate", true));
   private final Setting<Boolean> raytrace = this.register(new Setting<>("Raytrace", false));
   private final Setting<Boolean> antiScaffold = this.register(new Setting<>("Double head block", false));
   private final Setting<Boolean> antiStep = this.register(new Setting<>("Anti Step", false));
   private final Setting<Boolean> noGhost = this.register(new Setting<>("Packet", false));
   private final Timer timer = new Timer();
   private final Map<BlockPos, Integer> retries = new HashMap<>();
   private final Timer retryTimer = new Timer();
   public EntityPlayer target;
   private boolean didPlace = false;
   private boolean switchedItem;
   private boolean isSneaking;
   private int lastHotbarSlot;
   private int placements = 0;
   private BlockPos startPos = null;
   private boolean offHand = false;

   public AutoTrap() {
      super("AutoTrap", "Traps other players", Module.Category.COMBAT, true, false, false);
   }

   @Override
   public void onEnable() {
      if (!fullNullCheck()) {
         this.startPos = EntityUtil.getRoundedBlockPos(mc.player);
         this.lastHotbarSlot = mc.player.inventory.currentItem;
         this.retries.clear();
      }
   }

   @Override
   public void onTick() {
      if (!fullNullCheck()) {
         this.doTrap();
      }
   }

   @Override
   public String getDisplayInfo() {
      return this.target != null ? this.target.getName() : null;
   }

   @Override
   public void onDisable() {
      isPlacing = false;
      this.isSneaking = EntityUtil.stopSneaking(this.isSneaking);
   }

   private void doTrap() {
      if (!this.check()) {
         this.doStaticTrap();
         if (this.didPlace) {
            this.timer.reset();
         }
      }
   }

   private void doStaticTrap() {
      List<Vec3d> placeTargets = EntityUtil.targets(
         this.target.getPositionVector(), this.antiScaffold.getValue(), this.antiStep.getValue(), false, false, false, this.raytrace.getValue()
      );
      this.placeList(placeTargets);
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
         if (placeability == 1 && (this.retries.get(position) == null || this.retries.get(position) < 4)) {
            this.placeBlock(position);
            this.retries.put(position, this.retries.get(position) == null ? 1 : this.retries.get(position) + 1);
            this.retryTimer.reset();
         } else if (placeability == 3) {
            this.placeBlock(position);
         }
      }
   }

   private boolean check() {
      isPlacing = false;
      this.didPlace = false;
      this.placements = 0;
      int obbySlot2 = InventoryUtil.findHotbarBlock(BlockObsidian.class);
      if (obbySlot2 == -1) {
         this.toggle();
      }

      int obbySlot3 = InventoryUtil.findHotbarBlock(BlockObsidian.class);
      if (this.isOff()) {
         return true;
      } else if (!this.startPos.equals(EntityUtil.getRoundedBlockPos(mc.player))) {
         this.disable();
         return true;
      } else {
         if (this.retryTimer.passedMs(2000L)) {
            this.retries.clear();
            this.retryTimer.reset();
         }

         if (obbySlot3 == -1) {
            Command.sendMessage("<" + this.getDisplayName() + "> " + ChatFormatting.RED + "No Obsidian in hotbar disabling...");
            this.disable();
            return true;
         } else {
            if (mc.player.inventory.currentItem != this.lastHotbarSlot && mc.player.inventory.currentItem != obbySlot3) {
               this.lastHotbarSlot = mc.player.inventory.currentItem;
            }

            this.isSneaking = EntityUtil.stopSneaking(this.isSneaking);
            this.target = this.getTarget(10.0, true);
            return this.target == null || !this.timer.passedMs((long)this.delay.getValue().intValue());
         }
      }
   }

   private EntityPlayer getTarget(double range, boolean trapped) {
      EntityPlayer target = null;
      double distance = Math.pow(range, 2.0) + 1.0;

      for (EntityPlayer player : mc.world.playerEntities) {
         if (!EntityUtil.isntValid(player, range)
            && (!trapped || !EntityUtil.isTrapped(player, this.antiScaffold.getValue(), this.antiStep.getValue(), false, false, false))
            && !(McDonalds.speedManager.getPlayerSpeed(player) > 10.0)) {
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
      if (this.placements < this.blocksPerPlace.getValue() && mc.player.getDistanceSq(pos) <= MathUtil.square(5.0)) {
         isPlacing = true;
         int originalSlot = mc.player.inventory.currentItem;
         int obbySlot = InventoryUtil.findHotbarBlock(BlockObsidian.class);
         int eChestSot = InventoryUtil.findHotbarBlock(BlockEnderChest.class);
         if (obbySlot == -1 && eChestSot == -1) {
            this.toggle();
         }

         if (this.rotate.getValue()) {
            mc.player.inventory.currentItem = obbySlot == -1 ? eChestSot : obbySlot;
            mc.playerController.updateController();
            this.isSneaking = BlockUtil.placeBlock(
               pos, this.offHand ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND, this.rotate.getValue(), this.noGhost.getValue(), this.isSneaking
            );
            mc.player.inventory.currentItem = originalSlot;
            mc.playerController.updateController();
         } else {
            mc.player.inventory.currentItem = obbySlot == -1 ? eChestSot : obbySlot;
            mc.playerController.updateController();
            this.isSneaking = BlockUtil.placeBlock(
               pos, this.offHand ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND, this.rotate.getValue(), this.noGhost.getValue(), this.isSneaking
            );
            mc.player.inventory.currentItem = originalSlot;
            mc.playerController.updateController();
         }

         this.didPlace = true;
         this.placements++;
      }
   }
}
