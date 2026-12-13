package me.perry.mcdonalds.features.modules.render;

import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;

public class ViewModel extends Module {
   public Setting<Float> sizeX = this.register(new Setting<>("Size-X", 1.0F, 0.0F, 2.0F));
   public Setting<Float> sizeY = this.register(new Setting<>("Size-Y", 1.0F, 0.0F, 2.0F));
   public Setting<Float> sizeZ = this.register(new Setting<>("Size-X", 1.0F, 0.0F, 2.0F));
   public Setting<Float> rotationX = this.register(new Setting<>("Rotation-X", 0.0F, 0.0F, 1.0F));
   public Setting<Float> rotationY = this.register(new Setting<>("Rotation-Y", 0.0F, 0.0F, 1.0F));
   public Setting<Float> rotationZ = this.register(new Setting<>("Rotation-Z", 0.0F, 0.0F, 1.0F));
   public Setting<Float> positionX = this.register(new Setting<>("Position-X", 0.0F, -2.0F, 2.0F));
   public Setting<Float> positionY = this.register(new Setting<>("Position-Y", 0.0F, -2.0F, 2.0F));
   public Setting<Float> positionZ = this.register(new Setting<>("Position-Z", 0.0F, -2.0F, 2.0F));
   public Setting<Float> itemFOV;
   private static ViewModel INSTANCE = new ViewModel();

   public ViewModel() {
      super("Viewmodel", "Changes to the viewmodel.", Module.Category.RENDER, false, false, false);
      this.setInstance();
   }

   private void setInstance() {
      INSTANCE = this;
   }

   public static ViewModel getINSTANCE() {
      if (INSTANCE == null) {
         INSTANCE = new ViewModel();
      }

      return INSTANCE;
   }
}
