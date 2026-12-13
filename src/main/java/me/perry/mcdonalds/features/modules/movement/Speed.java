package me.perry.mcdonalds.features.modules.movement;

import me.perry.mcdonalds.features.modules.Module;

public class Speed extends Module {
   public Speed() {
      super("Speed", "Speed.", Module.Category.MOVEMENT, true, true, false);
   }

   @Override
   public String getDisplayInfo() {
      return "Strafe";
   }
}
