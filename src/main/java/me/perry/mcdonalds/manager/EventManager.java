package me.perry.mcdonalds.manager;

import com.google.common.base.Strings;
import com.mojang.realmsclient.gui.ChatFormatting;
import java.util.Objects;
import java.util.UUID;
import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.event.events.ConnectionEvent;
import me.perry.mcdonalds.event.events.DeathEvent;
import me.perry.mcdonalds.event.events.PacketEvent;
import me.perry.mcdonalds.event.events.Render2DEvent;
import me.perry.mcdonalds.event.events.Render3DEvent;
import me.perry.mcdonalds.event.events.TotemPopEvent;
import me.perry.mcdonalds.event.events.UpdateWalkingPlayerEvent;
import me.perry.mcdonalds.features.Feature;
import me.perry.mcdonalds.features.command.Command;
import me.perry.mcdonalds.features.modules.client.HUD;
import me.perry.mcdonalds.features.modules.misc.PopCounter;
import me.perry.mcdonalds.util.Timer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.SPacketEntityStatus;
import net.minecraft.network.play.server.SPacketPlayerListItem;
import net.minecraft.network.play.server.SPacketTimeUpdate;
import net.minecraft.network.play.server.SPacketPlayerListItem.Action;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Post;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Text;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent.KeyInputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.ClientTickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientConnectedToServerEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent;
import org.lwjgl.input.Keyboard;

public class EventManager extends Feature {
   private final Timer logoutTimer = new Timer();

   public void init() {
      MinecraftForge.EVENT_BUS.register(this);
   }

   public void onUnload() {
      MinecraftForge.EVENT_BUS.unregister(this);
   }

   @SubscribeEvent
   public void onUpdate(LivingUpdateEvent event) {
      if (!fullNullCheck() && event.getEntity().getEntityWorld().isRemote && event.getEntityLiving().equals(mc.player)) {
         McDonalds.inventoryManager.update();
         McDonalds.moduleManager.onUpdate();
         if (HUD.getInstance().renderingMode.getValue() == HUD.RenderingMode.Length) {
            McDonalds.moduleManager.sortModules(true);
         } else {
            McDonalds.moduleManager.sortModulesABC();
         }
      }
   }

   @SubscribeEvent
   public void onClientConnect(ClientConnectedToServerEvent event) {
      this.logoutTimer.reset();
      McDonalds.moduleManager.onLogin();
   }

   @SubscribeEvent
   public void onClientDisconnect(ClientDisconnectionFromServerEvent event) {
      McDonalds.moduleManager.onLogout();
   }

   @SubscribeEvent
   public void onTick(ClientTickEvent event) {
      if (!fullNullCheck()) {
         McDonalds.moduleManager.onTick();

         for (EntityPlayer player : mc.world.playerEntities) {
            if (player != null && !(player.getHealth() > 0.0F)) {
               MinecraftForge.EVENT_BUS.post(new DeathEvent(player));
               PopCounter.getInstance().onDeath(player);
            }
         }
      }
   }

   @SubscribeEvent
   public void onUpdateWalkingPlayer(UpdateWalkingPlayerEvent event) {
      if (!fullNullCheck()) {
         if (event.getStage() == 0) {
            McDonalds.speedManager.updateValues();
            McDonalds.rotationManager.updateRotations();
            McDonalds.positionManager.updatePosition();
         }

         if (event.getStage() == 1) {
            McDonalds.rotationManager.restoreRotations();
            McDonalds.positionManager.restorePosition();
         }
      }
   }

   @SubscribeEvent
   public void onPacketReceive(PacketEvent.Receive event) {
      if (event.getStage() == 0) {
         McDonalds.serverManager.onPacketReceived();
         if (event.getPacket() instanceof SPacketEntityStatus) {
            SPacketEntityStatus packet = event.getPacket();
            if (packet.getOpCode() == 35 && packet.getEntity(mc.world) instanceof EntityPlayer) {
               EntityPlayer player = (EntityPlayer)packet.getEntity(mc.world);
               MinecraftForge.EVENT_BUS.post(new TotemPopEvent(player));
               PopCounter.getInstance().onTotemPop(player);
            }
         }

         if (event.getPacket() instanceof SPacketPlayerListItem && !fullNullCheck() && this.logoutTimer.passedS(1.0)) {
            SPacketPlayerListItem packet = event.getPacket();
            if (!Action.ADD_PLAYER.equals(packet.getAction()) && !Action.REMOVE_PLAYER.equals(packet.getAction())) {
               return;
            }

            packet.getEntries()
               .stream()
               .filter(Objects::nonNull)
               .filter(data -> !Strings.isNullOrEmpty(data.getProfile().getName()) || data.getProfile().getId() != null)
               .forEach(data -> {
                  UUID id = data.getProfile().getId();
                  switch (packet.getAction()) {
                     case ADD_PLAYER:
                        String name = data.getProfile().getName();
                        MinecraftForge.EVENT_BUS.post(new ConnectionEvent(0, id, name));
                        break;
                     case REMOVE_PLAYER:
                        EntityPlayer entity = mc.world.getPlayerEntityByUUID(id);
                        if (entity != null) {
                           String logoutName = entity.getName();
                           MinecraftForge.EVENT_BUS.post(new ConnectionEvent(1, entity, id, logoutName));
                        } else {
                           MinecraftForge.EVENT_BUS.post(new ConnectionEvent(2, id, null));
                        }
                  }
               });
         }

         if (event.getPacket() instanceof SPacketTimeUpdate) {
            McDonalds.serverManager.update();
         }
      }
   }

   @SubscribeEvent
   public void onWorldRender(RenderWorldLastEvent event) {
      if (!event.isCanceled()) {
         mc.mcProfiler.startSection("mcdonalds");
         GlStateManager.disableTexture2D();
         GlStateManager.enableBlend();
         GlStateManager.disableAlpha();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.shadeModel(7425);
         GlStateManager.disableDepth();
         GlStateManager.glLineWidth(1.0F);
         Render3DEvent render3dEvent = new Render3DEvent(event.getPartialTicks());
         McDonalds.moduleManager.onRender3D(render3dEvent);
         GlStateManager.glLineWidth(1.0F);
         GlStateManager.shadeModel(7424);
         GlStateManager.disableBlend();
         GlStateManager.enableAlpha();
         GlStateManager.enableTexture2D();
         GlStateManager.enableDepth();
         GlStateManager.enableCull();
         GlStateManager.enableCull();
         GlStateManager.depthMask(true);
         GlStateManager.enableTexture2D();
         GlStateManager.enableBlend();
         GlStateManager.enableDepth();
         mc.mcProfiler.endSection();
      }
   }

   @SubscribeEvent
   public void renderHUD(Post event) {
      if (event.getType() == ElementType.HOTBAR) {
         McDonalds.textManager.updateResolution();
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOW
   )
   public void onRenderGameOverlayEvent(Text event) {
      if (event.getType().equals(ElementType.TEXT)) {
         ScaledResolution resolution = new ScaledResolution(mc);
         Render2DEvent render2DEvent = new Render2DEvent(event.getPartialTicks(), resolution);
         McDonalds.moduleManager.onRender2D(render2DEvent);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   @SubscribeEvent(
      priority = EventPriority.NORMAL,
      receiveCanceled = true
   )
   public void onKeyInput(KeyInputEvent event) {
      if (Keyboard.getEventKeyState()) {
         McDonalds.moduleManager.onKeyPressed(Keyboard.getEventKey());
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public void onChatSent(ClientChatEvent event) {
      if (event.getMessage().startsWith(Command.getCommandPrefix())) {
         event.setCanceled(true);

         try {
            mc.ingameGUI.getChatGUI().addToSentMessages(event.getMessage());
            if (event.getMessage().length() > 1) {
               McDonalds.commandManager.executeCommand(event.getMessage().substring(Command.getCommandPrefix().length() - 1));
            } else {
               Command.sendMessage("Please enter a command.");
            }
         } catch (Exception var3) {
            var3.printStackTrace();
            Command.sendMessage(ChatFormatting.RED + "An error occurred while running this command. Check the log!");
         }
      }
   }
}
