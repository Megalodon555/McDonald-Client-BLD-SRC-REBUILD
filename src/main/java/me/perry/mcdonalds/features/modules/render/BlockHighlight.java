package me.perry.mcdonalds.features.modules.render;

import java.awt.Color;
import me.perry.mcdonalds.event.events.Render3DEvent;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.RenderUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceResult.Type;

public class BlockHighlight extends Module {
   private final Setting<Float> lineWidth = this.register(new Setting<>("LineWidth", 1.0F, 0.1F, 5.0F));
   private final Setting<Integer> alpha = this.register(new Setting<>("Alpha", 255, 0, 255));
   private final Setting<Integer> red = this.register(new Setting<>("Red", 255, 0, 255));
   private final Setting<Integer> green = this.register(new Setting<>("Green", 255, 0, 255));
   private final Setting<Integer> blue = this.register(new Setting<>("Blue", 255, 0, 255));

   public BlockHighlight() {
      super("BlockHighlight", "Highlights the block u look at.", Module.Category.RENDER, false, false, false);
   }

   @Override
   public void onRender3D(Render3DEvent event) {
      RayTraceResult ray = mc.objectMouseOver;
      if (ray != null && ray.typeOfHit == Type.BLOCK) {
         BlockPos blockpos = ray.getBlockPos();
         RenderUtil.drawBlockOutline(
            blockpos, new Color(this.red.getValue(), this.green.getValue(), this.blue.getValue(), this.alpha.getValue()), this.lineWidth.getValue(), false
         );
      }
   }
}
