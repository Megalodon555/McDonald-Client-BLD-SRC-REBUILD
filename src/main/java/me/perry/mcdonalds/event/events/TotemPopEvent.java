package me.perry.mcdonalds.event.events;

import me.perry.mcdonalds.event.EventStage;
import net.minecraft.entity.player.EntityPlayer;

public class TotemPopEvent extends EventStage {
   private final EntityPlayer entity;

   public TotemPopEvent(EntityPlayer entity) {
      this.entity = entity;
   }

   public EntityPlayer getEntity() {
      return this.entity;
   }
}
