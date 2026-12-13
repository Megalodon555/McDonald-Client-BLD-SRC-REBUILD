package me.perry.mcdonalds.features.modules.player;

import java.awt.Color;
import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.event.events.BlockEvent;
import me.perry.mcdonalds.event.events.Render3DEvent;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.BlockUtil;
import me.perry.mcdonalds.util.InventoryUtil;
import me.perry.mcdonalds.util.RenderUtil;
import me.perry.mcdonalds.util.Timer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.client.CPacketPlayerDigging;
import net.minecraft.network.play.client.CPacketPlayerDigging.Action;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Speedmine extends Module {
   private static Speedmine INSTANCE = new Speedmine();
   private final Timer timer = new Timer();
   public Setting<Speedmine.Mode> mode = this.register(new Setting<>("Mode", Speedmine.Mode.PACKET));
   public Setting<Float> damage = this.register(new Setting<>("Damage", 0.7F, 0.0F, 1.0F, v -> this.mode.getValue() == Speedmine.Mode.DAMAGE));
   public Setting<Boolean> webSwitch = this.register(new Setting<>("WebSwitch", false));
   public Setting<Boolean> doubleBreak = this.register(new Setting<>("DoubleBreak", false));
   public Setting<Boolean> render = this.register(new Setting<>("Render", false));
   public Setting<Boolean> box = this.register(new Setting<>("Box", false, v -> this.render.getValue()));
   private final Setting<Integer> boxAlpha = this.register(new Setting<>("BoxAlpha", 85, 0, 255, v -> this.box.getValue() && this.render.getValue()));
   public Setting<Boolean> outline = this.register(new Setting<>("Outline", true, v -> this.render.getValue()));
   private final Setting<Float> lineWidth = this.register(new Setting<>("Width", 1.0F, 0.1F, 5.0F, v -> this.outline.getValue() && this.render.getValue()));
   public BlockPos currentPos;
   public IBlockState currentBlockState;

   public Speedmine() {
      super("Speedmine", "Speeds up mining.", Module.Category.PLAYER, true, false, false);
      this.setInstance();
   }

   public static Speedmine getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new Speedmine();
      }

      return INSTANCE;
   }

   private void setInstance() {
      INSTANCE = this;
   }

   @Override
   public void onTick() {
      if (this.currentPos != null) {
         if (!mc.world.getBlockState(this.currentPos).equals(this.currentBlockState)
            || mc.world.getBlockState(this.currentPos).getBlock() == Blocks.AIR) {
            this.currentPos = null;
            this.currentBlockState = null;
         } else if (this.webSwitch.getValue()
            && this.currentBlockState.getBlock() == Blocks.WEB
            && mc.player.getHeldItemMainhand().getItem() instanceof ItemPickaxe) {
            InventoryUtil.switchToHotbarSlot(ItemSword.class, false);
         }
      }
   }

   @Override
   public void onUpdate() {
      if (!fullNullCheck()) {
         mc.playerController.blockHitDelay = 0;
      }
   }

   @Override
   public void onRender3D(Render3DEvent event) {
      if (this.render.getValue() && this.currentPos != null && this.currentBlockState.getBlock() == Blocks.OBSIDIAN) {
         Color color = new Color(
            this.timer.passedMs((long)((int)(2000.0F * McDonalds.serverManager.getTpsFactor()))) ? 0 : 255,
            this.timer.passedMs((long)((int)(2000.0F * McDonalds.serverManager.getTpsFactor()))) ? 255 : 0,
            0,
            255
         );
         RenderUtil.drawBoxESP(
            this.currentPos, color, false, color, this.lineWidth.getValue(), this.outline.getValue(), this.box.getValue(), this.boxAlpha.getValue(), false
         );
      }
   }

   @SubscribeEvent
   public void onBlockEvent(BlockEvent event) {
      if (!fullNullCheck()) {
         if (event.getStage() == 3 && mc.playerController.curBlockDamageMP > 0.1F) {
            mc.playerController.isHittingBlock = true;
         }

         if (event.getStage() == 4) {
            if (BlockUtil.canBreak(event.pos)) {
               mc.playerController.isHittingBlock = false;
               switch ((Speedmine.Mode)this.mode.getValue()) {
                  case PACKET:
                     if (this.currentPos == null) {
                        this.currentPos = event.pos;
                        this.currentBlockState = mc.world.getBlockState(this.currentPos);
                        this.timer.reset();
                     }

                     mc.player.swingArm(EnumHand.MAIN_HAND);
                     mc.player.connection.sendPacket(new CPacketPlayerDigging(Action.START_DESTROY_BLOCK, event.pos, event.facing));
                     mc.player.connection.sendPacket(new CPacketPlayerDigging(Action.STOP_DESTROY_BLOCK, event.pos, event.facing));
                     event.setCanceled(true);
                     break;
                  case DAMAGE:
                     if (mc.playerController.curBlockDamageMP >= this.damage.getValue()) {
                        mc.playerController.curBlockDamageMP = 1.0F;
                     }
                     break;
                  case INSTANT:
                     mc.player.swingArm(EnumHand.MAIN_HAND);
                     mc.player.connection.sendPacket(new CPacketPlayerDigging(Action.START_DESTROY_BLOCK, event.pos, event.facing));
                     mc.player.connection.sendPacket(new CPacketPlayerDigging(Action.STOP_DESTROY_BLOCK, event.pos, event.facing));
                     mc.playerController.onPlayerDestroyBlock(event.pos);
                     mc.world.setBlockToAir(event.pos);
               }
            }

            BlockPos above;
            if (this.doubleBreak.getValue()
               && BlockUtil.canBreak(above = event.pos.add(0, 1, 0))
               && mc.player.getDistance((double)above.getX(), (double)above.getY(), (double)above.getZ()) <= 5.0) {
               mc.player.swingArm(EnumHand.MAIN_HAND);
               mc.player.connection.sendPacket(new CPacketPlayerDigging(Action.START_DESTROY_BLOCK, above, event.facing));
               mc.player.connection.sendPacket(new CPacketPlayerDigging(Action.STOP_DESTROY_BLOCK, above, event.facing));
               mc.playerController.onPlayerDestroyBlock(above);
               mc.world.setBlockToAir(above);
            }
         }
      }
   }

   @Override
   public String getDisplayInfo() {
      return this.mode.currentEnumName();
   }

   public static enum Mode {
      PACKET,
      DAMAGE,
      INSTANT;
   }
}
