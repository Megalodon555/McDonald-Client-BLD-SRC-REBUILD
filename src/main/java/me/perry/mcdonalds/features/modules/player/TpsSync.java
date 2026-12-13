package me.perry.mcdonalds.features.modules.player;

import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;

public class TpsSync extends Module {
   private static TpsSync INSTANCE = new TpsSync();
   public Setting<Boolean> attack = this.register(new Setting<>("Attack", Boolean.FALSE));
   public Setting<Boolean> mining = this.register(new Setting<>("Mine", Boolean.TRUE));

   public TpsSync() {
      super("TpsSync", "Syncs your client with the TPS.", Module.Category.PLAYER, true, true, false);
      this.setInstance();
   }

   public static TpsSync getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new TpsSync();
      }

      return INSTANCE;
   }

   private void setInstance() {
      INSTANCE = this;
   }
}
