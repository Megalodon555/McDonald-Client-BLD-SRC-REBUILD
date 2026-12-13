package me.perry.mcdonalds.features.modules.combat;

import com.mojang.realmsclient.gui.ChatFormatting;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.features.command.Command;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.BlockUtil;
import me.perry.mcdonalds.util.EntityUtil;
import me.perry.mcdonalds.util.InventoryUtil;
import me.perry.mcdonalds.util.Timer;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.BlockObsidian;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class Surround extends Module {
   public static boolean isPlacing = false;
   private final Setting<Integer> blocksPerTick = this.register(new Setting<>("BlocksPerTick", 8, 1, 30));
   private final Setting<Integer> delay = this.register(new Setting<>("Delay", 0, 0, 500));
   private final Setting<Boolean> noGhost = this.register(new Setting<>("Packet", false));
   private final Setting<Boolean> center = this.register(new Setting<>("Center Lock", true));
   private final Setting<Boolean> rotate = this.register(new Setting<>("Rotate", true));
   private final Timer timer = new Timer();
   private final Timer retryTimer = new Timer();
   private final Set<Vec3d> extendingBlocks = new HashSet<>();
   private final Map<BlockPos, Integer> retries = new HashMap<>();
   private int isSafe;
   private BlockPos startPos;
   private boolean didPlace = false;
   private boolean switchedItem;
   private int lastHotbarSlot;
   private boolean isSneaking;
   private int placements = 0;
   private int extenders = 1;
   private int obbySlot = -1;
   private boolean offHand = false;

   public Surround() {
      super("Surround", "Surrounds you with Obsidian", Module.Category.COMBAT, true, false, false);
   }

   @Override
   public void onEnable() {
      if (fullNullCheck()) {
         this.disable();
      }

      this.lastHotbarSlot = mc.player.inventory.currentItem;
      this.startPos = EntityUtil.getRoundedBlockPos(mc.player);
      if (this.center.getValue()) {
         McDonalds.positionManager
            .setPositionPacket(
               (double)this.startPos.getX() + 0.5,
               (double)this.startPos.getY(),
               (double)this.startPos.getZ() + 0.5,
               true,
               true,
               true
            );
      }

      this.retries.clear();
      this.retryTimer.reset();
   }

   @Override
   public void onTick() {
      this.doFeetPlace();
   }

   @Override
   public void onDisable() {
      if (!nullCheck()) {
         isPlacing = false;
         this.isSneaking = EntityUtil.stopSneaking(this.isSneaking);
      }
   }

   @Override
   public String getDisplayInfo() {
      switch (this.isSafe) {
         case 0:
            return ChatFormatting.RED + "Unsafe";
         case 1:
            return ChatFormatting.YELLOW + "Safe";
         default:
            return ChatFormatting.GREEN + "Safe";
      }
   }

   private void doFeetPlace() {
      if (!this.check()) {
         if (!EntityUtil.isSafe(mc.player, 0, true)) {
            this.isSafe = 0;
            this.placeBlocks(mc.player.getPositionVector(), EntityUtil.getUnsafeBlockArray(mc.player, 0, true), true, false, false);
         } else if (!EntityUtil.isSafe(mc.player, -1, false)) {
            this.isSafe = 1;
            this.placeBlocks(mc.player.getPositionVector(), EntityUtil.getUnsafeBlockArray(mc.player, -1, false), false, false, true);
         } else {
            this.isSafe = 2;
         }

         this.processExtendingBlocks();
         if (this.didPlace) {
            this.timer.reset();
         }
      }
   }

   private void processExtendingBlocks() {
      if (this.extendingBlocks.size() == 2 && this.extenders < 1) {
         Vec3d[] array = new Vec3d[2];
         int i = 0;

         for (Iterator<Vec3d> iterator = this.extendingBlocks.iterator(); iterator.hasNext(); i++) {
            Vec3d vec3d = array[i] = iterator.next();
         }

         int placementsBefore = this.placements;
         if (this.areClose(array) != null) {
            this.placeBlocks(this.areClose(array), EntityUtil.getUnsafeBlockArrayFromVec3d(this.areClose(array), 0, true), true, false, true);
         }

         if (placementsBefore < this.placements) {
            this.extendingBlocks.clear();
         }
      } else if (this.extendingBlocks.size() > 2 || this.extenders >= 1) {
         this.extendingBlocks.clear();
      }
   }

   private Vec3d areClose(Vec3d[] vec3ds) {
      int matches = 0;

      for (Vec3d vec3d : vec3ds) {
         for (Vec3d pos : EntityUtil.getUnsafeBlockArray(mc.player, 0, true)) {
            if (vec3d.equals(pos)) {
               matches++;
            }
         }
      }

      return matches == 2 ? mc.player.getPositionVector().add(vec3ds[0].add(vec3ds[1])) : null;
   }

   private boolean placeBlocks(Vec3d pos, Vec3d[] vec3ds, boolean hasHelpingBlocks, boolean isHelping, boolean isExtending) {
      boolean gotHelp = true;

      for (Vec3d vec3d : vec3ds) {
         gotHelp = true;
         BlockPos position = new BlockPos(pos).add(vec3d.x, vec3d.y, vec3d.z);
         switch (BlockUtil.isPositionPlaceable(position, false)) {
            case 1:
               if (this.retries.get(position) == null || this.retries.get(position) < 4) {
                  this.placeBlock(position);
                  this.retries.put(position, this.retries.get(position) == null ? 1 : this.retries.get(position) + 1);
                  this.retryTimer.reset();
               } else if (McDonalds.speedManager.getSpeedKpH() == 0.0 && !isExtending && this.extenders < 1) {
                  this.placeBlocks(
                     mc.player.getPositionVector().add(vec3d),
                     EntityUtil.getUnsafeBlockArrayFromVec3d(mc.player.getPositionVector().add(vec3d), 0, true),
                     hasHelpingBlocks,
                     false,
                     true
                  );
                  this.extendingBlocks.add(vec3d);
                  this.extenders++;
               }
               break;
            case 2:
               if (!hasHelpingBlocks) {
                  break;
               }

               gotHelp = this.placeBlocks(pos, BlockUtil.getHelpingBlocks(vec3d), false, true, true);
            case 3:
               if (gotHelp) {
                  this.placeBlock(position);
               }

               if (isHelping) {
                  return true;
               }
         }
      }

      return false;
   }

   private boolean check() {
      if (nullCheck()) {
         return true;
      } else {
         int obbySlot = InventoryUtil.findHotbarBlock(BlockObsidian.class);
         int eChestSot = InventoryUtil.findHotbarBlock(BlockEnderChest.class);
         if (obbySlot == -1 && eChestSot == -1) {
            this.toggle();
         }

         this.offHand = InventoryUtil.isBlock(mc.player.getHeldItemOffhand().getItem(), BlockObsidian.class);
         isPlacing = false;
         this.didPlace = false;
         this.extenders = 1;
         this.placements = 0;
         obbySlot = InventoryUtil.findHotbarBlock(BlockObsidian.class);
         int echestSlot = InventoryUtil.findHotbarBlock(BlockEnderChest.class);
         if (this.isOff()) {
            return true;
         } else {
            if (this.retryTimer.passedMs(2500L)) {
               this.retries.clear();
               this.retryTimer.reset();
            }

            if (obbySlot == -1 && !this.offHand && echestSlot == -1) {
               Command.sendMessage("<" + this.getDisplayName() + "> " + ChatFormatting.RED + "No Obsidian in hotbar disabling...");
               this.disable();
               return true;
            } else {
               this.isSneaking = EntityUtil.stopSneaking(this.isSneaking);
               if (mc.player.inventory.currentItem != this.lastHotbarSlot
                  && mc.player.inventory.currentItem != obbySlot
                  && mc.player.inventory.currentItem != echestSlot) {
                  this.lastHotbarSlot = mc.player.inventory.currentItem;
               }

               if (!this.startPos.equals(EntityUtil.getRoundedBlockPos(mc.player))) {
                  this.disable();
                  return true;
               } else {
                  return !this.timer.passedMs((long)this.delay.getValue().intValue());
               }
            }
         }
      }
   }

   private void placeBlock(BlockPos pos) {
      if (this.placements < this.blocksPerTick.getValue()) {
         int originalSlot = mc.player.inventory.currentItem;
         int obbySlot = InventoryUtil.findHotbarBlock(BlockObsidian.class);
         int eChestSot = InventoryUtil.findHotbarBlock(BlockEnderChest.class);
         if (obbySlot == -1 && eChestSot == -1) {
            this.toggle();
         }

         isPlacing = true;
         mc.player.inventory.currentItem = obbySlot == -1 ? eChestSot : obbySlot;
         mc.playerController.updateController();
         this.isSneaking = BlockUtil.placeBlock(
            pos, this.offHand ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND, this.rotate.getValue(), this.noGhost.getValue(), this.isSneaking
         );
         mc.player.inventory.currentItem = originalSlot;
         mc.playerController.updateController();
         this.didPlace = true;
         this.placements++;
      }
   }
}
