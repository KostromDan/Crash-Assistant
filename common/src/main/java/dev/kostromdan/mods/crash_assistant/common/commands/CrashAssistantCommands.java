package dev.kostromdan.mods.crash_assistant.common.commands;

import com.mojang.blaze3d.Blaze3D;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import dev.kostromdan.mods.crash_assistant.common.CrashAssistant;
import dev.kostromdan.mods.crash_assistant.common_config.utils.HeapDumper;
import dev.kostromdan.mods.crash_assistant.common.utils.ManualCrashThrower;
import dev.kostromdan.mods.crash_assistant.common_config.utils.ThreadDumper;
import dev.kostromdan.mods.crash_assistant.common_config.config.CrashAssistantConfig;
import dev.kostromdan.mods.crash_assistant.common_config.lang.LanguageProvider;
import dev.kostromdan.mods.crash_assistant.common_config.mod_list.ModListDiff;
import dev.kostromdan.mods.crash_assistant.common_config.mod_list.ModListDiffStringBuilder;
import dev.kostromdan.mods.crash_assistant.common_config.mod_list.ModListUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestLiteralString;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class CrashAssistantCommands {
    public static final HashMap<String, String> supportedCrashCommands = new HashMap<String, String>() {{
        put("game", "Minecraft");
        put("jvm", "JVM");
        put("no_crash", "noCrash");
    }};
    public static final HashSet<String> supportedCrashArgs = new HashSet<String>() {{
        add("--withThreadDump");
        add("--withHeapDump");
        add("--GCBeforeHeapDump");
    }};
    public static Instant lastCrashCommand = Instant.ofEpochMilli(0);
    public static boolean isDeadLocked = false;

    public static LiteralArgumentBuilder<CommandSourceStack> getCommands() {
        return getCommands(SuggestionProviders.serverOnly((server, context, builder) -> CrashArgsSuggestions.INSTANCE.generate(context, builder)));
    }

    public static LiteralArgumentBuilder<CommandSourceStack> getClientCommands() {
        return getCommands(CrashArgsSuggestions.INSTANCE.toBrigadier());
    }

    private static LiteralArgumentBuilder<CommandSourceStack> getCommands(SuggestionProvider<CommandSourceStack> flagSuggestions) {
        var root = Commands.literal("crash_assistant")
                .then(Commands.literal("modlist")
                        .then(Commands.literal("save")
                                .executes(CrashAssistantCommands::saveModlist)
                        ).then(Commands.literal("diff")
                                .executes(CrashAssistantCommands::showDiff)
                        ));
//        root.then(Commands.literal("deadlock_integrated_server")
//                        .then(Commands.literal("start")
//                                .executes(CrashAssistantCommands::deadlockIntegratedServer))
//                        .then(Commands.literal("release")
//                                .executes(CrashAssistantCommands::releaseIntegratedServer)));
        if (CrashAssistantConfig.getBoolean("crash_command.enabled")) {
            root.then(Commands.literal("crash")
                    .then(Commands.argument("to_crash", StringArgument.string())
                            .suggests(new SuggestLiteralString(List.copyOf(supportedCrashCommands.keySet())).toBrigadier())
                            .executes(CrashAssistantCommands::crash)
                            .then(getCrashArg(1, flagSuggestions)
                                    .then(getCrashArg(2, flagSuggestions)
                                            .then(getCrashArg(3, flagSuggestions))))));
        }
        return root;
    }

    public static Component getModConfigComponent() {
        return Component.literal("[mod config]")
                .withStyle(style -> style
                        .withColor(ChatFormatting.YELLOW)
                        .withClickEvent(new ClickEvent.OpenFile(CrashAssistantConfig.getConfigPath()))
                        .withHoverEvent(new HoverEvent.ShowText(Component.literal(LanguageProvider.get("commands.mod_config_tooltip"))))
                );
    }

    public static Component getCopyNicknameComponent(String playerNickname) {
        return Component.literal("[nickname]")
                .withStyle(style -> style
                        .withColor(ChatFormatting.YELLOW)
                        .withClickEvent(new ClickEvent.CopyToClipboard('"' + playerNickname + '"'))
                        .withHoverEvent(new HoverEvent.ShowText(Component.literal(LanguageProvider.get("commands.nickname_tooltip"))))
                );
    }

    public static Component getCopyDiffComponent(ModListDiffStringBuilder diff) {
        return Component.literal("[" + LanguageProvider.get("commands.diff_copy") + "]")
                .withStyle(style -> style
                        .withColor(ChatFormatting.YELLOW)
                        .withClickEvent(new ClickEvent.CopyToClipboard(diff.toText()))
                        .withHoverEvent(new HoverEvent.ShowText(Component.literal(LanguageProvider.get("commands.diff_tooltip"))))
                );
    }

    public static void sendClientMsg(Component message) {
        Minecraft.getInstance().execute(() -> {
            Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(message);
        });
    }

    public static boolean checkModlistFeatureEnabled() {
        LanguageProvider.updateLang();
        if (CrashAssistantConfig.getBoolean("modpack_modlist.enabled")) {
            return true;
        }
        MutableComponent msg = Component.empty();
        msg.append(Component.literal(LanguageProvider.get("commands.modlist_disabled_error_msg")));
        msg.append(getModConfigComponent());
        msg.withStyle(ChatFormatting.RED);

        sendClientMsg(msg);
        return false;
    }

    public static int saveModlist(CommandContext<?> context) {
        if (!checkModlistFeatureEnabled()) {
            return 0;
        }

        MutableComponent msg = Component.empty();

        if (CrashAssistantConfig.getModpackCreators().contains(CrashAssistant.playerNickname)) {
            ModListUtils.saveCurrentModList();
            msg.append(Component.literal(LanguageProvider.get("commands.modlist_overwritten_success")));
            if (CrashAssistantConfig.getBoolean("modpack_modlist.auto_update")) {
                msg.append(Component.literal(LanguageProvider.get("commands.modlist_auto_update_msg"))
                        .withStyle(style -> style.withColor(ChatFormatting.WHITE)));
            } else {
                msg.append(Component.literal(LanguageProvider.get("commands.modlist_enable_auto_update_msg"))
                        .withStyle(style -> style.withColor(ChatFormatting.WHITE)));
            }
            msg.append(getModConfigComponent());
            msg.withStyle(ChatFormatting.GREEN);
        } else {
            msg.append(Component.literal(LanguageProvider.get("commands.not_creator_error_msg")));
            msg.append(getCopyNicknameComponent(CrashAssistant.playerNickname));
            msg.append(Component.literal(LanguageProvider.get("commands.add_to_creator_list_msg")));
            msg.append(getModConfigComponent());
            msg.withStyle(ChatFormatting.RED);
        }

        sendClientMsg(msg);
        return 0;
    }

    public static int showDiff(CommandContext<?> context) {
        if (!checkModlistFeatureEnabled()) {
            return 0;
        }
        ModListDiff diff = ModListDiff.getDiff(false);
        MutableComponent msg = new ComponentModListDiffStringBuilder(diff.generateDiffMsg(false)).toComponent();
        msg.append(getCopyDiffComponent(diff.generateDiffMsg(true)));
        sendClientMsg(msg);
        return 0;
    }

    private static int deadlockIntegratedServer(CommandContext<?> context) {
        Minecraft.getInstance().getSingleplayerServer().execute(() -> {
            isDeadLocked = true;
            while (isDeadLocked) {
            }
        });
        return 0;
    }

    private static int releaseIntegratedServer(CommandContext<?> context) {
        isDeadLocked = false;
        return 0;
    }

    public static int crash(CommandContext<?> context) {
        if (!CrashAssistantConfig.getBoolean("crash_command.enabled")) return 0;
        LanguageProvider.updateLang();
        MutableComponent msg = Component.empty();
        String toCrash = "null";
        try {
            toCrash = context.getArgument("to_crash", String.class);
            if (!supportedCrashCommands.containsKey(toCrash)) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException ignored) {
            sendClientMsg(Component.literal(LanguageProvider.get("commands.crash_command_validation_failed_to_crash") + " '" + toCrash + "'").withStyle(style -> style.withColor(ChatFormatting.RED)));
            return 0;
        }
        toCrash = supportedCrashCommands.get(toCrash);

        int secondsToCrash = CrashAssistantConfig.get("crash_command.seconds");
        boolean noCrash = Objects.equals(toCrash, "noCrash");
        if (secondsToCrash <= 0 || Instant.now().isBefore(lastCrashCommand.plusSeconds(secondsToCrash)) || noCrash) {
            List<String> args = parseCrashArgs(context);
            String finalToCrash = toCrash;
            new Thread(() -> {
                if (!validateCrashArgs(args)) return;
                if (!args.isEmpty()) {
                    sendClientMsg(Component.literal(LanguageProvider.get("commands.crash_command_applying_args")).withStyle(style -> style.withColor(ChatFormatting.YELLOW)));
                    try {
                        Thread.sleep(100); // Wait while main thread will send msg, since next operations are blocking all threads.
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
                if (args.contains("--withThreadDump")) {
                    CrashAssistant.LOGGER.error("Detected '--withThreadDump' crash command argument. ThreadDump:\n" + ThreadDumper.obtainThreadDump());
                }
                if (args.contains("--withHeapDump")) {
                    if (args.contains("--GCBeforeHeapDump")) {
                        CrashAssistant.LOGGER.error("Detected '--GCBeforeHeapDump' crash command argument. Performing garbage collection before heap dump.");
                        System.gc();
                    }
                    CrashAssistant.LOGGER.error("Detected '--withHeapDump' crash command argument. Creating heap dump.");
                    try {
                        CrashAssistant.LOGGER.error("Created heap dump at: " + HeapDumper.createHeapDump());
                    } catch (Exception e) {
                        CrashAssistant.LOGGER.error("Failed to create heap dump.", e);
                    }
                }

                if (!noCrash) {
                    sendClientMsg(Component.literal(LanguageProvider.get("commands.crash_command_crashing")).withStyle(style -> style.withColor(ChatFormatting.RED)));
                } else {
                    sendClientMsg(Component.literal(LanguageProvider.get("commands.crash_command_done")));
                }

                if (Objects.equals(finalToCrash, "Minecraft")) {
                    Minecraft.getInstance().execute(() -> {
                        // Todo: doesn't work if integrated server deadlocked.
                        ManualCrashThrower.crashGame("Minecraft crashed by '/crash_assistant crash' command.");
                    });
                } else if (Objects.equals(finalToCrash, "JVM")) {
                    CrashAssistant.LOGGER.error("JVM crashed by '/crash_assistant crash jvm' command.");
                    Blaze3D.youJustLostTheGame();
                }
            }).start();
            return 0;
        }
        lastCrashCommand = Instant.now();

        msg.append(Component.literal(LanguageProvider.get("commands.crash_command_1")));
        msg.append(Component.literal(toCrash).withStyle(style -> style.withColor(ChatFormatting.YELLOW)));
        msg.append(Component.literal(LanguageProvider.get("commands.crash_command_2")));
        msg.append(Component.literal(Integer.toString(secondsToCrash)).withStyle(style -> style.withColor(ChatFormatting.YELLOW)));
        msg.append(Component.literal(LanguageProvider.get("commands.crash_command_3")));
        msg.withStyle(style -> style.withColor(ChatFormatting.RED));
        sendClientMsg(msg);
        return 0;
    }

    public static boolean validateCrashArgs(List<String> args) {
        for (String arg : args) {
            if (!supportedCrashArgs.contains(arg)) {
                sendClientMsg(Component.literal(LanguageProvider.get("commands.crash_command_validation_failed") + " '" + arg + "'").withStyle(style -> style.withColor(ChatFormatting.RED)));
                return false;
            }
        }
        return true;
    }

    public static List<String> parseCrashArgs(CommandContext<?> context) {
        List<String> args = new ArrayList<>();
        for (int i = 1; i <= supportedCrashArgs.size(); i++) {
            try {
                args.add(context.getArgument("arg" + i, String.class));
            } catch (IllegalArgumentException ignored) {
                break;
            }
        }
        return args;
    }

    private static RequiredArgumentBuilder<CommandSourceStack, String> getCrashArg(int i, SuggestionProvider<CommandSourceStack> suggestions) {
        return Commands.argument("arg" + i, StringArgument.string())
                .suggests(suggestions)
                .executes(CrashAssistantCommands::crash);
    }

    private enum CrashArgsSuggestions implements SerializableCustomSuggestion {
        INSTANCE;

        private static final Type<CrashArgsSuggestions> TYPE = SerializableCustomSuggestion.singletonType(INSTANCE);

        // The client handles completions locally. Use vanilla literals when describing its tree.
        @Override
        public SerializableCustomSuggestion serializable() {
            return new SuggestLiteralString(List.copyOf(supportedCrashArgs));
        }

        @Override
        public Type<CrashArgsSuggestions> type() {
            return TYPE;
        }

        @Override
        public CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
            List<String> existingArgs = parseCrashArgs(context);
            for (String e : supportedCrashArgs) {
                if (existingArgs.contains(e)) continue;
                if (Objects.equals(e, "--GCBeforeHeapDump") && !existingArgs.contains("--withHeapDump")) continue;
                builder.suggest(e);
            }
            return builder.buildFuture();
        }
    }

    public static class ComponentModListDiffStringBuilder extends ModListDiffStringBuilder {
        ComponentModListDiffStringBuilder(ModListDiffStringBuilder modListDiffStringBuilder) {
            this.sb = modListDiffStringBuilder.sb;
        }

        public MutableComponent toComponent() {
            MutableComponent msg = Component.empty();
            for (ColoredString cs : sb) {
                if (cs.getColor().isEmpty()) {
                    msg.append(cs.getText());
                } else {
                    msg.append(Component.literal(cs.getText()).withStyle(
                            style -> style.withColor(Enum.valueOf(ChatFormatting.class, cs.getColor().toUpperCase()))));
                }
                if (cs.isEndsWithNewLine()) {
                    msg.append("\n");
                }
            }
            return msg;
        }
    }
}