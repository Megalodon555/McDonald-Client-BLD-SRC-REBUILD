package me.perry.mcdonalds.mixin.mixins;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiNewChat;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({GuiNewChat.class})
public class MixinGuiNewChat extends Gui {
}
