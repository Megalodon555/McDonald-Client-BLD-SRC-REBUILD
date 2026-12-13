package me.perry.mcdonalds.manager;

import com.mojang.realmsclient.gui.ChatFormatting;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.event.events.Render2DEvent;
import me.perry.mcdonalds.event.events.Render3DEvent;
import me.perry.mcdonalds.features.Feature;
import me.perry.mcdonalds.features.gui.McDonaldsGui;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.modules.client.ClickGui;
import me.perry.mcdonalds.features.modules.client.FontMod;
import me.perry.mcdonalds.features.modules.client.HUD;
import me.perry.mcdonalds.features.modules.combat.AntiTrap;
import me.perry.mcdonalds.features.modules.combat.AutoArmor;
import me.perry.mcdonalds.features.modules.combat.AutoCrystal;
import me.perry.mcdonalds.features.modules.combat.AutoSelfAnvil;
import me.perry.mcdonalds.features.modules.combat.AutoTrap;
import me.perry.mcdonalds.features.modules.combat.AutoWeb;
import me.perry.mcdonalds.features.modules.combat.Criticals;
import me.perry.mcdonalds.features.modules.combat.HoleFiller;
import me.perry.mcdonalds.features.modules.combat.HoleFiller2;
import me.perry.mcdonalds.features.modules.combat.Killaura;
import me.perry.mcdonalds.features.modules.combat.Offhand;
import me.perry.mcdonalds.features.modules.combat.SelfFill;
import me.perry.mcdonalds.features.modules.combat.Selftrap;
import me.perry.mcdonalds.features.modules.combat.Surround;
import me.perry.mcdonalds.features.modules.combat.W0M3NMode;
import me.perry.mcdonalds.features.modules.misc.AutoGG;
import me.perry.mcdonalds.features.modules.misc.AutoRespawn;
import me.perry.mcdonalds.features.modules.misc.BetterPortals;
import me.perry.mcdonalds.features.modules.misc.BuildHeight;
import me.perry.mcdonalds.features.modules.misc.BuildHeight2;
import me.perry.mcdonalds.features.modules.misc.ChatModifier;
import me.perry.mcdonalds.features.modules.misc.ExtraTab;
import me.perry.mcdonalds.features.modules.misc.MCF;
import me.perry.mcdonalds.features.modules.misc.McDonaldsDupe;
import me.perry.mcdonalds.features.modules.misc.NoHandShake;
import me.perry.mcdonalds.features.modules.misc.NoHitBox;
import me.perry.mcdonalds.features.modules.misc.PearlNotify;
import me.perry.mcdonalds.features.modules.misc.PopCounter;
import me.perry.mcdonalds.features.modules.misc.ToolTips;
import me.perry.mcdonalds.features.modules.misc.Tracker;
import me.perry.mcdonalds.features.modules.misc.XCarry;
import me.perry.mcdonalds.features.modules.movement.Anchor;
import me.perry.mcdonalds.features.modules.movement.Flight;
import me.perry.mcdonalds.features.modules.movement.NoSlowDown;
import me.perry.mcdonalds.features.modules.movement.NoVoid;
import me.perry.mcdonalds.features.modules.movement.PacketFly;
import me.perry.mcdonalds.features.modules.movement.ReverseStep;
import me.perry.mcdonalds.features.modules.movement.Speed;
import me.perry.mcdonalds.features.modules.movement.Sprint;
import me.perry.mcdonalds.features.modules.movement.Step;
import me.perry.mcdonalds.features.modules.movement.Velocity;
import me.perry.mcdonalds.features.modules.player.Blink;
import me.perry.mcdonalds.features.modules.player.Burrow;
import me.perry.mcdonalds.features.modules.player.FakePlayer;
import me.perry.mcdonalds.features.modules.player.FastBow;
import me.perry.mcdonalds.features.modules.player.FastPlace;
import me.perry.mcdonalds.features.modules.player.Freecam;
import me.perry.mcdonalds.features.modules.player.LiquidInteract;
import me.perry.mcdonalds.features.modules.player.MCP;
import me.perry.mcdonalds.features.modules.player.MultiTask;
import me.perry.mcdonalds.features.modules.player.Quiver;
import me.perry.mcdonalds.features.modules.player.Replenish;
import me.perry.mcdonalds.features.modules.player.Speedmine;
import me.perry.mcdonalds.features.modules.player.TpsSync;
import me.perry.mcdonalds.features.modules.render.ArrowESP;
import me.perry.mcdonalds.features.modules.render.BlockHighlight;
import me.perry.mcdonalds.features.modules.render.ESP;
import me.perry.mcdonalds.features.modules.render.FullBright;
import me.perry.mcdonalds.features.modules.render.HandChams;
import me.perry.mcdonalds.features.modules.render.HoleESP;
import me.perry.mcdonalds.features.modules.render.NoRender;
import me.perry.mcdonalds.features.modules.render.Skeleton;
import me.perry.mcdonalds.features.modules.render.SmallShield;
import me.perry.mcdonalds.features.modules.render.Swing;
import me.perry.mcdonalds.features.modules.render.Trajectories;
import me.perry.mcdonalds.features.modules.render.ViewModel;
import me.perry.mcdonalds.features.modules.render.Wireframe;
import me.perry.mcdonalds.util.Util;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;

public class ModuleManager extends Feature {
   public ArrayList<Module> modules = new ArrayList<>();
   public List<Module> sortedModules = new ArrayList<>();
   public List<String> sortedModulesABC = new ArrayList<>();
   public ModuleManager.Animation animationThread;

   public void init() {
      this.modules.add(new ClickGui());
      this.modules.add(new FontMod());
      this.modules.add(new HUD());
      this.modules.add(new Offhand());
      this.modules.add(new Surround());
      this.modules.add(new AutoTrap());
      this.modules.add(new AutoCrystal());
      this.modules.add(new Killaura());
      this.modules.add(new Criticals());
      this.modules.add(new HoleFiller());
      this.modules.add(new AutoArmor());
      this.modules.add(new AutoSelfAnvil());
      this.modules.add(new SelfFill());
      this.modules.add(new HoleFiller2());
      this.modules.add(new W0M3NMode());
      this.modules.add(new AutoWeb());
      this.modules.add(new AntiTrap());
      this.modules.add(new Selftrap());
      this.modules.add(new ExtraTab());
      this.modules.add(new NoHandShake());
      this.modules.add(new BuildHeight());
      this.modules.add(new BuildHeight2());
      this.modules.add(new ChatModifier());
      this.modules.add(new MCF());
      this.modules.add(new PearlNotify());
      this.modules.add(new AutoGG());
      this.modules.add(new ToolTips());
      this.modules.add(new Tracker());
      this.modules.add(new NoHitBox());
      this.modules.add(new McDonaldsDupe());
      this.modules.add(new PopCounter());
      this.modules.add(new XCarry());
      this.modules.add(new BetterPortals());
      this.modules.add(new AutoRespawn());
      this.modules.add(new ReverseStep());
      this.modules.add(new NoVoid());
      this.modules.add(new Speed());
      this.modules.add(new Step());
      this.modules.add(new Flight());
      this.modules.add(new PacketFly());
      this.modules.add(new Anchor());
      this.modules.add(new NoSlowDown());
      this.modules.add(new Sprint());
      this.modules.add(new Velocity());
      this.modules.add(new Replenish());
      this.modules.add(new FakePlayer());
      this.modules.add(new TpsSync());
      this.modules.add(new MultiTask());
      this.modules.add(new MCP());
      this.modules.add(new LiquidInteract());
      this.modules.add(new Speedmine());
      this.modules.add(new FastPlace());
      this.modules.add(new Burrow());
      this.modules.add(new Blink());
      this.modules.add(new Freecam());
      this.modules.add(new Quiver());
      this.modules.add(new FastBow());
      this.modules.add(new BlockHighlight());
      this.modules.add(new HoleESP());
      this.modules.add(new Skeleton());
      this.modules.add(new Wireframe());
      this.modules.add(new SmallShield());
      this.modules.add(new HandChams());
      this.modules.add(new Trajectories());
      this.modules.add(new ESP());
      this.modules.add(new ArrowESP());
      this.modules.add(new ViewModel());
      this.modules.add(new NoRender());
      this.modules.add(new FullBright());
      this.modules.add(new Swing());
   }

   public Module getModuleByName(String name) {
      for (Module module : this.modules) {
         if (module.getName().equalsIgnoreCase(name)) {
            return module;
         }
      }

      return null;
   }

   public <T extends Module> T getModuleByClass(Class<T> clazz) {
      for (Module module : this.modules) {
         if (clazz.isInstance(module)) {
            return (T)module;
         }
      }

      return null;
   }

   public void enableModule(Class<Module> clazz) {
      Module module = this.getModuleByClass(clazz);
      if (module != null) {
         module.enable();
      }
   }

   public void disableModule(Class<Module> clazz) {
      Module module = this.getModuleByClass(clazz);
      if (module != null) {
         module.disable();
      }
   }

   public void enableModule(String name) {
      Module module = this.getModuleByName(name);
      if (module != null) {
         module.enable();
      }
   }

   public void disableModule(String name) {
      Module module = this.getModuleByName(name);
      if (module != null) {
         module.disable();
      }
   }

   public boolean isModuleEnabled(String name) {
      Module module = this.getModuleByName(name);
      return module != null && module.isOn();
   }

   public boolean isModuleEnabled(Class<Module> clazz) {
      Module module = this.getModuleByClass(clazz);
      return module != null && module.isOn();
   }

   public Module getModuleByDisplayName(String displayName) {
      for (Module module : this.modules) {
         if (module.getDisplayName().equalsIgnoreCase(displayName)) {
            return module;
         }
      }

      return null;
   }

   public ArrayList<Module> getEnabledModules() {
      ArrayList<Module> enabledModules = new ArrayList<>();

      for (Module module : this.modules) {
         if (module.isEnabled()) {
            enabledModules.add(module);
         }
      }

      return enabledModules;
   }

   public ArrayList<String> getEnabledModulesName() {
      ArrayList<String> enabledModules = new ArrayList<>();

      for (Module module : this.modules) {
         if (module.isEnabled() && module.isDrawn()) {
            enabledModules.add(module.getFullArrayString());
         }
      }

      return enabledModules;
   }

   public ArrayList<Module> getModulesByCategory(Module.Category category) {
      ArrayList<Module> modulesCategory = new ArrayList<>();
      this.modules.forEach(module -> {
         if (module.getCategory() == category) {
            modulesCategory.add(module);
         }
      });
      return modulesCategory;
   }

   public List<Module.Category> getCategories() {
      return Arrays.asList(Module.Category.values());
   }

   public void onLoad() {
      this.modules.stream().filter(Module::listening).forEach(MinecraftForge.EVENT_BUS::register);
      this.modules.forEach(Module::onLoad);
   }

   public void onUpdate() {
      this.modules.stream().filter(Feature::isEnabled).forEach(Module::onUpdate);
   }

   public void onTick() {
      this.modules.stream().filter(Feature::isEnabled).forEach(Module::onTick);
   }

   public void onRender2D(Render2DEvent event) {
      this.modules.stream().filter(Feature::isEnabled).forEach(module -> module.onRender2D(event));
   }

   public void onRender3D(Render3DEvent event) {
      this.modules.stream().filter(Feature::isEnabled).forEach(module -> module.onRender3D(event));
   }

   public void sortModules(boolean reverse) {
      this.sortedModules = this.getEnabledModules()
         .stream()
         .filter(Module::isDrawn)
         .sorted(Comparator.comparing(module -> this.renderer.getStringWidth(module.getFullArrayString()) * (reverse ? -1 : 1)))
         .collect(Collectors.toList());
   }

   public void sortModulesABC() {
      this.sortedModulesABC = new ArrayList<>(this.getEnabledModulesName());
      this.sortedModulesABC.sort(String.CASE_INSENSITIVE_ORDER);
   }

   public void onLogout() {
      this.modules.forEach(Module::onLogout);
   }

   public void onLogin() {
      this.modules.forEach(Module::onLogin);
   }

   public void onUnload() {
      this.modules.forEach(MinecraftForge.EVENT_BUS::unregister);
      this.modules.forEach(Module::onUnload);
   }

   public void onUnloadPost() {
      for (Module module : this.modules) {
         module.enabled.setValue(false);
      }
   }

   public void onKeyPressed(int eventKey) {
      if (eventKey != 0 && Keyboard.getEventKeyState() && !(mc.currentScreen instanceof McDonaldsGui)) {
         this.modules.forEach(module -> {
            if (module.getBind().getKey() == eventKey) {
               module.toggle();
            }
         });
      }
   }

   private class Animation extends Thread {
      public Module module;
      public float offset;
      public float vOffset;
      ScheduledExecutorService service = Executors.newSingleThreadScheduledExecutor();

      public Animation() {
         super("Animation");
      }

      @Override
      public void run() {
         if (HUD.getInstance().renderingMode.getValue() == HUD.RenderingMode.Length) {
            for (Module module : ModuleManager.this.sortedModules) {
               String text = module.getDisplayName()
                  + ChatFormatting.GRAY
                  + (module.getDisplayInfo() != null ? " [" + ChatFormatting.WHITE + module.getDisplayInfo() + ChatFormatting.GRAY + "]" : "");
               module.offset = (float)ModuleManager.this.renderer.getStringWidth(text) / HUD.getInstance().animationHorizontalTime.getValue().floatValue();
               module.vOffset = (float)ModuleManager.this.renderer.getFontHeight() / HUD.getInstance().animationVerticalTime.getValue().floatValue();
               if (module.isEnabled() && HUD.getInstance().animationHorizontalTime.getValue() != 1) {
                  if (module.arrayListOffset > module.offset && Util.mc.world != null) {
                     module.arrayListOffset = module.arrayListOffset - module.offset;
                     module.sliding = true;
                  }
               } else if (module.isDisabled() && HUD.getInstance().animationHorizontalTime.getValue() != 1) {
                  if (module.arrayListOffset < (float)ModuleManager.this.renderer.getStringWidth(text) && Util.mc.world != null) {
                     module.arrayListOffset = module.arrayListOffset + module.offset;
                     module.sliding = true;
                  } else {
                     module.sliding = false;
                  }
               }
            }
         } else {
            for (String e : ModuleManager.this.sortedModulesABC) {
               Module modulex = McDonalds.moduleManager.getModuleByName(e);
               String text = modulex.getDisplayName()
                  + ChatFormatting.GRAY
                  + (modulex.getDisplayInfo() != null ? " [" + ChatFormatting.WHITE + modulex.getDisplayInfo() + ChatFormatting.GRAY + "]" : "");
               modulex.offset = (float)ModuleManager.this.renderer.getStringWidth(text) / HUD.getInstance().animationHorizontalTime.getValue().floatValue();
               modulex.vOffset = (float)ModuleManager.this.renderer.getFontHeight() / HUD.getInstance().animationVerticalTime.getValue().floatValue();
               if (modulex.isEnabled() && HUD.getInstance().animationHorizontalTime.getValue() != 1) {
                  if (modulex.arrayListOffset > modulex.offset && Util.mc.world != null) {
                     modulex.arrayListOffset = modulex.arrayListOffset - modulex.offset;
                     modulex.sliding = true;
                  }
               } else if (modulex.isDisabled() && HUD.getInstance().animationHorizontalTime.getValue() != 1) {
                  if (modulex.arrayListOffset < (float)ModuleManager.this.renderer.getStringWidth(text) && Util.mc.world != null) {
                     modulex.arrayListOffset = modulex.arrayListOffset + modulex.offset;
                     modulex.sliding = true;
                  } else {
                     modulex.sliding = false;
                  }
               }
            }
         }
      }

      @Override
      public void start() {
         System.out.println("Starting animation thread.");
         this.service.scheduleAtFixedRate(this, 0L, 1L, TimeUnit.MILLISECONDS);
      }
   }
}
