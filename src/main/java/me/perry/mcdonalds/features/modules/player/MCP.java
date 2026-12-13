package me.perry.mcdonalds.features.modules.player;

import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.InventoryUtil;
import net.minecraft.init.Items;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.util.EnumHand;
import org.lwjgl.input.Mouse;

public class MCP extends Module {
   private Setting<MCP.Mode> mode = this.register(new Setting<>("Mode", MCP.Mode.MIDDLECLICK));
   private Setting<Boolean> stopRotation = this.register(new Setting<>("Rotation", true));
   private Setting<Integer> rotation = this.register(new Setting<>("Delay", 10, 0, 100, v -> this.stopRotation.getValue()));
   private boolean clicked = false;

   public MCP() {
      super("MCP", "Throws a pearl", Module.Category.PLAYER, false, false, false);
   }

   @Override
   public void onEnable() {
      if (!fullNullCheck() && this.mode.getValue() == MCP.Mode.TOGGLE) {
         this.throwPearl();
         this.disable();
      }
   }

   @Override
   public void onTick() {
      if (this.mode.getValue() == MCP.Mode.MIDDLECLICK) {
         if (Mouse.isButtonDown(2)) {
            if (!this.clicked) {
               this.throwPearl();
            }

            this.clicked = true;
         } else {
            this.clicked = false;
         }
      }
   }

   private void throwPearl() {
      int pearlSlot = InventoryUtil.findHotbarBlock(ItemEnderPearl.class);
      boolean offhand = mc.player.getHeldItemOffhand().getItem() == Items.ENDER_PEARL;
      if (pearlSlot != -1 || offhand) {
         int oldslot = mc.player.inventory.currentItem;
         if (!offhand) {
            InventoryUtil.switchToHotbarSlot(pearlSlot, false);
         }

         mc.playerController.processRightClick(mc.player, mc.world, offhand ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND);
         if (!offhand) {
            InventoryUtil.switchToHotbarSlot(oldslot, false);
         }
      }
   }

   public static enum Mode {
      TOGGLE,
      MIDDLECLICK;
   }
}
