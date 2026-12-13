package me.perry.mcdonalds.features.modules.render;

import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;

public class HandChams extends Module {
   private static HandChams INSTANCE = new HandChams();
   public Setting<HandChams.RenderMode> mode = this.register(new Setting<>("Mode", HandChams.RenderMode.SOLID));
   public Setting<Integer> red = this.register(new Setting<>("Red", 255, 0, 255));
   public Setting<Integer> green = this.register(new Setting<>("Green", 0, 0, 255));
   public Setting<Integer> blue = this.register(new Setting<>("Blue", 0, 0, 255));
   public Setting<Integer> alpha = this.register(new Setting<>("Alpha", 240, 0, 255));

   public HandChams() {
      super("HandChams", "Changes your hand color.", Module.Category.RENDER, false, false, false);
      this.setInstance();
   }

   public static HandChams getINSTANCE() {
      if (INSTANCE == null) {
         INSTANCE = new HandChams();
      }

      return INSTANCE;
   }

   private void setInstance() {
      INSTANCE = this;
   }

   public static enum RenderMode {
      SOLID,
      WIREFRAME;
   }
}
