package me.perry.mcdonalds.features.command.commands;

import com.mojang.realmsclient.gui.ChatFormatting;
import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.features.command.Command;
import me.perry.mcdonalds.manager.FriendManager;

public class FriendCommand extends Command {
   public FriendCommand() {
      super("friend", new String[]{"<add/del/name/clear>", "<name>"});
   }

   @Override
   public void execute(String[] commands) {
      if (commands.length != 1) {
         if (commands.length == 2) {
            String var8 = commands[0];
            byte var10 = -1;
            switch (var8.hashCode()) {
               case 108404047:
                  if (var8.equals("reset")) {
                     var10 = 0;
                  }
               default:
                  switch (var10) {
                     case 0:
                        McDonalds.friendManager.onLoad();
                        sendMessage("Friends got reset.");
                        return;
                     default:
                        sendMessage(commands[0] + (McDonalds.friendManager.isFriend(commands[0]) ? " is friended." : " isn't friended."));
                  }
            }
         } else {
            if (commands.length >= 2) {
               String var7 = commands[0];
               switch (var7) {
                  case "add":
                     McDonalds.friendManager.addFriend(commands[1]);
                     sendMessage(ChatFormatting.GREEN + commands[1] + " has been friended");
                     return;
                  case "del":
                     McDonalds.friendManager.removeFriend(commands[1]);
                     sendMessage(ChatFormatting.RED + commands[1] + " has been unfriended");
                     return;
                  default:
                     sendMessage("Unknown Command, try friend add/del (name)");
               }
            }
         }
      } else {
         if (McDonalds.friendManager.getFriends().isEmpty()) {
            sendMessage("Friend list empty D:.");
         } else {
            String f = "Friends: ";

            for (FriendManager.Friend friend : McDonalds.friendManager.getFriends()) {
               try {
                  f = f + friend.getUsername() + ", ";
               } catch (Exception var6) {
               }
            }

            sendMessage(f);
         }
      }
   }
}
