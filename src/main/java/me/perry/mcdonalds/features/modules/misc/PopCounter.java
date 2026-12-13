package me.perry.mcdonalds.features.modules.misc;

import java.util.HashMap;
import me.perry.mcdonalds.features.modules.Module;
import net.minecraft.entity.player.EntityPlayer;

public class PopCounter extends Module {
   public static HashMap<String, Integer> TotemPopContainer = new HashMap<>();
   private static PopCounter INSTANCE = new PopCounter();

   public PopCounter() {
      super("PopCounter", "Counts other players totem pops.", Module.Category.MISC, true, false, false);
      this.setInstance();
   }

   public static PopCounter getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new PopCounter();
      }

      return INSTANCE;
   }

   private void setInstance() {
      INSTANCE = this;
   }

   @Override
   public void onEnable() {
      TotemPopContainer.clear();
   }

   public void onDeath(EntityPlayer player) {
      if (TotemPopContainer.containsKey(player.getName())) {
         int l_Count = TotemPopContainer.get(player.getName());
         TotemPopContainer.remove(player.getName());
         if (l_Count != 1) {
            ;
         }
      }
   }

   public void onTotemPop(EntityPlayer player) {
      if (!fullNullCheck()) {
         if (!mc.player.equals(player)) {
            int l_Count = 1;
            if (TotemPopContainer.containsKey(player.getName())) {
               l_Count = TotemPopContainer.get(player.getName());
               TotemPopContainer.put(player.getName(), ++l_Count);
            } else {
               TotemPopContainer.put(player.getName(), l_Count);
            }

            if (l_Count != 1) {
               ;
            }
         }
      }
   }
}
