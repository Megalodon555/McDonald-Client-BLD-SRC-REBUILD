package me.perry.mcdonalds.features.modules.misc;

import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.Util;

public class McDonaldsDupe extends Module {
   public Setting<String> discord = this.register(new Setting<>("Discord", "https://discord.gg/snDa88Vjfz"));

   public McDonaldsDupe() {
      super("Advertise", "Advertises McDonalds Client.", Module.Category.MISC, true, false, false);
   }

   @Override
   public void onEnable() {
      if (Util.mc.player != null) {
         Util.mc.player.sendChatMessage("Join McDonalds Client Today at: " + this.discord.getValueAsString() + "!");
      }

      this.disable();
   }
}
