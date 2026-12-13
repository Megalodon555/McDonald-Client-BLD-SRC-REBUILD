package me.perry.mcdonalds.features.command.commands;

import com.mojang.realmsclient.gui.ChatFormatting;
import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.features.command.Command;

public class HelpCommand extends Command {
   public HelpCommand() {
      super("help");
   }

   @Override
   public void execute(String[] commands) {
      sendMessage("Commands: ");

      for (Command command : McDonalds.commandManager.getCommands()) {
         sendMessage(ChatFormatting.GRAY + McDonalds.commandManager.getPrefix() + command.getName());
      }
   }
}
