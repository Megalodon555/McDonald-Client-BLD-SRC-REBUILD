package me.perry.mcdonalds.features.modules.player;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import me.perry.mcdonalds.features.command.Command;
import me.perry.mcdonalds.features.modules.Module;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import org.apache.commons.io.IOUtils;

public class FakePlayer extends Module {
   private final String name = "McDonalds";
   private EntityOtherPlayerMP _fakePlayer;

   public FakePlayer() {
      super("FakePlayer", "Spawns a FakePlayer for testing", Module.Category.PLAYER, false, false, false);
   }

   public static String getUuid(String name) {
      JsonParser parser = new JsonParser();
      String url = "https://api.mojang.com/users/profiles/minecraft/" + name;

      try {
         String UUIDJson = IOUtils.toString(new URL(url), StandardCharsets.UTF_8);
         if (UUIDJson.isEmpty()) {
            return "invalid name";
         } else {
            JsonObject UUIDObject = (JsonObject)parser.parse(UUIDJson);
            return reformatUuid(UUIDObject.get("id").toString());
         }
      } catch (Exception var5) {
         var5.printStackTrace();
         return "error";
      }
   }

   private static String reformatUuid(String uuid) {
      String longUuid = "";
      longUuid = longUuid + uuid.substring(1, 9) + "-";
      longUuid = longUuid + uuid.substring(9, 13) + "-";
      longUuid = longUuid + uuid.substring(13, 17) + "-";
      longUuid = longUuid + uuid.substring(17, 21) + "-";
      return longUuid + uuid.substring(21, 33);
   }

   @Override
   public void onEnable() {
      if (fullNullCheck()) {
         this.disable();
      } else {
         this._fakePlayer = null;
         if (mc.player != null) {
            try {
               this._fakePlayer = new EntityOtherPlayerMP(mc.world, new GameProfile(UUID.fromString(getUuid("McDonalds")), "McDonalds"));
            } catch (Exception var2) {
               this._fakePlayer = new EntityOtherPlayerMP(
                  mc.world, new GameProfile(UUID.fromString("c46feba4-46ce-456d-a07b-b2d9da413265"), "McDonalds")
               );
               Command.sendMessage("Failed to load uuid, setting another one.");
            }

            Command.sendMessage(String.format("%s has been spawned.", "McDonalds"));
            this._fakePlayer.copyLocationAndAnglesFrom(mc.player);
            this._fakePlayer.rotationYawHead = mc.player.rotationYawHead;
            mc.world.addEntityToWorld(-100, this._fakePlayer);
         }
      }
   }

   @Override
   public void onDisable() {
      if (mc.world != null && mc.player != null) {
         super.onDisable();
         mc.world.removeEntity(this._fakePlayer);
      }
   }
}
