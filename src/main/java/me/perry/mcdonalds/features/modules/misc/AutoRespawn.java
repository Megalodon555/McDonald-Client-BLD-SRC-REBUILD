package me.perry.mcdonalds.features.modules.misc;

import me.perry.mcdonalds.features.command.Command;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class AutoRespawn extends Module {
   public Setting<Boolean> antiDeathScreen = this.register(new Setting<>("AntiDeathScreen", true));
   public Setting<Boolean> deathCoords = this.register(new Setting<>("DeathCoords", true));
   public Setting<Boolean> respawn = this.register(new Setting<>("Respawn", true));

   public AutoRespawn() {
      super("AutoRespawn", "Respawns you when you die.", Module.Category.MISC, true, false, false);
   }

   @SubscribeEvent
   public void onDisplayDeathScreen(GuiOpenEvent event) {
      if (event.getGui() instanceof GuiGameOver) {
         if (this.deathCoords.getValue() && event.getGui() instanceof GuiGameOver) {
            Command.sendMessage(
               String.format(
                  "You died at x %d y %d z %d", (int)mc.player.posX, (int)mc.player.posY, (int)mc.player.posZ
               )
            );
         }

         if (this.respawn.getValue() && mc.player.getHealth() <= 0.0F
            || this.antiDeathScreen.getValue() && mc.player.getHealth() > 0.0F) {
            event.setCanceled(true);
            mc.player.respawnPlayer();
         }
      }
   }
}
