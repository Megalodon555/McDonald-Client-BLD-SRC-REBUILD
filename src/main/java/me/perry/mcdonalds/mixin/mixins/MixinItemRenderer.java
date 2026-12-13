package me.perry.mcdonalds.mixin.mixins;

import me.perry.mcdonalds.features.Feature;
import me.perry.mcdonalds.features.modules.client.ClickGui;
import me.perry.mcdonalds.features.modules.render.HandChams;
import me.perry.mcdonalds.features.modules.render.NoRender;
import me.perry.mcdonalds.features.modules.render.SmallShield;
import me.perry.mcdonalds.features.modules.render.ViewModel;
import me.perry.mcdonalds.util.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumHandSide;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ItemRenderer.class})
public abstract class MixinItemRenderer {
   @Shadow
   @Final
   public Minecraft mc;
   private boolean injection = true;

   @Shadow
   public abstract void renderItemInFirstPerson(AbstractClientPlayer var1, float var2, float var3, EnumHand var4, float var5, ItemStack var6, float var7);

   @Shadow
   protected abstract void renderArmFirstPerson(float var1, float var2, EnumHandSide var3);

   @Inject(
      method = {"renderItemInFirstPerson(Lnet/minecraft/client/entity/AbstractClientPlayer;FFLnet/minecraft/util/EnumHand;FLnet/minecraft/item/ItemStack;F)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void renderItemInFirstPersonHook(
      AbstractClientPlayer player,
      float p_187457_2_,
      float p_187457_3_,
      EnumHand hand,
      float p_187457_5_,
      ItemStack stack,
      float p_187457_7_,
      CallbackInfo info
   ) {
      if (this.injection) {
         info.cancel();
         SmallShield offset = SmallShield.getINSTANCE();
         float xOffset = 0.0F;
         float yOffset = 0.0F;
         this.injection = false;
         if (hand == EnumHand.MAIN_HAND) {
            if (offset.isOn()) {
               xOffset = offset.mainX.getValue();
               yOffset = offset.mainY.getValue();
            }
         } else if (offset.isOn()) {
            xOffset = offset.offX.getValue();
            yOffset = offset.offY.getValue();
         }

         if (HandChams.getINSTANCE().isOn() && hand == EnumHand.MAIN_HAND && stack.isEmpty()) {
            if (HandChams.getINSTANCE().mode.getValue().equals(HandChams.RenderMode.WIREFRAME)) {
               this.renderItemInFirstPerson(player, p_187457_2_, p_187457_3_, hand, p_187457_5_ + xOffset, stack, p_187457_7_ + yOffset);
            }

            GlStateManager.pushMatrix();
            if (HandChams.getINSTANCE().mode.getValue().equals(HandChams.RenderMode.WIREFRAME)) {
               GL11.glPushAttrib(1048575);
            } else {
               GlStateManager.pushAttrib();
            }

            if (HandChams.getINSTANCE().mode.getValue().equals(HandChams.RenderMode.WIREFRAME)) {
               GL11.glPolygonMode(1032, 6913);
            }

            GL11.glDisable(3553);
            GL11.glDisable(2896);
            if (HandChams.getINSTANCE().mode.getValue().equals(HandChams.RenderMode.WIREFRAME)) {
               GL11.glEnable(2848);
               GL11.glEnable(3042);
            }

            GL11.glColor4f(
               ClickGui.getInstance().rainbow.getValue()
                  ? (float)ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getRed() / 255.0F
                  : (float)HandChams.getINSTANCE().red.getValue().intValue() / 255.0F,
               ClickGui.getInstance().rainbow.getValue()
                  ? (float)ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getGreen() / 255.0F
                  : (float)HandChams.getINSTANCE().green.getValue().intValue() / 255.0F,
               ClickGui.getInstance().rainbow.getValue()
                  ? (float)ColorUtil.rainbow(ClickGui.getInstance().rainbowHue.getValue()).getBlue() / 255.0F
                  : (float)HandChams.getINSTANCE().blue.getValue().intValue() / 255.0F,
               (float)HandChams.getINSTANCE().alpha.getValue().intValue() / 255.0F
            );
            this.renderItemInFirstPerson(player, p_187457_2_, p_187457_3_, hand, p_187457_5_ + xOffset, stack, p_187457_7_ + yOffset);
            GlStateManager.popAttrib();
            GlStateManager.popMatrix();
         }

         if (!SmallShield.getINSTANCE().isOn() || stack.isEmpty && !HandChams.getINSTANCE().isOff()) {
            if (!stack.isEmpty || HandChams.getINSTANCE().isOff()) {
               this.renderItemInFirstPerson(player, p_187457_2_, p_187457_3_, hand, p_187457_5_, stack, p_187457_7_);
            }
         } else {
            this.renderItemInFirstPerson(player, p_187457_2_, p_187457_3_, hand, p_187457_5_ + xOffset, stack, p_187457_7_ + yOffset);
         }

         this.injection = true;
      }

      if (ViewModel.getINSTANCE().enabled.getValue() && Minecraft.getMinecraft().gameSettings.thirdPersonView == 0 && !Feature.fullNullCheck()) {
         GlStateManager.scale(
            ViewModel.getINSTANCE().sizeX.getValue(), ViewModel.getINSTANCE().sizeY.getValue(), ViewModel.getINSTANCE().sizeZ.getValue()
         );
         GlStateManager.rotate(ViewModel.getINSTANCE().rotationX.getValue() * 360.0F, 1.0F, 0.0F, 0.0F);
         GlStateManager.rotate(ViewModel.getINSTANCE().rotationY.getValue() * 360.0F, 0.0F, 1.0F, 0.0F);
         GlStateManager.rotate(ViewModel.getINSTANCE().rotationZ.getValue() * 360.0F, 0.0F, 0.0F, 1.0F);
         GlStateManager.translate(
            ViewModel.getINSTANCE().positionX.getValue(), ViewModel.getINSTANCE().positionY.getValue(), ViewModel.getINSTANCE().positionZ.getValue()
         );
      }
   }

   @Redirect(
      method = {"renderArmFirstPerson"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;translate(FFF)V",
         ordinal = 0
      )
   )
   public void translateHook(float x, float y, float z) {
      SmallShield offset = SmallShield.getINSTANCE();
      boolean shiftPos = Minecraft.getMinecraft().player != null
         && Minecraft.getMinecraft().player.getHeldItemMainhand() != ItemStack.EMPTY
         && offset.isOn();
      GlStateManager.translate(x + (shiftPos ? offset.mainX.getValue() : 0.0F), y + (shiftPos ? offset.mainY.getValue() : 0.0F), z);
   }

   @Inject(
      method = {"renderFireInFirstPerson"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void renderFireInFirstPersonHook(CallbackInfo info) {
      if (NoRender.getInstance().isOn() && NoRender.getInstance().fire.getValue()) {
         info.cancel();
      }
   }

   @Inject(
      method = {"renderSuffocationOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void renderSuffocationOverlay(CallbackInfo ci) {
      if (NoRender.getInstance().isOn() && NoRender.getInstance().blocks.getValue()) {
         ci.cancel();
      }
   }
}
