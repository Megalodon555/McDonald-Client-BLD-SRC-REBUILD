package me.perry.mcdonalds.features.modules.render;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.Map.Entry;
import me.perry.mcdonalds.event.events.PacketEvent;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.gui.BossInfoClient;
import net.minecraft.client.gui.GuiBossOverlay;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.SPacketTimeUpdate;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos.MutableBlockPos;
import net.minecraft.world.GameType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Post;
import net.minecraftforge.client.event.RenderLivingEvent.Pre;
import net.minecraftforge.event.entity.PlaySoundAtEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class NoRender extends Module {
   private static NoRender INSTANCE = new NoRender();
   public Setting<Boolean> fire = this.register(new Setting<>("Fire", false, "Removes the portal overlay."));
   public Setting<Boolean> portal = this.register(new Setting<>("Portal", false, "Removes the portal overlay."));
   public Setting<Boolean> pumpkin = this.register(new Setting<>("Pumpkin", false, "Removes the pumpkin overlay."));
   public Setting<Boolean> totemPops = this.register(new Setting<>("TotemPop", false, "Removes the Totem overlay."));
   public Setting<Boolean> items = this.register(new Setting<>("Items", false, "Removes items on the ground."));
   public Setting<Boolean> nausea = this.register(new Setting<>("Nausea", false, "Removes Portal Nausea."));
   public Setting<Boolean> hurtcam = this.register(new Setting<>("HurtCam", false, "Removes shaking after taking damage."));
   public Setting<NoRender.Fog> fog = this.register(new Setting<>("Fog", NoRender.Fog.NONE, "Removes Fog."));
   public Setting<Boolean> noWeather = this.register(new Setting<>("Weather", false, "AntiWeather"));
   public Setting<NoRender.Boss> boss = this.register(new Setting<>("BossBars", NoRender.Boss.NONE, "Modifies the bossbars."));
   public Setting<Float> scale = this.register(
      new Setting<>(
         "Scale", 0.0F, 0.5F, 1.0F, v -> this.boss.getValue() == NoRender.Boss.MINIMIZE || this.boss.getValue() != NoRender.Boss.STACK, "Scale of the bars."
      )
   );
   public Setting<Boolean> bats = this.register(new Setting<>("Bats", false, "Removes bats."));
   public Setting<NoRender.NoArmor> noArmor = this.register(new Setting<>("NoArmor", NoRender.NoArmor.NONE, "Doesnt Render Armor on players."));
   public Setting<Boolean> glint = this.register(new Setting<>("Glint", false, v -> this.noArmor.getValue() != NoRender.NoArmor.NONE));
   public Setting<NoRender.Skylight> skylight = this.register(new Setting<>("Skylight", NoRender.Skylight.NONE));
   public Setting<Boolean> barriers = this.register(new Setting<>("Barriers", false, "Barriers"));
   public Setting<Boolean> blocks = this.register(new Setting<>("Blocks", false, "Blocks"));
   public Setting<Boolean> advancements = this.register(new Setting<>("Advancements", false));
   public Setting<Boolean> pigmen = this.register(new Setting<>("Pigmen", false));
   public Setting<Boolean> timeChange = this.register(new Setting<>("TimeChange", false));
   public Setting<Integer> time = this.register(new Setting<>("Time", 0, 0, 23000, v -> this.timeChange.getValue()));

   public NoRender() {
      super("NoRender", "Allows you to stop rendering stuff", Module.Category.RENDER, true, false, false);
      this.setInstance();
   }

   public static NoRender getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new NoRender();
      }

      return INSTANCE;
   }

   private void setInstance() {
      INSTANCE = this;
   }

   @Override
   public void onUpdate() {
      if (this.items.getValue()) {
         mc.world.loadedEntityList.stream().filter(EntityItem.class::isInstance).map(EntityItem.class::cast).forEach(Entity::setDead);
      }

      if (this.noWeather.getValue() && mc.world.isRaining()) {
         mc.world.setRainStrength(0.0F);
      }

      if (this.timeChange.getValue()) {
         mc.world.setWorldTime((long)this.time.getValue().intValue());
      }
   }

   @SubscribeEvent
   public void onPacketReceive(PacketEvent.Receive event) {
      if (event.getPacket() instanceof SPacketTimeUpdate & this.timeChange.getValue()) {
         event.setCanceled(true);
      }
   }

   public void doVoidFogParticles(int posX, int posY, int posZ) {
      int i = 32;
      Random random = new Random();
      ItemStack itemstack = mc.player.getHeldItemMainhand();
      boolean flag = !this.barriers.getValue()
         || mc.playerController.getCurrentGameType() == GameType.CREATIVE
            && !itemstack.isEmpty()
            && itemstack.getItem() == Item.getItemFromBlock(Blocks.BARRIER);
      MutableBlockPos blockpos$mutableblockpos = new MutableBlockPos();

      for (int j = 0; j < 667; j++) {
         this.showBarrierParticles(posX, posY, posZ, 16, random, flag, blockpos$mutableblockpos);
         this.showBarrierParticles(posX, posY, posZ, 32, random, flag, blockpos$mutableblockpos);
      }
   }

   public void showBarrierParticles(int x, int y, int z, int offset, Random random, boolean holdingBarrier, MutableBlockPos pos) {
      int i = x + mc.world.rand.nextInt(offset) - mc.world.rand.nextInt(offset);
      int j = y + mc.world.rand.nextInt(offset) - mc.world.rand.nextInt(offset);
      int k = z + mc.world.rand.nextInt(offset) - mc.world.rand.nextInt(offset);
      pos.setPos(i, j, k);
      IBlockState iblockstate = mc.world.getBlockState(pos);
      iblockstate.getBlock().randomDisplayTick(iblockstate, mc.world, pos, random);
      if (!holdingBarrier && iblockstate.getBlock() == Blocks.BARRIER) {
         mc.world
            .spawnParticle(
               EnumParticleTypes.BARRIER, (double)((float)i + 0.5F), (double)((float)j + 0.5F), (double)((float)k + 0.5F), 0.0, 0.0, 0.0, new int[0]
            );
      }
   }

   @SubscribeEvent
   public void onRenderPre(net.minecraftforge.client.event.RenderGameOverlayEvent.Pre event) {
      if (event.getType() == ElementType.BOSSINFO && this.boss.getValue() != NoRender.Boss.NONE) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onRenderPost(Post event) {
      if (event.getType() == ElementType.BOSSINFO && this.boss.getValue() != NoRender.Boss.NONE) {
         if (this.boss.getValue() == NoRender.Boss.MINIMIZE) {
            Map<UUID, BossInfoClient> map = mc.ingameGUI.getBossOverlay().mapBossInfos;
            if (map == null) {
               return;
            }

            ScaledResolution scaledresolution = new ScaledResolution(mc);
            int i = scaledresolution.getScaledWidth();
            int j = 12;

            for (Entry<UUID, BossInfoClient> entry : map.entrySet()) {
               BossInfoClient info = entry.getValue();
               String text = info.getName().getFormattedText();
               int k = (int)((float)i / this.scale.getValue() / 2.0F - 91.0F);
               GL11.glScaled((double)this.scale.getValue().floatValue(), (double)this.scale.getValue().floatValue(), 1.0);
               if (!event.isCanceled()) {
                  GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                  mc.getTextureManager().bindTexture(GuiBossOverlay.GUI_BARS_TEXTURES);
                  mc.ingameGUI.getBossOverlay().render(k, j, info);
                  mc.fontRenderer
                     .drawStringWithShadow(text, (float)i / this.scale.getValue() / 2.0F - (float)(mc.fontRenderer.getStringWidth(text) / 2), (float)(j - 9), 16777215);
               }

               GL11.glScaled(1.0 / (double)this.scale.getValue().floatValue(), 1.0 / (double)this.scale.getValue().floatValue(), 1.0);
               j += 10 + mc.fontRenderer.FONT_HEIGHT;
            }
         } else if (this.boss.getValue() == NoRender.Boss.STACK) {
            Map<UUID, BossInfoClient> map = mc.ingameGUI.getBossOverlay().mapBossInfos;
            HashMap<String, NoRender.Pair<BossInfoClient, Integer>> to = new HashMap<>();

            for (Entry<UUID, BossInfoClient> entry2 : map.entrySet()) {
               String s = entry2.getValue().getName().getFormattedText();
               if (to.containsKey(s)) {
                  NoRender.Pair<BossInfoClient, Integer> p = to.get(s);
                  p = new NoRender.Pair<>(p.getKey(), p.getValue() + 1);
                  to.put(s, p);
               } else {
                  NoRender.Pair<BossInfoClient, Integer> p = new NoRender.Pair<>(entry2.getValue(), 1);
                  to.put(s, p);
               }
            }

            ScaledResolution scaledresolution2 = new ScaledResolution(mc);
            int l = scaledresolution2.getScaledWidth();
            int m = 12;

            for (Entry<String, NoRender.Pair<BossInfoClient, Integer>> entry3 : to.entrySet()) {
               String text = entry3.getKey();
               BossInfoClient info2 = entry3.getValue().getKey();
               int a = entry3.getValue().getValue();
               text = text + " x" + a;
               int k2 = (int)((float)l / this.scale.getValue() / 2.0F - 91.0F);
               GL11.glScaled((double)this.scale.getValue().floatValue(), (double)this.scale.getValue().floatValue(), 1.0);
               if (!event.isCanceled()) {
                  GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                  mc.getTextureManager().bindTexture(GuiBossOverlay.GUI_BARS_TEXTURES);
                  mc.ingameGUI.getBossOverlay().render(k2, m, info2);
                  mc.fontRenderer
                     .drawStringWithShadow(text, (float)l / this.scale.getValue() / 2.0F - (float)(mc.fontRenderer.getStringWidth(text) / 2), (float)(m - 9), 16777215);
               }

               GL11.glScaled(1.0 / (double)this.scale.getValue().floatValue(), 1.0 / (double)this.scale.getValue().floatValue(), 1.0);
               m += 10 + mc.fontRenderer.FONT_HEIGHT;
            }
         }
      }
   }

   @SubscribeEvent
   public void onRenderLiving(Pre<?> event) {
      if (this.bats.getValue() && event.getEntity() instanceof EntityBat) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onPlaySound(PlaySoundAtEntityEvent event) {
      if (this.bats.getValue() && event.getSound().equals(SoundEvents.ENTITY_BAT_AMBIENT)
         || event.getSound().equals(SoundEvents.ENTITY_BAT_DEATH)
         || event.getSound().equals(SoundEvents.ENTITY_BAT_HURT)
         || event.getSound().equals(SoundEvents.ENTITY_BAT_LOOP)
         || event.getSound().equals(SoundEvents.ENTITY_BAT_TAKEOFF)) {
         event.setVolume(0.0F);
         event.setPitch(0.0F);
         event.setCanceled(true);
      }
   }

   static {
      INSTANCE = new NoRender();
   }

   public static enum Boss {
      NONE,
      REMOVE,
      STACK,
      MINIMIZE;
   }

   public static enum Fog {
      NONE,
      AIR,
      NOFOG;
   }

   public static enum NoArmor {
      NONE,
      ALL,
      HELMET;
   }

   public static class Pair<T, S> {
      private T key;
      private S value;

      public Pair(T key, S value) {
         this.key = key;
         this.value = value;
      }

      public T getKey() {
         return this.key;
      }

      public void setKey(T key) {
         this.key = key;
      }

      public S getValue() {
         return this.value;
      }

      public void setValue(S value) {
         this.value = value;
      }
   }

   public static enum Skylight {
      NONE,
      WORLD,
      ENTITY,
      ALL;
   }
}
