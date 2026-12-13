package me.perry.mcdonalds.features.modules.player;

import java.util.Map;
import java.util.Queue;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.InventoryUtil;
import me.perry.mcdonalds.util.Timer;
import me.perry.mcdonalds.util.Util;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class Replenish extends Module {
   private final Setting<Integer> threshold = this.register(new Setting<>("Threshold", 0, 0, 63));
   private final Setting<Integer> replenishments = this.register(new Setting<>("Fill delay", 0, 0, 1000));
   private final Setting<Integer> updates = this.register(new Setting<>("Delay", 100, 0, 1000));
   private final Setting<Integer> actions = this.register(new Setting<>("Actions", 2, 1, 30));
   private final Timer timer = new Timer();
   private final Timer replenishTimer = new Timer();
   private Map<Integer, ItemStack> hotbar = new ConcurrentHashMap<>();
   private final Queue<InventoryUtil.Task> taskList = new ConcurrentLinkedQueue<>();

   public Replenish() {
      super("Hotbar Refill", "refills your hotbar", Module.Category.PLAYER, false, false, false);
   }

   @Override
   public void onUpdate() {
      if (this.timer.passedMs((long)this.updates.getValue().intValue())) {
         this.mapHotbar();
      }

      if (this.replenishTimer.passedMs((long)this.replenishments.getValue().intValue())) {
         for (int i = 0; i < this.actions.getValue(); i++) {
            InventoryUtil.Task task = this.taskList.poll();
            if (task != null) {
               task.run();
            }
         }

         this.replenishTimer.reset();
      }
   }

   @Override
   public void onDisable() {
      this.hotbar.clear();
   }

   @Override
   public void onLogout() {
      this.onDisable();
   }

   private void mapHotbar() {
      Map<Integer, ItemStack> map = new ConcurrentHashMap<>();

      for (int i = 0; i < 9; i++) {
         ItemStack stack = Util.mc.player.inventory.getStackInSlot(i);
         map.put(i, stack);
      }

      if (this.hotbar.isEmpty()) {
         this.hotbar = map;
      } else {
         Map<Integer, Integer> fromTo = new ConcurrentHashMap<>();

         for (Entry<Integer, ItemStack> hotbarItem : map.entrySet()) {
            ItemStack stack = hotbarItem.getValue();
            Integer slotKey = hotbarItem.getKey();
            if (slotKey != null
               && stack != null
               && (
                  stack.isEmpty
                     || stack.getItem() == Items.AIR
                     || stack.stackSize <= this.threshold.getValue() && stack.stackSize < stack.getMaxStackSize()
               )) {
               ItemStack previousStack = hotbarItem.getValue();
               if (stack.isEmpty || stack.getItem() != Items.AIR) {
                  previousStack = this.hotbar.get(slotKey);
               }

               if (previousStack != null && !previousStack.isEmpty && previousStack.getItem() != Items.AIR) {
                  int replenishSlot = this.getReplenishSlot(previousStack);
                  if (replenishSlot != -1) {
                     fromTo.put(replenishSlot, InventoryUtil.convertHotbarToInv(slotKey));
                  }
               }
            }
         }

         if (!fromTo.isEmpty()) {
            for (Entry<Integer, Integer> slotMove : fromTo.entrySet()) {
               this.taskList.add(new InventoryUtil.Task(slotMove.getKey()));
               this.taskList.add(new InventoryUtil.Task(slotMove.getValue()));
               this.taskList.add(new InventoryUtil.Task(slotMove.getKey()));
               this.taskList.add(new InventoryUtil.Task());
            }
         }

         this.hotbar = map;
      }
   }

   private int getReplenishSlot(ItemStack stack) {
      AtomicInteger slot = new AtomicInteger();
      slot.set(-1);

      for (Entry<Integer, ItemStack> entry : InventoryUtil.getInventoryAndHotbarSlots().entrySet()) {
         if (entry.getKey() < 36 && InventoryUtil.areStacksCompatible(stack, entry.getValue())) {
            slot.set(entry.getKey());
            return slot.get();
         }
      }

      return slot.get();
   }
}
