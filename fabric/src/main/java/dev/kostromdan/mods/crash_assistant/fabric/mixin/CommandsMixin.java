package dev.kostromdan.mods.crash_assistant.fabric.mixin;

import com.mojang.brigadier.CommandDispatcher;
import dev.kostromdan.mods.crash_assistant.common.commands.CrashAssistantCommands;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public class CommandsMixin {
    @Inject(method = "registerVanillaCommands", at = @At("RETURN"))
    private static void registerCrashAssistantCommands(CommandDispatcher<CommandSourceStack> dispatcher,
                                                      Commands.CommandSelection selection,
                                                      CommandBuildContext context, CallbackInfo ci) {
        if (selection == Commands.CommandSelection.INTEGRATED) {
            dispatcher.register(CrashAssistantCommands.getCommands());
        }
    }
}
