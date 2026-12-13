package me.perry.mcdonalds.features.modules.render;

import me.perry.mcdonalds.features.modules.Module;

public class FullBright extends Module {
   float oldBrightness;

   public FullBright() {
      super("Fullbright", "Permanent brightness", Module.Category.RENDER, true, false, false);
   }

   @Override
   public void onEnable() {
      this.oldBrightness = mc.gameSettings.gammaSetting;
      mc.gameSettings.gammaSetting = 1000.0F;
   }

   @Override
   public void onDisable() {
      mc.gameSettings.gammaSetting = this.oldBrightness;
   }

   @Override
   public void onUpdate() {
      if (mc.gameSettings.gammaSetting != 1000.0F) {
         mc.gameSettings.gammaSetting = 1000.0F;
      }
   }
}
