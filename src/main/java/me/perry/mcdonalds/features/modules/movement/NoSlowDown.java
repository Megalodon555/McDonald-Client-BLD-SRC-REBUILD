package me.perry.mcdonalds.features.modules.movement;

import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.event.events.KeyPressedEvent;
import me.perry.mcdonalds.event.events.PacketEvent;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreenOptionsSounds;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.network.play.client.CPacketEntityAction;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.network.play.client.CPacketPlayerDigging;
import net.minecraft.network.play.client.CPacketEntityAction.Action;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovementInput;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Keyboard;

public class NoSlowDown extends Module {
   public Setting<Boolean> guiMove = this.register(new Setting<>("GuiMove", true));
   public Setting<Boolean> noSlow = this.register(new Setting<>("NoSlow", true));
   public Setting<Boolean> soulSand = this.register(new Setting<>("SoulSand", true));
   public Setting<Boolean> strict = this.register(new Setting<>("Strict", false));
   public Setting<Boolean> sneakPacket = this.register(new Setting<>("SneakPacket", false));
   public Setting<Boolean> endPortal = this.register(new Setting<>("EndPortal", false));
   public Setting<Boolean> webs = this.register(new Setting<>("Webs", false));
   public final Setting<Double> webHorizontalFactor = this.register(new Setting<>("WebHSpeed", 2.0, 0.0, 100.0));
   public final Setting<Double> webVerticalFactor = this.register(new Setting<>("WebVSpeed", 2.0, 0.0, 100.0));
   private static NoSlowDown INSTANCE = new NoSlowDown();
   private boolean sneaking = false;
   private static KeyBinding[] keys = new KeyBinding[]{
      mc.gameSettings.keyBindForward,
      mc.gameSettings.keyBindBack,
      mc.gameSettings.keyBindLeft,
      mc.gameSettings.keyBindRight,
      mc.gameSettings.keyBindJump,
      mc.gameSettings.keyBindSprint
   };

   public NoSlowDown() {
      super("NoSlowDown", "Prevents you from getting slowed down.", Module.Category.MOVEMENT, true, false, false);
      this.setInstance();
   }

   private void setInstance() {
      INSTANCE = this;
   }

   public static NoSlowDown getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new NoSlowDown();
      }

      return INSTANCE;
   }

   @Override
   public void onUpdate() {
      if (this.guiMove.getValue()) {
         if (!(mc.currentScreen instanceof GuiOptions)
            && !(mc.currentScreen instanceof GuiVideoSettings)
            && !(mc.currentScreen instanceof GuiScreenOptionsSounds)
            && !(mc.currentScreen instanceof GuiContainer)
            && !(mc.currentScreen instanceof GuiIngameMenu)) {
            if (mc.currentScreen == null) {
               for (KeyBinding bind : keys) {
                  if (!Keyboard.isKeyDown(bind.getKeyCode())) {
                     KeyBinding.setKeyBindState(bind.getKeyCode(), false);
                  }
               }
            }
         } else {
            for (KeyBinding bindx : keys) {
               KeyBinding.setKeyBindState(bindx.getKeyCode(), Keyboard.isKeyDown(bindx.getKeyCode()));
            }
         }
      }

      if (this.webs.getValue()
         && McDonalds.moduleManager.getModuleByClass(Flight.class).isDisabled()
         && McDonalds.moduleManager.getModuleByClass(PacketFly.class).isDisabled()
         && mc.player.isInWeb) {
         EntityPlayerSP player = mc.player;
         player.motionX = player.motionX * this.webHorizontalFactor.getValue();
         EntityPlayerSP player2 = mc.player;
         player2.motionZ = player2.motionZ * this.webHorizontalFactor.getValue();
         EntityPlayerSP player3 = mc.player;
         player3.motionY = player3.motionY * this.webVerticalFactor.getValue();
      }

      Item item = mc.player.getActiveItemStack().getItem();
      if (this.sneaking && !mc.player.isHandActive() && this.sneakPacket.getValue()) {
         mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.STOP_SNEAKING));
         this.sneaking = false;
      }
   }

   @SubscribeEvent
   public void onUseItem(RightClickItem event) {
      Item item = mc.player.getHeldItem(event.getHand()).getItem();
      if ((item instanceof ItemFood || item instanceof ItemBow || item instanceof ItemPotion && this.sneakPacket.getValue()) && !this.sneaking) {
         mc.player.connection.sendPacket(new CPacketEntityAction(mc.player, Action.START_SNEAKING));
         this.sneaking = true;
      }
   }

   @SubscribeEvent
   public void onInput(InputUpdateEvent event) {
      if (this.noSlow.getValue() && mc.player.isHandActive() && !mc.player.isRiding()) {
         MovementInput movementInput = event.getMovementInput();
         movementInput.moveStrafe *= 5.0F;
         MovementInput movementInput2 = event.getMovementInput();
         movementInput2.moveForward *= 5.0F;
      }
   }

   @SubscribeEvent
   public void onKeyEvent(KeyPressedEvent event) {
      if (this.guiMove.getValue() && event.getStage() == 0 && !(mc.currentScreen instanceof GuiChat)) {
         event.info = event.pressed;
      }
   }

   @SubscribeEvent
   public void onPacket(PacketEvent.Send event) {
      if (event.getPacket() instanceof CPacketPlayer
         && this.strict.getValue()
         && this.noSlow.getValue()
         && mc.player.isHandActive()
         && !mc.player.isRiding()) {
         mc.player
            .connection
            .sendPacket(
               new CPacketPlayerDigging(
                  net.minecraft.network.play.client.CPacketPlayerDigging.Action.ABORT_DESTROY_BLOCK,
                  new BlockPos(
                     Math.floor(mc.player.posX), Math.floor(mc.player.posY), Math.floor(mc.player.posZ)
                  ),
                  EnumFacing.DOWN
               )
            );
      }
   }
}
