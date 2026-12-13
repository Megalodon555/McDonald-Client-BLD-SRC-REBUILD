package me.perry.mcdonalds.features.modules.client;

import com.mojang.realmsclient.gui.ChatFormatting;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.event.events.ClientEvent;
import me.perry.mcdonalds.event.events.Render2DEvent;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.ColorUtil;
import me.perry.mcdonalds.util.EntityUtil;
import me.perry.mcdonalds.util.MathUtil;
import me.perry.mcdonalds.util.RenderUtil;
import me.perry.mcdonalds.util.TextUtil;
import me.perry.mcdonalds.util.Timer;
import me.perry.mcdonalds.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class HUD extends Module {
   private static final ResourceLocation box = new ResourceLocation("textures/gui/container/shulker_box.png");
   private static final ItemStack totem = new ItemStack(Items.TOTEM_OF_UNDYING);
   private static HUD INSTANCE = new HUD();
   private final Setting<Boolean> grayNess = this.register(new Setting<>("Gray", true));
   private final Setting<Boolean> renderingUp = this.register(new Setting<>("RenderingUp", false, "Orientation of the HUD-Elements."));
   private final Setting<Boolean> waterMark = this.register(new Setting<>("Watermark", false, "displays watermark"));
   private final Setting<Boolean> discordMark = this.register(new Setting<>("Discordmark", false, "displays watermark"));
   private final Setting<Boolean> arrayList = this.register(new Setting<>("ActiveModules", false, "Lists the active modules."));
   private final Setting<Boolean> coords = this.register(new Setting<>("Coords", false, "Your current coordinates"));
   private final Setting<Boolean> direction = this.register(new Setting<>("Direction", false, "The Direction you are facing."));
   private final Setting<Boolean> armor = this.register(new Setting<>("Armor", false, "ArmorHUD"));
   private final Setting<Boolean> totems = this.register(new Setting<>("Totems", false, "TotemHUD"));
   private final Setting<Boolean> greeter = this.register(new Setting<>("Welcomer", false, "The time"));
   private final Setting<Boolean> speed = this.register(new Setting<>("Speed", false, "Your Speed"));
   private final Setting<Boolean> potions = this.register(new Setting<>("Potions", false, "Your Speed"));
   private final Setting<Boolean> ping = this.register(new Setting<>("Ping", false, "Your response time to the server."));
   private final Setting<Boolean> tps = this.register(new Setting<>("TPS", false, "Ticks per second of the server."));
   private final Setting<Boolean> fps = this.register(new Setting<>("FPS", false, "Your frames per second."));
   private final Setting<Boolean> lag = this.register(new Setting<>("LagNotifier", false, "The time"));
   private final Timer timer = new Timer();
   private final Map<String, Integer> players = new HashMap<>();
   public Setting<String> command = this.register(new Setting<>("Command", "McDonalds Client"));
   public Setting<TextUtil.Color> bracketColor = this.register(new Setting<>("BracketColor", TextUtil.Color.GRAY));
   public Setting<TextUtil.Color> commandColor = this.register(new Setting<>("NameColor", TextUtil.Color.YELLOW));
   public Setting<String> commandBracket = this.register(new Setting<>("Bracket", "["));
   public Setting<String> commandBracket2 = this.register(new Setting<>("Bracket2", "]"));
   public Setting<Boolean> notifyToggles = this.register(new Setting<>("ChatNotify", false, "notifys in chat"));
   public Setting<Boolean> magenDavid = this.register(new Setting<>("McDonalds", true, "draws McDonalds happy meal"));
   public Setting<Integer> animationHorizontalTime = this.register(new Setting<>("AnimationHTime", 500, 1, 1000, v -> this.arrayList.getValue()));
   public Setting<Integer> animationVerticalTime = this.register(new Setting<>("AnimationVTime", 50, 1, 500, v -> this.arrayList.getValue()));
   public Setting<HUD.RenderingMode> renderingMode = this.register(new Setting<>("Ordering", HUD.RenderingMode.ABC));
   public Setting<Integer> waterMarkY = this.register(new Setting<>("WatermarkPosY", 0, 0, 20, v -> this.waterMark.getValue()));
   public Setting<Integer> discordMarkY = this.register(new Setting<>("DiscordPosY", 9, 0, 20, v -> this.waterMark.getValue()));
   public Setting<Boolean> time = this.register(new Setting<>("Time", false, "The time"));
   public Setting<Integer> lagTime = this.register(new Setting<>("LagTime", 1000, 0, 2000));
   private int color;
   private boolean shouldIncrement;
   private int hitMarkerTimer;

   public HUD() {
      super("HUD", "HUD Elements rendered on your screen", Module.Category.CLIENT, true, false, false);
      this.setInstance();
   }

   public static HUD getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new HUD();
      }

      return INSTANCE;
   }

   private void setInstance() {
      INSTANCE = this;
   }

   @Override
   public void onUpdate() {
      if (this.shouldIncrement) {
         this.hitMarkerTimer++;
      }

      if (this.hitMarkerTimer == 10) {
         this.hitMarkerTimer = 0;
         this.shouldIncrement = false;
      }
   }

   @Override
   public void onRender2D(Render2DEvent event) {
      if (!fullNullCheck()) {
         int width = this.renderer.scaledWidth;
         int height = this.renderer.scaledHeight;
         this.color = ColorUtil.toRGBA(ClickGui.getInstance().red.getValue(), ClickGui.getInstance().green.getValue(), ClickGui.getInstance().blue.getValue());
         if (this.waterMark.getValue()) {
            String string = this.command.getPlannedValue() + " v1.1.7";
            if (ClickGui.getInstance().rainbow.getValue()) {
               if (ClickGui.getInstance().rainbowModeHud.getValue() == ClickGui.rainbowMode.Static) {
                  this.renderer
                     .drawString(
                        string,
                        2.0F,
                        (float)this.waterMarkY.getValue().intValue(),
                        ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB(),
                        true
                     );
               } else {
                  int[] arrayOfInt = new int[]{1};
                  char[] stringToCharArray = string.toCharArray();
                  float f = 0.0F;

                  for (char c : stringToCharArray) {
                     this.renderer
                        .drawString(
                           String.valueOf(c),
                           2.0F + f,
                           (float)this.waterMarkY.getValue().intValue(),
                           ColorUtil.rainbow(arrayOfInt[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB(),
                           true
                        );
                     f += (float)this.renderer.getStringWidth(String.valueOf(c));
                     arrayOfInt[0]++;
                  }
               }
            } else {
               this.renderer.drawString(string, 2.0F, (float)this.waterMarkY.getValue().intValue(), this.color, true);
            }
         }

         int[] counter1 = new int[]{1};
         int j = Util.mc.currentScreen instanceof GuiChat && !this.renderingUp.getValue() ? 14 : 0;
         if (this.arrayList.getValue()) {
            if (this.renderingUp.getValue()) {
               if (this.renderingMode.getValue() == HUD.RenderingMode.ABC) {
                  for (int k = 0; k < McDonalds.moduleManager.sortedModulesABC.size(); k++) {
                     String str = McDonalds.moduleManager.sortedModulesABC.get(k);
                     this.renderer
                        .drawString(
                           str,
                           (float)(width - 2 - this.renderer.getStringWidth(str)),
                           (float)(2 + j * 10),
                           ClickGui.getInstance().rainbow.getValue()
                              ? (
                                 ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                                    ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                                    : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                              )
                              : this.color,
                           true
                        );
                     j++;
                     counter1[0]++;
                  }
               } else {
                  for (int k = 0; k < McDonalds.moduleManager.sortedModules.size(); k++) {
                     Module module = McDonalds.moduleManager.sortedModules.get(k);
                     String str = module.getDisplayName()
                        + ChatFormatting.GRAY
                        + (module.getDisplayInfo() != null ? " [" + ChatFormatting.WHITE + module.getDisplayInfo() + ChatFormatting.GRAY + "]" : "");
                     this.renderer
                        .drawString(
                           str,
                           (float)(width - 2 - this.renderer.getStringWidth(str)),
                           (float)(2 + j * 10),
                           ClickGui.getInstance().rainbow.getValue()
                              ? (
                                 ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                                    ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                                    : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                              )
                              : this.color,
                           true
                        );
                     j++;
                     counter1[0]++;
                  }
               }
            } else if (this.renderingMode.getValue() == HUD.RenderingMode.ABC) {
               for (int k = 0; k < McDonalds.moduleManager.sortedModulesABC.size(); k++) {
                  String str = McDonalds.moduleManager.sortedModulesABC.get(k);
                  j += 10;
                  this.renderer
                     .drawString(
                        str,
                        (float)(width - 2 - this.renderer.getStringWidth(str)),
                        (float)(height - j),
                        ClickGui.getInstance().rainbow.getValue()
                           ? (
                              ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                                 ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                                 : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                           )
                           : this.color,
                        true
                     );
                  counter1[0]++;
               }
            } else {
               for (int k = 0; k < McDonalds.moduleManager.sortedModules.size(); k++) {
                  Module module = McDonalds.moduleManager.sortedModules.get(k);
                  String str = module.getDisplayName()
                     + ChatFormatting.GRAY
                     + (module.getDisplayInfo() != null ? " [" + ChatFormatting.WHITE + module.getDisplayInfo() + ChatFormatting.GRAY + "]" : "");
                  j += 10;
                  this.renderer
                     .drawString(
                        str,
                        (float)(width - 2 - this.renderer.getStringWidth(str)),
                        (float)(height - j),
                        ClickGui.getInstance().rainbow.getValue()
                           ? (
                              ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                                 ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                                 : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                           )
                           : this.color,
                        true
                     );
                  counter1[0]++;
               }
            }
         }

         String grayString = this.grayNess.getValue() ? String.valueOf(ChatFormatting.GRAY) : "";
         int i = Util.mc.currentScreen instanceof GuiChat && this.renderingUp.getValue() ? 13 : (this.renderingUp.getValue() ? -2 : 0);
         if (this.renderingUp.getValue()) {
            if (this.potions.getValue()) {
               for (PotionEffect potionEffect : new ArrayList<>(Minecraft.getMinecraft().player.getActivePotionEffects())) {
                  String str = McDonalds.potionManager.getColoredPotionString(potionEffect);
                  i += 10;
                  this.renderer
                     .drawString(
                        str, (float)(width - this.renderer.getStringWidth(str) - 2), (float)(height - 2 - i), potionEffect.getPotion().getLiquidColor(), true
                     );
               }
            }

            if (this.speed.getValue()) {
               String str = grayString + "Speed " + ChatFormatting.WHITE + McDonalds.speedManager.getSpeedKpH() + " km/h";
               i += 10;
               this.renderer
                  .drawString(
                     str,
                     (float)(width - this.renderer.getStringWidth(str) - 2),
                     (float)(height - 2 - i),
                     ClickGui.getInstance().rainbow.getValue()
                        ? (
                           ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                              ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                              : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                        )
                        : this.color,
                     true
                  );
               counter1[0]++;
            }

            if (this.time.getValue()) {
               String str = grayString + "Time " + ChatFormatting.WHITE + new SimpleDateFormat("h:mm a").format(new Date());
               i += 10;
               this.renderer
                  .drawString(
                     str,
                     (float)(width - this.renderer.getStringWidth(str) - 2),
                     (float)(height - 2 - i),
                     ClickGui.getInstance().rainbow.getValue()
                        ? (
                           ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                              ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                              : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                        )
                        : this.color,
                     true
                  );
               counter1[0]++;
            }

            if (this.tps.getValue()) {
               String str = grayString + "TPS " + ChatFormatting.WHITE + McDonalds.serverManager.getTPS();
               i += 10;
               this.renderer
                  .drawString(
                     str,
                     (float)(width - this.renderer.getStringWidth(str) - 2),
                     (float)(height - 2 - i),
                     ClickGui.getInstance().rainbow.getValue()
                        ? (
                           ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                              ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                              : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                        )
                        : this.color,
                     true
                  );
               counter1[0]++;
            }

            String fpsText = grayString + "FPS " + ChatFormatting.WHITE + Minecraft.debugFPS;
            String str1 = grayString + "Ping " + ChatFormatting.WHITE + McDonalds.serverManager.getPing();
            if (this.renderer.getStringWidth(str1) > this.renderer.getStringWidth(fpsText)) {
               if (this.ping.getValue()) {
                  i += 10;
                  this.renderer
                     .drawString(
                        str1,
                        (float)(width - this.renderer.getStringWidth(str1) - 2),
                        (float)(height - 2 - i),
                        ClickGui.getInstance().rainbow.getValue()
                           ? (
                              ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                                 ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                                 : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                           )
                           : this.color,
                        true
                     );
                  counter1[0]++;
               }

               if (this.fps.getValue()) {
                  i += 10;
                  this.renderer
                     .drawString(
                        fpsText,
                        (float)(width - this.renderer.getStringWidth(fpsText) - 2),
                        (float)(height - 2 - i),
                        ClickGui.getInstance().rainbow.getValue()
                           ? (
                              ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                                 ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                                 : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                           )
                           : this.color,
                        true
                     );
                  counter1[0]++;
               }
            } else {
               if (this.fps.getValue()) {
                  i += 10;
                  this.renderer
                     .drawString(
                        fpsText,
                        (float)(width - this.renderer.getStringWidth(fpsText) - 2),
                        (float)(height - 2 - i),
                        ClickGui.getInstance().rainbow.getValue()
                           ? (
                              ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                                 ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                                 : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                           )
                           : this.color,
                        true
                     );
                  counter1[0]++;
               }

               if (this.ping.getValue()) {
                  i += 10;
                  this.renderer
                     .drawString(
                        str1,
                        (float)(width - this.renderer.getStringWidth(str1) - 2),
                        (float)(height - 2 - i),
                        ClickGui.getInstance().rainbow.getValue()
                           ? (
                              ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                                 ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                                 : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                           )
                           : this.color,
                        true
                     );
                  counter1[0]++;
               }
            }
         } else {
            if (this.potions.getValue()) {
               for (PotionEffect potionEffect : new ArrayList<>(Minecraft.getMinecraft().player.getActivePotionEffects())) {
                  String str = McDonalds.potionManager.getColoredPotionString(potionEffect);
                  this.renderer
                     .drawString(
                        str, (float)(width - this.renderer.getStringWidth(str) - 2), (float)(2 + i++ * 10), potionEffect.getPotion().getLiquidColor(), true
                     );
               }
            }

            if (this.speed.getValue()) {
               String str = grayString + "Speed " + ChatFormatting.WHITE + McDonalds.speedManager.getSpeedKpH() + " km/h";
               this.renderer
                  .drawString(
                     str,
                     (float)(width - this.renderer.getStringWidth(str) - 2),
                     (float)(2 + i++ * 10),
                     ClickGui.getInstance().rainbow.getValue()
                        ? (
                           ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                              ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                              : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                        )
                        : this.color,
                     true
                  );
               counter1[0]++;
            }

            if (this.time.getValue()) {
               String str = grayString + "Time " + ChatFormatting.WHITE + new SimpleDateFormat("h:mm a").format(new Date());
               this.renderer
                  .drawString(
                     str,
                     (float)(width - this.renderer.getStringWidth(str) - 2),
                     (float)(2 + i++ * 10),
                     ClickGui.getInstance().rainbow.getValue()
                        ? (
                           ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                              ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                              : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                        )
                        : this.color,
                     true
                  );
               counter1[0]++;
            }

            if (this.tps.getValue()) {
               String str = grayString + "TPS " + ChatFormatting.WHITE + McDonalds.serverManager.getTPS();
               this.renderer
                  .drawString(
                     str,
                     (float)(width - this.renderer.getStringWidth(str) - 2),
                     (float)(2 + i++ * 10),
                     ClickGui.getInstance().rainbow.getValue()
                        ? (
                           ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                              ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                              : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                        )
                        : this.color,
                     true
                  );
               counter1[0]++;
            }

            String fpsText = grayString + "FPS " + ChatFormatting.WHITE + Minecraft.debugFPS;
            String str1 = grayString + "Ping " + ChatFormatting.WHITE + McDonalds.serverManager.getPing();
            if (this.renderer.getStringWidth(str1) > this.renderer.getStringWidth(fpsText)) {
               if (this.ping.getValue()) {
                  this.renderer
                     .drawString(
                        str1,
                        (float)(width - this.renderer.getStringWidth(str1) - 2),
                        (float)(2 + i++ * 10),
                        ClickGui.getInstance().rainbow.getValue()
                           ? (
                              ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                                 ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                                 : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                           )
                           : this.color,
                        true
                     );
                  counter1[0]++;
               }

               if (this.fps.getValue()) {
                  this.renderer
                     .drawString(
                        fpsText,
                        (float)(width - this.renderer.getStringWidth(fpsText) - 2),
                        (float)(2 + i++ * 10),
                        ClickGui.getInstance().rainbow.getValue()
                           ? (
                              ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                                 ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                                 : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                           )
                           : this.color,
                        true
                     );
                  counter1[0]++;
               }
            } else {
               if (this.fps.getValue()) {
                  this.renderer
                     .drawString(
                        fpsText,
                        (float)(width - this.renderer.getStringWidth(fpsText) - 2),
                        (float)(2 + i++ * 10),
                        ClickGui.getInstance().rainbow.getValue()
                           ? (
                              ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                                 ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                                 : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                           )
                           : this.color,
                        true
                     );
                  counter1[0]++;
               }

               if (this.ping.getValue()) {
                  this.renderer
                     .drawString(
                        str1,
                        (float)(width - this.renderer.getStringWidth(str1) - 2),
                        (float)(2 + i++ * 10),
                        ClickGui.getInstance().rainbow.getValue()
                           ? (
                              ClickGui.getInstance().rainbowModeA.getValue() == ClickGui.rainbowModeArray.Up
                                 ? ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                                 : ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB()
                           )
                           : this.color,
                        true
                     );
                  counter1[0]++;
               }
            }
         }

         boolean inHell = Util.mc.world.getBiome(Util.mc.player.getPosition()).getBiomeName().equals("Hell");
         int posX = (int)Util.mc.player.posX;
         int posY = (int)Util.mc.player.posY;
         int posZ = (int)Util.mc.player.posZ;
         float nether = !inHell ? 0.125F : 8.0F;
         int hposX = (int)(Util.mc.player.posX * (double)nether);
         int hposZ = (int)(Util.mc.player.posZ * (double)nether);
         i = Util.mc.currentScreen instanceof GuiChat ? 14 : 0;
         String coordinates = ChatFormatting.WHITE
            + "XYZ "
            + ChatFormatting.RESET
            + (
               inHell
                  ? posX
                     + ", "
                     + posY
                     + ", "
                     + posZ
                     + ChatFormatting.WHITE
                     + " ["
                     + ChatFormatting.RESET
                     + hposX
                     + ", "
                     + hposZ
                     + ChatFormatting.WHITE
                     + "]"
                     + ChatFormatting.RESET
                  : posX + ", " + posY + ", " + posZ + ChatFormatting.WHITE + " [" + ChatFormatting.RESET + hposX + ", " + hposZ + ChatFormatting.WHITE + "]"
            );
         String direction = this.direction.getValue() ? McDonalds.rotationManager.getDirection4D(false) : "";
         String coords = this.coords.getValue() ? coordinates : "";
         i += 10;
         if (ClickGui.getInstance().rainbow.getValue()) {
            String rainbowCoords = this.coords.getValue()
               ? "XYZ "
                  + (
                     inHell
                        ? posX + ", " + posY + ", " + posZ + " [" + hposX + ", " + hposZ + "]"
                        : posX + ", " + posY + ", " + posZ + " [" + hposX + ", " + hposZ + "]"
                  )
               : "";
            if (ClickGui.getInstance().rainbowModeHud.getValue() == ClickGui.rainbowMode.Static) {
               this.renderer
                  .drawString(direction, 2.0F, (float)(height - i - 11), ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB(), true);
               this.renderer
                  .drawString(rainbowCoords, 2.0F, (float)(height - i), ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB(), true);
            } else {
               int[] counter2 = new int[]{1};
               char[] stringToCharArray = direction.toCharArray();
               float s = 0.0F;

               for (char c : stringToCharArray) {
                  this.renderer
                     .drawString(
                        String.valueOf(c),
                        2.0F + s,
                        (float)(height - i - 11),
                        ColorUtil.rainbow(counter2[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB(),
                        true
                     );
                  s += (float)this.renderer.getStringWidth(String.valueOf(c));
                  counter2[0]++;
               }

               int[] counter3 = new int[]{1};
               char[] stringToCharArray2 = rainbowCoords.toCharArray();
               float u = 0.0F;

               for (char c : stringToCharArray2) {
                  this.renderer
                     .drawString(
                        String.valueOf(c),
                        2.0F + u,
                        (float)(height - i),
                        ColorUtil.rainbow(counter3[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB(),
                        true
                     );
                  u += (float)this.renderer.getStringWidth(String.valueOf(c));
                  counter3[0]++;
               }
            }
         } else {
            this.renderer.drawString(direction, 2.0F, (float)(height - i - 11), this.color, true);
            this.renderer.drawString(coords, 2.0F, (float)(height - i), this.color, true);
         }

         if (this.armor.getValue()) {
            this.renderArmorHUD(true);
         }

         if (this.totems.getValue()) {
            this.renderTotemHUD();
         }

         if (this.greeter.getValue()) {
            this.renderGreeter();
         }

         if (this.lag.getValue()) {
            this.renderLag();
         }

         if (!fullNullCheck()) {
            this.color = ColorUtil.toRGBA(
               ClickGui.getInstance().red.getValue(), ClickGui.getInstance().green.getValue(), ClickGui.getInstance().blue.getValue()
            );
            if (this.discordMark.getValue()) {
               String string = "https://discord.gg/snDa88Vjfz";
               if (ClickGui.getInstance().rainbow.getValue()) {
                  if (ClickGui.getInstance().rainbowModeHud.getValue() == ClickGui.rainbowMode.Static) {
                     this.renderer
                        .drawString(
                           string,
                           2.0F,
                           (float)this.discordMarkY.getValue().intValue(),
                           ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB(),
                           true
                        );
                  } else {
                     int[] arrayOfInt = new int[]{1};
                     char[] stringToCharArray = string.toCharArray();
                     float f = 0.0F;

                     for (char c : stringToCharArray) {
                        this.renderer
                           .drawString(
                              String.valueOf(c),
                              2.0F + f,
                              (float)this.discordMarkY.getValue().intValue(),
                              ColorUtil.rainbow(arrayOfInt[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB(),
                              true
                           );
                        f += (float)this.renderer.getStringWidth(String.valueOf(c));
                        arrayOfInt[0]++;
                     }
                  }
               } else {
                  this.renderer.drawString(string, 2.0F, (float)this.discordMarkY.getValue().intValue(), this.color, true);
               }
            }
         }
      }
   }

   public Map<String, Integer> getTextRadarPlayers() {
      return EntityUtil.getTextRadarPlayers();
   }

   public void renderGreeter() {
      int width = this.renderer.scaledWidth;
      String text = "";
      if (this.greeter.getValue()) {
         text = text + MathUtil.getTimeOfDay() + Util.mc.player.getDisplayNameString();
      }

      if (ClickGui.getInstance().rainbow.getValue()) {
         if (ClickGui.getInstance().rainbowModeHud.getValue() == ClickGui.rainbowMode.Static) {
            this.renderer
               .drawString(
                  text,
                  (float)width / 2.0F - (float)this.renderer.getStringWidth(text) / 2.0F + 2.0F,
                  2.0F,
                  ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRGB(),
                  true
               );
         } else {
            int[] counter1 = new int[]{1};
            char[] stringToCharArray = text.toCharArray();
            float i = 0.0F;

            for (char c : stringToCharArray) {
               this.renderer
                  .drawString(
                     String.valueOf(c),
                     (float)width / 2.0F - (float)this.renderer.getStringWidth(text) / 2.0F + 2.0F + i,
                     2.0F,
                     ColorUtil.rainbow(counter1[0] * ClickGui.getInstance().rainbowHue.getValue()).getRGB(),
                     true
                  );
               i += (float)this.renderer.getStringWidth(String.valueOf(c));
               counter1[0]++;
            }
         }
      } else {
         this.renderer.drawString(text, (float)width / 2.0F - (float)this.renderer.getStringWidth(text) / 2.0F + 2.0F, 2.0F, this.color, true);
      }
   }

   public void renderLag() {
      int width = this.renderer.scaledWidth;
      if (McDonalds.serverManager.isServerNotResponding()) {
         String text = ChatFormatting.RED
            + "Server not responding "
            + MathUtil.round((float)McDonalds.serverManager.serverRespondingTime() / 1000.0F, 1)
            + "s.";
         this.renderer.drawString(text, (float)width / 2.0F - (float)this.renderer.getStringWidth(text) / 2.0F + 2.0F, 20.0F, this.color, true);
      }
   }

   public void renderTotemHUD() {
      int width = this.renderer.scaledWidth;
      int height = this.renderer.scaledHeight;
      int totems = Util.mc
         .player
         .inventory
         .mainInventory
         .stream()
         .filter(itemStack -> itemStack.getItem() == Items.TOTEM_OF_UNDYING)
         .mapToInt(ItemStack::getCount)
         .sum();
      if (Util.mc.player.getHeldItemOffhand().getItem() == Items.TOTEM_OF_UNDYING) {
         totems += Util.mc.player.getHeldItemOffhand().getCount();
      }

      if (totems > 0) {
         GlStateManager.enableTexture2D();
         int i = width / 2;
         int iteration = 0;
         int y = height - 55 - (Util.mc.player.isInWater() && Util.mc.playerController.gameIsSurvivalOrAdventure() ? 10 : 0);
         int x = i - 189 + 180 + 2;
         GlStateManager.enableDepth();
         RenderUtil.itemRender.zLevel = 200.0F;
         RenderUtil.itemRender.renderItemAndEffectIntoGUI(totem, x, y);
         RenderUtil.itemRender.renderItemOverlayIntoGUI(Util.mc.fontRenderer, totem, x, y, "");
         RenderUtil.itemRender.zLevel = 0.0F;
         GlStateManager.enableTexture2D();
         GlStateManager.disableLighting();
         GlStateManager.disableDepth();
         this.renderer.drawStringWithShadow(totems + "", (float)(x + 19 - 2 - this.renderer.getStringWidth(totems + "")), (float)(y + 9), 16777215);
         GlStateManager.enableDepth();
         GlStateManager.disableLighting();
      }
   }

   public void renderArmorHUD(boolean percent) {
      int width = this.renderer.scaledWidth;
      int height = this.renderer.scaledHeight;
      GlStateManager.enableTexture2D();
      int i = width / 2;
      int iteration = 0;
      int y = height - 55 - (Util.mc.player.isInWater() && Util.mc.playerController.gameIsSurvivalOrAdventure() ? 10 : 0);

      for (ItemStack is : Util.mc.player.inventory.armorInventory) {
         iteration++;
         if (!is.isEmpty()) {
            int x = i - 90 + (9 - iteration) * 20 + 2;
            GlStateManager.enableDepth();
            RenderUtil.itemRender.zLevel = 200.0F;
            RenderUtil.itemRender.renderItemAndEffectIntoGUI(is, x, y);
            RenderUtil.itemRender.renderItemOverlayIntoGUI(Util.mc.fontRenderer, is, x, y, "");
            RenderUtil.itemRender.zLevel = 0.0F;
            GlStateManager.enableTexture2D();
            GlStateManager.disableLighting();
            GlStateManager.disableDepth();
            String s = is.getCount() > 1 ? is.getCount() + "" : "";
            this.renderer.drawStringWithShadow(s, (float)(x + 19 - 2 - this.renderer.getStringWidth(s)), (float)(y + 9), 16777215);
            if (percent) {
               float green = (float)((is.getMaxDamage() - is.getItemDamage()) / is.getMaxDamage());
               float red = 1.0F - green;
               int dmg = 100 - (int)(red * 100.0F);
               this.renderer
                  .drawStringWithShadow(
                     dmg + "",
                     (float)(x + 8 - this.renderer.getStringWidth(dmg + "") / 2),
                     (float)(y - 11),
                     ColorUtil.toRGBA((int)(red * 255.0F), (int)(green * 255.0F), 0)
                  );
            }
         }
      }

      GlStateManager.enableDepth();
      GlStateManager.disableLighting();
   }

   @SubscribeEvent
   public void onUpdateWalkingPlayer(AttackEntityEvent event) {
      this.shouldIncrement = true;
   }

   @Override
   public void onLoad() {
      McDonalds.commandManager.setClientMessage(this.getCommandMessage());
   }

   @SubscribeEvent
   public void onSettingChange(ClientEvent event) {
      if (event.getStage() == 2 && this.equals(event.getSetting().getFeature())) {
         McDonalds.commandManager.setClientMessage(this.getCommandMessage());
      }
   }

   public String getCommandMessage() {
      return TextUtil.coloredString(this.commandBracket.getPlannedValue(), this.bracketColor.getPlannedValue())
         + TextUtil.coloredString(this.command.getPlannedValue(), this.commandColor.getPlannedValue())
         + TextUtil.coloredString(this.commandBracket2.getPlannedValue(), this.bracketColor.getPlannedValue());
   }

   public void drawTextRadar(int yOffset) {
      if (!this.players.isEmpty()) {
         int y = this.renderer.getFontHeight() + 7 + yOffset;

         for (Entry<String, Integer> player : this.players.entrySet()) {
            String text = player.getKey() + " ";
            int textheight = this.renderer.getFontHeight() + 1;
            this.renderer.drawString(text, 2.0F, (float)y, this.color, true);
            y += textheight;
         }
      }
   }

   public static enum RenderingMode {
      Length,
      ABC;
   }
}
