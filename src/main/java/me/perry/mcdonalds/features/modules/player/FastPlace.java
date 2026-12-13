package me.perry.mcdonalds.features.modules.player;

import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.util.InventoryUtil;
import net.minecraft.item.ItemExpBottle;

public class FastPlace extends Module {
   public FastPlace() {
      super("FastExp", "Fast everything.", Module.Category.PLAYER, true, false, false);
   }

   @Override
   public void onUpdate() {
      if (!fullNullCheck()) {
         if (InventoryUtil.holdingItem(ItemExpBottle.class)) {
            mc.rightClickDelayTimer = 0;
         }
      }
   }
}
