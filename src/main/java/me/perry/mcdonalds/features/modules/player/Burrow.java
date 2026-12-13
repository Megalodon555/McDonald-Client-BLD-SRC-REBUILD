package me.perry.mcdonalds.features.modules.player;

import me.perry.mcdonalds.features.command.Command;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.BurrowUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.BlockObsidian;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.CPacketEntityAction;
import net.minecraft.network.play.client.CPacketEntityAction.Action;
import net.minecraft.network.play.client.CPacketPlayer.Position;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

public class Burrow extends Module {
   private final Setting<Integer> offset = this.register(new Setting<>("Offset", 3, -5, 5));
   private final Setting<Boolean> rotate = this.register(new Setting<>("Rotate", false));
   private final Setting<Burrow.Mode> mode = this.register(new Setting<>("Mode", Burrow.Mode.OBBY));
   private BlockPos originalPos;
   private int oldSlot = -1;
   Block returnBlock = null;

   public Burrow() {
      super("Burrow", "TPs you into a block", Module.Category.PLAYER, true, false, false);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.originalPos = new BlockPos(mc.player.posX, mc.player.posY, mc.player.posZ);
      switch ((Burrow.Mode)this.mode.getValue()) {
         case OBBY:
            this.returnBlock = Blocks.OBSIDIAN;
            break;
         case ECHEST:
            this.returnBlock = Blocks.ENDER_CHEST;
            break;
         case EABypass:
            this.returnBlock = Blocks.CHEST;
      }

      if (!mc.world
            .getBlockState(new BlockPos(mc.player.posX, mc.player.posY, mc.player.posZ))
            .getBlock()
            .equals(this.returnBlock)
         && !this.intersectsWithEntity(this.originalPos)) {
         this.oldSlot = mc.player.inventory.currentItem;
      } else {
         this.toggle();
      }
   }

   @Override
   public void onUpdate() {
      switch ((Burrow.Mode)this.mode.getValue()) {
         case OBBY:
            if (BurrowUtil.findHotbarBlock(BlockObsidian.class) == -1) {
               Command.sendMessage("Can't find obby in hotbar!");
               this.toggle();
            }
            break;
         case ECHEST:
            if (BurrowUtil.findHotbarBlock(BlockEnderChest.class) == -1) {
               Command.sendMessage("Can't find echest in hotbar!");
               this.toggle();
            }
            break;
         case EABypass:
            if (BurrowUtil.findHotbarBlock(BlockChest.class) == -1) {
               Command.sendMessage("Can't find chest in hotbar!");
               this.toggle();
            }
      }

      BurrowUtil.switchToSlot(
         this.mode.getValue() == Burrow.Mode.OBBY
            ? BurrowUtil.findHotbarBlock(BlockObsidian.class)
            : (this.mode.getValue() == Burrow.Mode.ECHEST ? BurrowUtil.findHotbarBlock(BlockEnderChest.class) : BurrowUtil.findHotbarBlock(BlockChest.class))
      );
      mc.player
         .connection
         .sendPacket(new Position(mc.player.posX, mc.player.posY + 0.41999998688698, mc.player.posZ, true));
      mc.player
         .connection
         .sendPacket(new Position(mc.player.posX, mc.player.posY + 0.7531999805211997, mc.player.posZ, true));
      mc.player
         .connection
         .sendPacket(new Position(mc.player.posX, mc.player.posY + 1.00133597911214, mc.player.posZ, true));
      mc.player
         .connection
         .sendPacket(new Position(mc.player.posX, mc.player.posY + 1.16610926093821, mc.player.posZ, true));
      BurrowUtil.placeBlock(this.originalPos, EnumHand.MAIN_HAND, this.rotate.getValue(), true, false);
      mc.player
         .connection
         .sendPacket(
            new Position(
               mc.player.posX,
               mc.player.posY + (double)this.offset.getValue().intValue(),
               mc.player.posZ,
               false
            )
         );
      mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.STOP_SNEAKING));
      mc.player.setSneaking(false);
      BurrowUtil.switchToSlot(this.oldSlot);
      this.toggle();
   }

   private boolean intersectsWithEntity(BlockPos pos) {
      for (Entity entity : mc.world.loadedEntityList) {
         if (!entity.equals(mc.player) && !(entity instanceof EntityItem) && new AxisAlignedBB(pos).intersects(entity.getEntityBoundingBox())) {
            return true;
         }
      }

      return false;
   }

   public static enum Mode {
      OBBY,
      ECHEST,
      EABypass;
   }
}
