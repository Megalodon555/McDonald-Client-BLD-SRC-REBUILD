package me.perry.mcdonalds.features.modules.movement;

import me.perry.mcdonalds.event.events.MoveEvent;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Sprint extends Module {
   public Setting<Sprint.Mode> mode = this.register(new Setting<>("Mode", Sprint.Mode.INSTANT));
   private static Sprint INSTANCE = new Sprint();

   public Sprint() {
      super("Sprint", "Modifies sprinting", Module.Category.MOVEMENT, false, false, false);
      this.setInstance();
   }

   private void setInstance() {
      INSTANCE = this;
   }

   public static Sprint getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new Sprint();
      }

      return INSTANCE;
   }

   @SubscribeEvent
   public void onSprint(MoveEvent event) {
      if (event.getStage() == 1
         && this.mode.getValue() == Sprint.Mode.INSTANT
         && (mc.player.movementInput.moveForward != 0.0F || mc.player.movementInput.moveStrafe != 0.0F)) {
         event.setCanceled(true);
      }
   }

   @Override
   public void onUpdate() {
      switch ((Sprint.Mode)this.mode.getValue()) {
         case INSTANT:
            if ((
                  mc.gameSettings.keyBindForward.isKeyDown()
                     || mc.gameSettings.keyBindBack.isKeyDown()
                     || mc.gameSettings.keyBindLeft.isKeyDown()
                     || mc.gameSettings.keyBindRight.isKeyDown()
               )
               && !mc.player.isSneaking()
               && !mc.player.collidedHorizontally
               && !((float)mc.player.getFoodStats().getFoodLevel() <= 6.0F)) {
               mc.player.setSprinting(true);
            }
      }
   }

   @Override
   public void onDisable() {
      if (!nullCheck()) {
         mc.player.setSprinting(false);
      }
   }

   @Override
   public String getDisplayInfo() {
      return this.mode.currentEnumName();
   }

   public static enum Mode {
      INSTANT;
   }
}
