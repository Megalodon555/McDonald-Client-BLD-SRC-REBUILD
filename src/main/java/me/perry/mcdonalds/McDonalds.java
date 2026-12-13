package me.perry.mcdonalds;

import me.perry.mcdonalds.manager.ColorManager;
import me.perry.mcdonalds.manager.CommandManager;
import me.perry.mcdonalds.manager.ConfigManager;
import me.perry.mcdonalds.manager.EventManager;
import me.perry.mcdonalds.manager.FileManager;
import me.perry.mcdonalds.manager.FriendManager;
import me.perry.mcdonalds.manager.HoleManager;
import me.perry.mcdonalds.manager.InventoryManager;
import me.perry.mcdonalds.manager.ModuleManager;
import me.perry.mcdonalds.manager.PacketManager;
import me.perry.mcdonalds.manager.PositionManager;
import me.perry.mcdonalds.manager.PotionManager;
import me.perry.mcdonalds.manager.ReloadManager;
import me.perry.mcdonalds.manager.RotationManager;
import me.perry.mcdonalds.manager.ServerManager;
import me.perry.mcdonalds.manager.SpeedManager;
import me.perry.mcdonalds.manager.TextManager;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.Display;

@Mod(
   modid = "mcdonalds client",
   name = "McDonalds Client",
   version = "1.1.7"
)
public class McDonalds {
   public static final String MODID = "mcdonalds";
   public static final String MODNAME = "McDonalds Client";
   public static final String MODVER = "1.1.7";
   public static final Logger LOGGER = LogManager.getLogger("McDonalds Client");
   public static CommandManager commandManager;
   public static FriendManager friendManager;
   public static ModuleManager moduleManager;
   public static PacketManager packetManager;
   public static ColorManager colorManager;
   public static HoleManager holeManager;
   public static InventoryManager inventoryManager;
   public static PotionManager potionManager;
   public static RotationManager rotationManager;
   public static PositionManager positionManager;
   public static SpeedManager speedManager;
   public static ReloadManager reloadManager;
   public static FileManager fileManager;
   public static ConfigManager configManager;
   public static ServerManager serverManager;
   public static EventManager eventManager;
   public static TextManager textManager;
   @Instance
   public static McDonalds INSTANCE;
   private static boolean unloaded = false;

   public static void load() {
      LOGGER.info("\n\nLoading McDonalds Client by zPrestige_ & ad6q (Rebuild by Keplerqq)");
      unloaded = false;
      if (reloadManager != null) {
         reloadManager.unload();
         reloadManager = null;
      }

      textManager = new TextManager();
      commandManager = new CommandManager();
      friendManager = new FriendManager();
      moduleManager = new ModuleManager();
      rotationManager = new RotationManager();
      packetManager = new PacketManager();
      eventManager = new EventManager();
      speedManager = new SpeedManager();
      potionManager = new PotionManager();
      inventoryManager = new InventoryManager();
      serverManager = new ServerManager();
      fileManager = new FileManager();
      colorManager = new ColorManager();
      positionManager = new PositionManager();
      configManager = new ConfigManager();
      holeManager = new HoleManager();
      LOGGER.info("Managers loaded.");
      moduleManager.init();
      LOGGER.info("Modules loaded.");
      configManager.init();
      eventManager.init();
      LOGGER.info("EventManager loaded.");
      textManager.init(true);
      moduleManager.onLoad();
      LOGGER.info("McDonalds Client successfully loaded!\n");
   }

   public static void unload(boolean unload) {
      LOGGER.info("\n\nUnloading McDonalds Client by zPrestige_ & ad6q (Rebuild by Keplerqq)");
      if (unload) {
         reloadManager = new ReloadManager();
         reloadManager.init(commandManager != null ? commandManager.getPrefix() : ".");
      }

      onUnload();
      eventManager = null;
      friendManager = null;
      speedManager = null;
      holeManager = null;
      positionManager = null;
      rotationManager = null;
      configManager = null;
      commandManager = null;
      colorManager = null;
      serverManager = null;
      fileManager = null;
      potionManager = null;
      inventoryManager = null;
      moduleManager = null;
      textManager = null;
      LOGGER.info("McDonalds Client unloaded!\n");
   }

   public static void reload() {
      unload(false);
      load();
   }

   public static void onUnload() {
      if (!unloaded) {
         eventManager.onUnload();
         moduleManager.onUnload();
         configManager.saveConfig(configManager.config.replaceFirst("McDonalds/", ""));
         moduleManager.onUnloadPost();
         unloaded = true;
      }
   }

   @EventHandler
   public void preInit(FMLPreInitializationEvent event) {
      LOGGER.info("McDonalds Client");
   }

   @EventHandler
   public void init(FMLInitializationEvent event) {
      Display.setTitle("McDonalds Client v1.1.7");
      load();
   }
}
