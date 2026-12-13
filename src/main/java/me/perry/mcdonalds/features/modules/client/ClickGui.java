package me.perry.mcdonalds.features.modules.client;

import com.mojang.realmsclient.gui.ChatFormatting;
import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.event.events.ClientEvent;
import me.perry.mcdonalds.features.command.Command;
import me.perry.mcdonalds.features.gui.McDonaldsGui;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.Util;
import net.minecraft.client.settings.GameSettings.Options;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ClickGui extends Module {
   private static ClickGui INSTANCE = new ClickGui();
   public Setting<String> prefix = this.register(new Setting<>("Prefix", ":"));
   public Setting<Boolean> customFov = this.register(new Setting<>("CustomFov", false));
   public Setting<Float> fov = this.register(new Setting<>("Fov", 150.0F, -180.0F, 180.0F));
   public Setting<Integer> red = this.register(new Setting<>("Red", 255, 0, 255));
   public Setting<Integer> green = this.register(new Setting<>("Green", 255, 0, 255));
   public Setting<Integer> blue = this.register(new Setting<>("Blue", 0, 0, 255));
   public Setting<Integer> hoverAlpha = this.register(new Setting<>("Alpha", 240, 0, 240));
   public Setting<Integer> topRed = this.register(new Setting<>("SecondRed", 255, 0, 255));
   public Setting<Integer> topGreen = this.register(new Setting<>("SecondGreen", 255, 0, 255));
   public Setting<Integer> topBlue = this.register(new Setting<>("SecondBlue", 0, 0, 255));
   public Setting<Integer> alpha = this.register(new Setting<>("HoverAlpha", 240, 0, 240));
   public Setting<Boolean> rainbow = this.register(new Setting<>("Rainbow", false));
   public Setting<ClickGui.rainbowMode> rainbowModeHud = this.register(new Setting<>("HRainbowMode", ClickGui.rainbowMode.Static, v -> this.rainbow.getValue()));
   public Setting<ClickGui.rainbowModeArray> rainbowModeA = this.register(
      new Setting<>("ARainbowMode", ClickGui.rainbowModeArray.Static, v -> this.rainbow.getValue())
   );
   public Setting<Integer> rainbowHue = this.register(new Setting<>("Delay", 240, 0, 600, v -> this.rainbow.getValue()));
   public Setting<Float> rainbowBrightness = this.register(new Setting<>("Brightness ", 150.0F, 1.0F, 255.0F, v -> this.rainbow.getValue()));
   public Setting<Float> rainbowSaturation = this.register(new Setting<>("Saturation", 150.0F, 1.0F, 255.0F, v -> this.rainbow.getValue()));
   private McDonaldsGui click;

   public ClickGui() {
      super("Clickgui", "Clickgui", Module.Category.CLIENT, true, false, false);
      this.setBind(24);
      this.setDrawn(false);
      INSTANCE = this;
   }

   public static ClickGui getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new ClickGui();
      }

      return INSTANCE;
   }

   private void setInstance() {
      INSTANCE = this;
   }

   @Override
   public void onUpdate() {
      if (this.customFov.getValue()) {
         mc.gameSettings.setOptionFloatValue(Options.FOV, this.fov.getValue());
      }
   }

   @SubscribeEvent
   public void onSettingChange(ClientEvent event) {
      if (event.getStage() == 2 && event.getSetting().getFeature().equals(this)) {
         if (event.getSetting().equals(this.prefix)) {
            McDonalds.commandManager.setPrefix(this.prefix.getPlannedValue());
            Command.sendMessage("Prefix set to " + ChatFormatting.DARK_GRAY + McDonalds.commandManager.getPrefix());
         }

         McDonalds.colorManager
            .setColor(this.red.getPlannedValue(), this.green.getPlannedValue(), this.blue.getPlannedValue(), this.hoverAlpha.getPlannedValue());
      }
   }

   @Override
   public void onEnable() {
      Util.mc.displayGuiScreen(McDonaldsGui.getClickGui());
   }

   @Override
   public void onLoad() {
      McDonalds.colorManager.setColor(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.hoverAlpha.getValue());
      McDonalds.commandManager.setPrefix(this.prefix.getValue());
   }

   @Override
   public void onTick() {
      if (!(mc.currentScreen instanceof McDonaldsGui)) {
         this.disable();
      }
   }

   public static enum rainbowMode {
      Static,
      Sideway;
   }

   public static enum rainbowModeArray {
      Static,
      Up;
   }
}
