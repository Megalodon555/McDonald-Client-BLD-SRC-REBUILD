package me.perry.mcdonalds.event.events;

import me.perry.mcdonalds.event.EventStage;

public class KeyEvent extends EventStage {
   private final int key;

   public KeyEvent(int key) {
      this.key = key;
   }

   public int getKey() {
      return this.key;
   }
}
