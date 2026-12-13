package me.perry.mcdonalds.features.modules.combat;

import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.util.Util;

public class SelfFill extends Module {
   public SelfFill() {
      super("SelfFill", "SelfFills yourself in a hole.", Module.Category.COMBAT, true, true, true);
   }

   @Override
   public void onEnable() {
      if (Util.mc.player != null) {
         this.disable();
      }
   }
}
