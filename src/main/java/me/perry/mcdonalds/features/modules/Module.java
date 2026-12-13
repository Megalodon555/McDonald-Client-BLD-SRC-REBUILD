package me.perry.mcdonalds.features.modules;

import com.mojang.realmsclient.gui.ChatFormatting;
import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.event.events.ClientEvent;
import me.perry.mcdonalds.event.events.Render2DEvent;
import me.perry.mcdonalds.event.events.Render3DEvent;
import me.perry.mcdonalds.features.Feature;
import me.perry.mcdonalds.features.command.Command;
import me.perry.mcdonalds.features.modules.client.HUD;
import me.perry.mcdonalds.features.setting.Bind;
import me.perry.mcdonalds.features.setting.Setting;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.common.MinecraftForge;

public class Module extends Feature {
   private final String description;
   private final Module.Category category;
   public Setting<Boolean> enabled = this.register(new Setting<>("Enabled", false));
   public Setting<Boolean> drawn = this.register(new Setting<>("Drawn", true));
   public Setting<Bind> bind = this.register(new Setting<>("Keybind", new Bind(-1)));
   public Setting<String> displayName;
   public boolean hasListener;
   public boolean alwaysListening;
   public boolean hidden;
   public float arrayListOffset = 0.0F;
   public float arrayListVOffset = 0.0F;
   public float offset;
   public float vOffset;
   public boolean sliding;

   public Module(String name, String description, Module.Category category, boolean hasListener, boolean hidden, boolean alwaysListening) {
      super(name);
      this.displayName = this.register(new Setting<>("DisplayName", name));
      this.description = description;
      this.category = category;
      this.hasListener = hasListener;
      this.hidden = hidden;
      this.alwaysListening = alwaysListening;
   }

   public boolean isSliding() {
      return this.sliding;
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void onToggle() {
   }

   public void onLoad() {
   }

   public void onTick() {
   }

   public void onLogin() {
   }

   public void onLogout() {
   }

   public void onUpdate() {
   }

   public void onRender2D(Render2DEvent event) {
   }

   public void onRender3D(Render3DEvent event) {
   }

   public void onUnload() {
   }

   public String getDisplayInfo() {
      return null;
   }

   public boolean isOn() {
      return this.enabled.getValue();
   }

   public boolean isOff() {
      return !this.enabled.getValue();
   }

   public void setEnabled(boolean enabled) {
      if (enabled) {
         this.enable();
      } else {
         this.disable();
      }
   }

   public void enable() {
      this.enabled.setValue(Boolean.TRUE);
      this.onToggle();
      this.onEnable();
      if (HUD.getInstance().notifyToggles.getValue()) {
         TextComponentString text = new TextComponentString(
            McDonalds.commandManager.getClientMessage() + " " + ChatFormatting.GREEN + this.getDisplayName() + " toggled on."
         );
         mc.ingameGUI.getChatGUI().printChatMessageWithOptionalDeletion(text, 1);
      }

      if (this.isOn() && this.hasListener && !this.alwaysListening) {
         MinecraftForge.EVENT_BUS.register(this);
      }
   }

   public void disable() {
      if (this.hasListener && !this.alwaysListening) {
         MinecraftForge.EVENT_BUS.unregister(this);
      }

      this.enabled.setValue(false);
      if (HUD.getInstance().notifyToggles.getValue()) {
         TextComponentString text = new TextComponentString(
            McDonalds.commandManager.getClientMessage() + " " + ChatFormatting.RED + this.getDisplayName() + " toggled off."
         );
         mc.ingameGUI.getChatGUI().printChatMessageWithOptionalDeletion(text, 1);
      }

      this.onToggle();
      this.onDisable();
   }

   public void toggle() {
      ClientEvent event = new ClientEvent(!this.isEnabled() ? 1 : 0, this);
      MinecraftForge.EVENT_BUS.post(event);
      if (!event.isCanceled()) {
         this.setEnabled(!this.isEnabled());
      }
   }

   public String getDisplayName() {
      return this.displayName.getValue();
   }

   public void setDisplayName(String name) {
      Module module = McDonalds.moduleManager.getModuleByDisplayName(name);
      Module originalModule = McDonalds.moduleManager.getModuleByName(name);
      if (module == null && originalModule == null) {
         Command.sendMessage(this.getDisplayName() + ", name: " + this.getName() + ", has been renamed to: " + name);
         this.displayName.setValue(name);
      } else {
         Command.sendMessage(ChatFormatting.RED + "A module of this name already exists.");
      }
   }

   public String getDescription() {
      return this.description;
   }

   public boolean isDrawn() {
      return this.drawn.getValue();
   }

   public void setDrawn(boolean drawn) {
      this.drawn.setValue(drawn);
   }

   public Module.Category getCategory() {
      return this.category;
   }

   public String getInfo() {
      return null;
   }

   public Bind getBind() {
      return this.bind.getValue();
   }

   public void setBind(int key) {
      this.bind.setValue(new Bind(key));
   }

   public boolean listening() {
      return this.hasListener && this.isOn() || this.alwaysListening;
   }

   public String getFullArrayString() {
      return this.getDisplayName()
         + ChatFormatting.GRAY
         + (this.getDisplayInfo() != null ? " [" + ChatFormatting.WHITE + this.getDisplayInfo() + ChatFormatting.GRAY + "]" : "");
   }

   public static enum Category {
      COMBAT("Combat"),
      MISC("Misc"),
      RENDER("Render"),
      MOVEMENT("Movement"),
      PLAYER("Player"),
      CLIENT("Client");

      private final String name;

      private Category(String name) {
         this.name = name;
      }

      public String getName() {
         return this.name;
      }
   }
}
