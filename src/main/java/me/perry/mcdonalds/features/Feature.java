package me.perry.mcdonalds.features;

import java.util.ArrayList;
import java.util.List;
import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.features.gui.McDonaldsGui;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.manager.TextManager;
import me.perry.mcdonalds.util.Util;

public class Feature implements Util {
   public List<Setting> settings = new ArrayList<>();
   public TextManager renderer = McDonalds.textManager;
   private String name;

   public Feature() {
   }

   public Feature(String name) {
      this.name = name;
   }

   public static boolean nullCheck() {
      return mc.player == null;
   }

   public static boolean fullNullCheck() {
      return mc.player == null || mc.world == null;
   }

   public String getName() {
      return this.name;
   }

   public List<Setting> getSettings() {
      return this.settings;
   }

   public boolean hasSettings() {
      return !this.settings.isEmpty();
   }

   public boolean isEnabled() {
      return this instanceof Module ? ((Module)this).isOn() : false;
   }

   public boolean isDisabled() {
      return !this.isEnabled();
   }

   public Setting register(Setting setting) {
      setting.setFeature(this);
      this.settings.add(setting);
      if (this instanceof Module && mc.currentScreen instanceof McDonaldsGui) {
         McDonaldsGui.getInstance().updateModule((Module)this);
      }

      return setting;
   }

   public void unregister(Setting settingIn) {
      ArrayList<Setting> removeList = new ArrayList<>();

      for (Setting setting : this.settings) {
         if (setting.equals(settingIn)) {
            removeList.add(setting);
         }
      }

      if (!removeList.isEmpty()) {
         this.settings.removeAll(removeList);
      }

      if (this instanceof Module && mc.currentScreen instanceof McDonaldsGui) {
         McDonaldsGui.getInstance().updateModule((Module)this);
      }
   }

   public Setting getSettingByName(String name) {
      for (Setting setting : this.settings) {
         if (setting.getName().equalsIgnoreCase(name)) {
            return setting;
         }
      }

      return null;
   }

   public void reset() {
      for (Setting setting : this.settings) {
         setting.setValue(setting.getDefaultValue());
      }
   }

   public void clearSettings() {
      this.settings = new ArrayList<>();
   }
}
