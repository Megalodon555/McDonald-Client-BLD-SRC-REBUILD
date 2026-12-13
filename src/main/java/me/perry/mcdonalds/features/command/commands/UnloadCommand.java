package me.perry.mcdonalds.features.command.commands;

import me.perry.mcdonalds.McDonalds;
import me.perry.mcdonalds.features.command.Command;

public class UnloadCommand extends Command {
   public UnloadCommand() {
      super("unload", new String[0]);
   }

   @Override
   public void execute(String[] commands) {
      McDonalds.unload(true);
   }
}
