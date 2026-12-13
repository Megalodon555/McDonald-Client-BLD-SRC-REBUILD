package me.perry.mcdonalds.features.modules.player;

import java.util.List;
import java.util.Objects;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.InventoryUtil;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBow;
import net.minecraft.network.play.client.CPacketPlayer.Rotation;
import net.minecraft.potion.PotionUtils;

public class Quiver extends Module {
   private final Setting<Integer> tickDelay = this.register(new Setting<>("Hold time", 3, 0, 8));

   public Quiver() {
      super("Quiver", "Rotates and shoots yourself with good potion effects", Module.Category.PLAYER, true, false, false);
   }

   @Override
   public void onUpdate() {
      if (mc.player != null) {
         if (mc.player.inventory.getCurrentItem().getItem() instanceof ItemBow
            && mc.player.isHandActive()
            && mc.player.getItemInUseMaxCount() >= this.tickDelay.getValue()) {
            mc.player.connection.sendPacket(new Rotation(mc.player.cameraYaw, -90.0F, mc.player.onGround));
            mc.playerController.onStoppedUsingItem(mc.player);
         }

         List<Integer> arrowSlots = InventoryUtil.getItemInventory(Items.TIPPED_ARROW);
         if (arrowSlots.get(0) == -1) {
            return;
         }

         int speedSlot = -1;
         int strengthSlot = -1;

         for (Integer slot : arrowSlots) {
            if (PotionUtils.getPotionFromItem(mc.player.inventory.getStackInSlot(slot)).getRegistryName().getResourcePath().contains("swiftness")) {
               speedSlot = slot;
            } else if (Objects.requireNonNull(PotionUtils.getPotionFromItem(mc.player.inventory.getStackInSlot(slot)).getRegistryName())
               .getResourcePath()
               .contains("strength")) {
               strengthSlot = slot;
            }
         }
      }
   }

   @Override
   public void onEnable() {
   }

   private int findBow() {
      return InventoryUtil.getItemHotbar(Items.BOW);
   }
}
