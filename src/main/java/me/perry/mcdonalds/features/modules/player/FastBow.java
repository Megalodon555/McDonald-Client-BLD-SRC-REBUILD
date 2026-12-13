package me.perry.mcdonalds.features.modules.player;

import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.Util;
import net.minecraft.item.ItemBow;
import net.minecraft.network.play.client.CPacketPlayerDigging;
import net.minecraft.network.play.client.CPacketPlayerTryUseItem;
import net.minecraft.network.play.client.CPacketPlayerDigging.Action;
import net.minecraft.util.math.BlockPos;

public class FastBow extends Module {
   public Setting<Integer> drawLength = this.register(new Setting<>("Hold time", 3, 3, 21));

   public FastBow() {
      super("FastBow", "bow go burr", Module.Category.PLAYER, false, false, false);
   }

   @Override
   public void onUpdate() {
      if (Util.mc.player.getHeldItemMainhand().getItem() instanceof ItemBow
         && Util.mc.player.isHandActive()
         && Util.mc.player.getItemInUseMaxCount() >= this.drawLength.getValue()) {
         Util.mc
            .player
            .connection
            .sendPacket(new CPacketPlayerDigging(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Util.mc.player.getHorizontalFacing()));
         Util.mc.player.connection.sendPacket(new CPacketPlayerTryUseItem(Util.mc.player.getActiveHand()));
         Util.mc.player.stopActiveHand();
      }
   }
}
