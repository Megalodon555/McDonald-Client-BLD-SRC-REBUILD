package me.perry.mcdonalds.features.modules.render;

import java.awt.Color;
import me.perry.mcdonalds.event.events.Render3DEvent;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.EntityUtil;
import me.perry.mcdonalds.util.RenderUtil;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class ESP extends Module {
   private static ESP INSTANCE = new ESP();
   private final Setting<Boolean> items = this.register(new Setting<>("Items", false));
   private final Setting<Boolean> xporbs = this.register(new Setting<>("XpOrbs", false));
   private final Setting<Boolean> xpbottles = this.register(new Setting<>("XpBottles", true));
   private final Setting<Boolean> pearl = this.register(new Setting<>("Pearls", true));
   private final Setting<Integer> red = this.register(new Setting<>("Red", 0, 0, 255));
   private final Setting<Integer> green = this.register(new Setting<>("Green", 0, 0, 255));
   private final Setting<Integer> blue = this.register(new Setting<>("Blue", 255, 0, 255));
   private final Setting<Integer> boxAlpha = this.register(new Setting<>("BoxAlpha", 120, 0, 255));
   private final Setting<Integer> alpha = this.register(new Setting<>("Alpha", 255, 0, 255));

   public ESP() {
      super("ESP", "Renders a nice ESP.", Module.Category.RENDER, false, false, false);
      this.setInstance();
   }

   public static ESP getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new ESP();
      }

      return INSTANCE;
   }

   private void setInstance() {
      INSTANCE = this;
   }

   @Override
   public void onRender3D(Render3DEvent event) {
      if (this.items.getValue()) {
         int i = 0;

         for (Entity entity : mc.world.loadedEntityList) {
            if (entity instanceof EntityItem && mc.player.getDistanceSq(entity) < 2500.0) {
               Vec3d interp = EntityUtil.getInterpolatedRenderPos(entity, mc.getRenderPartialTicks());
               AxisAlignedBB bb = new AxisAlignedBB(
                  entity.getEntityBoundingBox().minX - 0.05 - entity.posX + interp.x,
                  entity.getEntityBoundingBox().minY - 0.0 - entity.posY + interp.y,
                  entity.getEntityBoundingBox().minZ - 0.05 - entity.posZ + interp.z,
                  entity.getEntityBoundingBox().maxX + 0.05 - entity.posX + interp.x,
                  entity.getEntityBoundingBox().maxY + 0.1 - entity.posY + interp.y,
                  entity.getEntityBoundingBox().maxZ + 0.05 - entity.posZ + interp.z
               );
               GlStateManager.pushMatrix();
               GlStateManager.enableBlend();
               GlStateManager.disableDepth();
               GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
               GlStateManager.disableTexture2D();
               GlStateManager.depthMask(false);
               GL11.glEnable(2848);
               GL11.glHint(3154, 4354);
               GL11.glLineWidth(1.0F);
               RenderGlobal.renderFilledBox(
                  bb,
                  (float)this.red.getValue().intValue() / 255.0F,
                  (float)this.green.getValue().intValue() / 255.0F,
                  (float)this.blue.getValue().intValue() / 255.0F,
                  (float)this.boxAlpha.getValue().intValue() / 255.0F
               );
               GL11.glDisable(2848);
               GlStateManager.depthMask(true);
               GlStateManager.enableDepth();
               GlStateManager.enableTexture2D();
               GlStateManager.disableBlend();
               GlStateManager.popMatrix();
               RenderUtil.drawBlockOutline(bb, new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.alpha.getValue()), 1.0F);
               if (++i >= 50) {
                  break;
               }
            }
         }
      }

      if (this.xporbs.getValue()) {
         int i = 0;

         for (Entity entityx : mc.world.loadedEntityList) {
            if (entityx instanceof EntityXPOrb && mc.player.getDistanceSq(entityx) < 2500.0) {
               Vec3d interp = EntityUtil.getInterpolatedRenderPos(entityx, mc.getRenderPartialTicks());
               AxisAlignedBB bb = new AxisAlignedBB(
                  entityx.getEntityBoundingBox().minX - 0.05 - entityx.posX + interp.x,
                  entityx.getEntityBoundingBox().minY - 0.0 - entityx.posY + interp.y,
                  entityx.getEntityBoundingBox().minZ - 0.05 - entityx.posZ + interp.z,
                  entityx.getEntityBoundingBox().maxX + 0.05 - entityx.posX + interp.x,
                  entityx.getEntityBoundingBox().maxY + 0.1 - entityx.posY + interp.y,
                  entityx.getEntityBoundingBox().maxZ + 0.05 - entityx.posZ + interp.z
               );
               GlStateManager.pushMatrix();
               GlStateManager.enableBlend();
               GlStateManager.disableDepth();
               GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
               GlStateManager.disableTexture2D();
               GlStateManager.depthMask(false);
               GL11.glEnable(2848);
               GL11.glHint(3154, 4354);
               GL11.glLineWidth(1.0F);
               RenderGlobal.renderFilledBox(
                  bb,
                  (float)this.red.getValue().intValue() / 255.0F,
                  (float)this.green.getValue().intValue() / 255.0F,
                  (float)this.blue.getValue().intValue() / 255.0F,
                  (float)this.boxAlpha.getValue().intValue() / 255.0F
               );
               GL11.glDisable(2848);
               GlStateManager.depthMask(true);
               GlStateManager.enableDepth();
               GlStateManager.enableTexture2D();
               GlStateManager.disableBlend();
               GlStateManager.popMatrix();
               RenderUtil.drawBlockOutline(bb, new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.alpha.getValue()), 1.0F);
               if (++i >= 50) {
                  break;
               }
            }
         }
      }

      if (this.pearl.getValue()) {
         int i = 0;

         for (Entity entityxx : mc.world.loadedEntityList) {
            if (entityxx instanceof EntityEnderPearl && mc.player.getDistanceSq(entityxx) < 2500.0) {
               Vec3d interp = EntityUtil.getInterpolatedRenderPos(entityxx, mc.getRenderPartialTicks());
               AxisAlignedBB bb = new AxisAlignedBB(
                  entityxx.getEntityBoundingBox().minX - 0.05 - entityxx.posX + interp.x,
                  entityxx.getEntityBoundingBox().minY - 0.0 - entityxx.posY + interp.y,
                  entityxx.getEntityBoundingBox().minZ - 0.05 - entityxx.posZ + interp.z,
                  entityxx.getEntityBoundingBox().maxX + 0.05 - entityxx.posX + interp.x,
                  entityxx.getEntityBoundingBox().maxY + 0.1 - entityxx.posY + interp.y,
                  entityxx.getEntityBoundingBox().maxZ + 0.05 - entityxx.posZ + interp.z
               );
               GlStateManager.pushMatrix();
               GlStateManager.enableBlend();
               GlStateManager.disableDepth();
               GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
               GlStateManager.disableTexture2D();
               GlStateManager.depthMask(false);
               GL11.glEnable(2848);
               GL11.glHint(3154, 4354);
               GL11.glLineWidth(1.0F);
               RenderGlobal.renderFilledBox(
                  bb,
                  (float)this.red.getValue().intValue() / 255.0F,
                  (float)this.green.getValue().intValue() / 255.0F,
                  (float)this.blue.getValue().intValue() / 255.0F,
                  (float)this.boxAlpha.getValue().intValue() / 255.0F
               );
               GL11.glDisable(2848);
               GlStateManager.depthMask(true);
               GlStateManager.enableDepth();
               GlStateManager.enableTexture2D();
               GlStateManager.disableBlend();
               GlStateManager.popMatrix();
               RenderUtil.drawBlockOutline(bb, new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.alpha.getValue()), 1.0F);
               if (++i >= 50) {
                  break;
               }
            }
         }
      }

      if (this.xpbottles.getValue()) {
         int i = 0;

         for (Entity entityxxx : mc.world.loadedEntityList) {
            if (entityxxx instanceof EntityExpBottle && mc.player.getDistanceSq(entityxxx) < 2500.0) {
               Vec3d interp = EntityUtil.getInterpolatedRenderPos(entityxxx, mc.getRenderPartialTicks());
               AxisAlignedBB bb = new AxisAlignedBB(
                  entityxxx.getEntityBoundingBox().minX - 0.05 - entityxxx.posX + interp.x,
                  entityxxx.getEntityBoundingBox().minY - 0.0 - entityxxx.posY + interp.y,
                  entityxxx.getEntityBoundingBox().minZ - 0.05 - entityxxx.posZ + interp.z,
                  entityxxx.getEntityBoundingBox().maxX + 0.05 - entityxxx.posX + interp.x,
                  entityxxx.getEntityBoundingBox().maxY + 0.1 - entityxxx.posY + interp.y,
                  entityxxx.getEntityBoundingBox().maxZ + 0.05 - entityxxx.posZ + interp.z
               );
               GlStateManager.pushMatrix();
               GlStateManager.enableBlend();
               GlStateManager.disableDepth();
               GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
               GlStateManager.disableTexture2D();
               GlStateManager.depthMask(false);
               GL11.glEnable(2848);
               GL11.glHint(3154, 4354);
               GL11.glLineWidth(1.0F);
               RenderGlobal.renderFilledBox(
                  bb,
                  (float)this.red.getValue().intValue() / 255.0F,
                  (float)this.green.getValue().intValue() / 255.0F,
                  (float)this.blue.getValue().intValue() / 255.0F,
                  (float)this.boxAlpha.getValue().intValue() / 255.0F
               );
               GL11.glDisable(2848);
               GlStateManager.depthMask(true);
               GlStateManager.enableDepth();
               GlStateManager.enableTexture2D();
               GlStateManager.disableBlend();
               GlStateManager.popMatrix();
               RenderUtil.drawBlockOutline(bb, new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.alpha.getValue()), 1.0F);
               if (++i >= 50) {
                  break;
               }
            }
         }
      }
   }
}
