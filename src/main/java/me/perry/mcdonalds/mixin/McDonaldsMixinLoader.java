package me.perry.mcdonalds.mixin;

import java.util.Map;
import me.perry.mcdonalds.McDonalds;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;

@IFMLLoadingPlugin.MCVersion("1.12.2")
public class McDonaldsMixinLoader implements IFMLLoadingPlugin {
   public McDonaldsMixinLoader() {
      McDonalds.LOGGER.info("\n\nLoading mixins by zPrestige_\n");
      MixinBootstrap.init();
      Mixins.addConfiguration("mixins.mcdonalds.json");
      MixinEnvironment.getDefaultEnvironment().setObfuscationContext("searge");
      McDonalds.LOGGER.info(MixinEnvironment.getDefaultEnvironment().getObfuscationContext());
   }

   public String[] getASMTransformerClass() {
      return new String[0];
   }

   public String getModContainerClass() {
      return null;
   }

   public String getSetupClass() {
      return null;
   }

   public void injectData(Map<String, Object> data) {
   }

   public String getAccessTransformerClass() {
      return null;
   }
}
