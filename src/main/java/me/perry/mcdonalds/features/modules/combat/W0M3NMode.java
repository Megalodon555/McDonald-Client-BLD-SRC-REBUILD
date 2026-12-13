package me.perry.mcdonalds.features.modules.combat;

import java.awt.Desktop;
import java.net.URI;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.Wrapper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent;

public class W0M3NMode extends Module {
   private final Setting<Integer> range = this.register(new Setting<>("Range", 20, 0, 50));

   public W0M3NMode() {
      super("InfiniteRangeCA", "Crazy module", Module.Category.COMBAT, true, false, false);
      Setting<W0M3NMode.mode> mode = this.register(new Setting<>("Bypass:", W0M3NMode.mode.CRYSTALPVPCC));
   }

   @Override
   public void onUpdate() {
      if (Wrapper.mc.world == null || Wrapper.mc.player == null) {
         this.disable();
      }
   }

   @Override
   public void onEnable() {
      if (Wrapper.mc.world != null && Wrapper.getPlayer() != null) {
         try {
            Desktop.getDesktop().browse(URI.create("https://www.youtube.com/watch?v=dQw4w9WgXcQ"));
         } catch (Exception var2) {
         }

         this.disable();
      }
   }

   @SubscribeEvent
   public void onClientDisconnect(ClientDisconnectionFromServerEvent event) {
      this.disable();
   }

   public static enum mode {
      CRYSTALPVPCC,
      ELITEANARCHY,
      CloudAnarchyCore;
   }
}
