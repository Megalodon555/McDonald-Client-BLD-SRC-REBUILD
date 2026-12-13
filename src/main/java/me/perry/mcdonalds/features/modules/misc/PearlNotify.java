package me.perry.mcdonalds.features.modules.misc;

import com.mojang.realmsclient.gui.ChatFormatting;
import java.util.HashMap;
import java.util.UUID;
import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.features.command.Command;
import me.perry.mcdonalds.features.modules.Module;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.player.EntityPlayer;

public class PearlNotify extends Module {
   private final HashMap<EntityPlayer, UUID> list = new HashMap<>();
   private Entity enderPearl;
   private boolean flag;

   public PearlNotify() {
      super("PearlNotify", "Notify pearl throws.", Module.Category.MISC, true, false, false);
   }

   @Override
   public void onEnable() {
      this.flag = true;
   }

   @Override
   public void onUpdate() {
      if (mc.world != null && mc.player != null) {
         this.enderPearl = null;

         for (Entity e : mc.world.loadedEntityList) {
            if (e instanceof EntityEnderPearl) {
               this.enderPearl = e;
               break;
            }
         }

         if (this.enderPearl == null) {
            this.flag = true;
         } else {
            EntityPlayer closestPlayer = null;

            for (EntityPlayer entity : mc.world.playerEntities) {
               if (closestPlayer == null) {
                  closestPlayer = entity;
               } else if (!(closestPlayer.getDistance(this.enderPearl) <= entity.getDistance(this.enderPearl))) {
                  closestPlayer = entity;
               }
            }

            if (closestPlayer == mc.player) {
               this.flag = false;
            }

            if (closestPlayer != null && this.flag) {
               String faceing = this.enderPearl.getHorizontalFacing().toString();
               if (faceing.equals("west")) {
                  faceing = "east";
               } else if (faceing.equals("east")) {
                  faceing = "west";
               }

               Command.sendMessage(
                  McDonalds.friendManager.isFriend(closestPlayer.getName())
                     ? ChatFormatting.AQUA + closestPlayer.getName() + ChatFormatting.DARK_GRAY + " has just thrown a pearl heading " + faceing + "!"
                     : ChatFormatting.RED + closestPlayer.getName() + ChatFormatting.DARK_GRAY + " has just thrown a pearl heading " + faceing + "!"
               );
               this.flag = false;
            }
         }
      }
   }
}
