package me.perry.mcdonalds.features.modules.misc;

import me.perry.mcdonalds.event.events.PacketEvent;
import me.perry.mcdonalds.features.modules.Module;
import me.perry.mcdonalds.features.setting.Setting;
import me.perry.mcdonalds.util.Timer;
import net.minecraft.network.play.client.CPacketChatMessage;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ChatModifier extends Module {
   private static ChatModifier INSTANCE = new ChatModifier();
   private final Timer timer = new Timer();
   public Setting<ChatModifier.Suffix> suffix = this.register(new Setting<>("Suffix", ChatModifier.Suffix.MCDONALDS, "Your Suffix."));

   public ChatModifier() {
      super("ChatSuffix", "Modifies your chat", Module.Category.MISC, true, false, false);
      this.setInstance();
   }

   public static ChatModifier getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new ChatModifier();
      }

      return INSTANCE;
   }

   private void setInstance() {
      INSTANCE = this;
   }

   @SubscribeEvent
   public void onPacketSend(PacketEvent.Send event) {
      if (event.getStage() == 0 && event.getPacket() instanceof CPacketChatMessage) {
         CPacketChatMessage packet = event.getPacket();
         String s = packet.getMessage();
         if (s.startsWith("/")) {
            return;
         }

         switch ((ChatModifier.Suffix)this.suffix.getValue()) {
            case MCDONALDS:
               s = s + " ⏐ ᴍᴄᴅᴏɴᴀʟᴅꜱ ᴄʟɪᴇɴᴛ";
            default:
               if (s.length() >= 256) {
                  s = s.substring(0, 256);
               }

               packet.message = s;
         }
      }
   }

   public static enum Suffix {
      MCDONALDS;
   }
}
