package com.coint.economy.pricecalc;

import com.coint.economy.economy.GluonMath;
import com.coint.economy.economy.PriceImporter;
import com.coint.economy.network.EconomyNetwork;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Map;

/**
 * {@code /coint price ...} — calculator, public minimum prices and diagnostics.
 *
 * <p>Attached to the unified {@code /coint} tree. All subcommands are OP2.</p>
 */
@EventBusSubscriber(modid = "coint_ui")
public final class PriceCalcCommands {
    public static final String PERMISSION = "coint_economy.pricecalc.command";

    private PriceCalcCommands() {}

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        // The price node lives under /coint; COINT_UI attaches it.
    }

    /** Node attached to the unified {@code /coint} tree. */
    public static com.mojang.brigadier.tree.LiteralCommandNode<CommandSourceStack> cointSubtree() {
        return subtree("price").build();
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> subtree(String name) {
        return Commands.literal(name).requires(PriceCalcCommands::hasAccess)
                .then(Commands.literal("reload").executes(PriceCalcCommands::reload))
                .then(Commands.literal("status").executes(PriceCalcCommands::status))
                .then(Commands.literal("clear").executes(PriceCalcCommands::clear))
                .then(Commands.literal("calc").executes(PriceCalcCommands::calc))
                .then(Commands.literal("tooltip").executes(ctx -> tooltip(ctx, -1)))
                .then(Commands.literal("system")
                        .executes(ctx -> tooltip(ctx, -1))
                        .then(Commands.literal("on").executes(ctx -> tooltip(ctx, 1)))
                        .then(Commands.literal("off").executes(ctx -> tooltip(ctx, 0))))
                .then(Commands.literal("blacklist")
                        .executes(PriceCalcCommands::blacklistStatus)
                        .then(Commands.literal("clear").executes(PriceCalcCommands::blacklistClear)))
                .then(Commands.literal("base")
                        .then(Commands.literal("tag")
                                .then(Commands.argument("id", ResourceLocationArgument.id())
                                        .then(Commands.argument("price", DoubleArgumentType.doubleArg(0D))
                                                .executes(c -> setBasePrice(c, "tag")))))
                        .then(Commands.literal("item")
                                .then(Commands.argument("id", ResourceLocationArgument.id())
                                        .then(Commands.argument("price", DoubleArgumentType.doubleArg(0D))
                                                .executes(c -> setBasePrice(c, "item")))))
                        .then(Commands.literal("fluid")
                                .then(Commands.argument("id", ResourceLocationArgument.id())
                                        .then(Commands.argument("price", DoubleArgumentType.doubleArg(0D))
                                                .executes(c -> setBasePrice(c, "fluid"))))))
                .then(Commands.literal("min")
                        .then(Commands.literal("set")
                                .then(Commands.argument("id", StringArgumentType.string())
                                        .suggests((ctx, b) -> SharedSuggestionProvider.suggest(
                                                PublicPricesStorage.snapshot().keySet(), b))
                                        .then(Commands.argument("price", DoubleArgumentType.doubleArg(0D))
                                                .executes(PriceCalcCommands::setMin))))
                        .then(Commands.literal("remove")
                                .then(Commands.argument("id", StringArgumentType.string())
                                        .executes(PriceCalcCommands::removeMin)))
                        .then(Commands.literal("list").executes(PriceCalcCommands::listMin)));
    }

    private static boolean hasAccess(CommandSourceStack source) {
        Entity entity = source.getEntity();
        if (!(entity instanceof ServerPlayer serverPlayer)) return false;
        return source.hasPermission(2) || serverPlayer.hasPermissions(2);
    }

    /* ---------------------------------------------------------------- simple */

    private static int reload(CommandContext<CommandSourceStack> ctx) {
        PriceImporter.reload();
        try {
            PriceCalcStorage.reloadSafely();
        } catch (Exception ignored) {
            // broken price files keep the previous in-memory layer
        }
        PublicPricesStorage.reload();
        PriceCalcNetwork.broadcastPublicPrices();
        ctx.getSource().sendSuccess(() -> Component.literal(
                        "Базовые цены перезагружены: " + PriceCalcStorage.getBaseItemPriceCount()
                                + " предметов, " + PriceCalcStorage.getBaseFluidPriceCount()
                                + " жидкостей, " + PriceCalcStorage.getBaseTagPriceCount()
                                + " тегов; минималок: " + PublicPricesStorage.size())
                .withStyle(ChatFormatting.GOLD), true);
        ServerPlayer player = ctx.getSource().getPlayer();
        if (player != null) EconomyNetwork.pushSnapshot(player);
        return 1;
    }

    private static int status(CommandContext<CommandSourceStack> ctx) {
        ctx.getSource().sendSuccess(() -> Component.literal(
                        "Цены: " + PriceCalcStorage.getBaseItemPriceCount() + " base-предметов, "
                                + PriceCalcStorage.getBaseFluidPriceCount() + " base-жидкостей, "
                                + PriceCalcStorage.getBaseTagPriceCount() + " base-тегов; "
                                + PriceCalcStorage.getComputedPriceCount() + " посчитанных; "
                                + PublicPricesStorage.size() + " минималок")
                .withStyle(ChatFormatting.GRAY), false);
        return 1;
    }

    private static int clear(CommandContext<CommandSourceStack> ctx) {
        try {
            PriceCalcStorage.clearComputedSafely();
            PriceImporter.reload();
            ctx.getSource().sendSuccess(() -> Component.literal(
                            "Вычисленные цены очищены.").withStyle(ChatFormatting.GREEN), true);
            return 1;
        } catch (Exception e) {
            ctx.getSource().sendFailure(Component.literal("Не удалось очистить: " + e.getMessage()));
            return 0;
        }
    }

    private static int calc(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player = ctx.getSource().getPlayer();
        if (player == null) {
            ctx.getSource().sendFailure(Component.literal("Только для игрока."));
            return 0;
        }
        if (player.getMainHandItem().isEmpty()) {
            ctx.getSource().sendFailure(Component.literal("Возьми предмет в руку."));
            return 0;
        }
        PriceCalcService.request(player, "");
        return 1;
    }

    private static int tooltip(CommandContext<CommandSourceStack> ctx, int mode) {
        ServerPlayer player = ctx.getSource().getPlayer();
        if (player == null) {
            ctx.getSource().sendFailure(Component.literal("Только для игрока."));
            return 0;
        }
        PriceCalcNetwork.sendAccess(player);
        int action = mode < 0 ? PriceCalcNetwork.PriceCalcCommandPacket.TOGGLE_TOOLTIP
                : mode == 1 ? PriceCalcNetwork.PriceCalcCommandPacket.ENABLE_TOOLTIP
                : PriceCalcNetwork.PriceCalcCommandPacket.DISABLE_TOOLTIP;
        PriceCalcNetwork.sendCommand(player, action);
        return 1;
    }

    /* ------------------------------------------------------------------ base */

    private static int setBasePrice(CommandContext<CommandSourceStack> ctx, String kind) {
        String id = ResourceLocationArgument.getId(ctx, "id").toString();
        double price = DoubleArgumentType.getDouble(ctx, "price");
        try {
            if ("tag".equals(kind)) {
                PriceCalcStorage.setTagUnitPrice(id, price);
            } else if ("fluid".equals(kind)) {
                PriceCalcStorage.setFluidUnitPrice(id, price);
            } else {
                PriceCalcStorage.setItemUnitPrice(id, price);
            }
        } catch (Exception e) {
            ctx.getSource().sendFailure(Component.literal("Не удалось сохранить цену: " + e.getMessage()));
            return 0;
        }

        PriceImporter.reload();
        ServerPlayer player = ctx.getSource().getPlayer();
        if (player != null) {
            PriceCalcService.retryPending(player);
            EconomyNetwork.pushSnapshot(player);
        }
        String display = "tag".equals(kind) ? "#" + id : id;
        ctx.getSource().sendSuccess(() -> Component.literal("Базовая цена " + display + " = " + price)
                .withStyle(ChatFormatting.GOLD), true);
        return 1;
    }

    /* ------------------------------------------------------------ minimums */

    private static int setMin(CommandContext<CommandSourceStack> ctx) {
        String id = StringArgumentType.getString(ctx, "id");
        double price = DoubleArgumentType.getDouble(ctx, "price");
        long units = GluonMath.fromDisplay(Math.max(0D, price));
        PublicPricesStorage.set(id, units);
        PriceCalcNetwork.broadcastPublicPrices();
        ctx.getSource().sendSuccess(() -> Component.literal(
                        "Минималка " + id + " = " + GluonMath.formatPlain(units) + " G")
                .withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int removeMin(CommandContext<CommandSourceStack> ctx) {
        String id = StringArgumentType.getString(ctx, "id");
        boolean removed = PublicPricesStorage.remove(id);
        PriceCalcNetwork.broadcastPublicPrices();
        if (!removed) {
            ctx.getSource().sendFailure(Component.literal("Минималка не найдена: " + id));
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.literal("Минималка удалена: " + id)
                .withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int listMin(CommandContext<CommandSourceStack> ctx) {
        Map<String, Long> all = PublicPricesStorage.snapshot();
        if (all.isEmpty()) {
            ctx.getSource().sendSuccess(() -> Component.literal(
                    "Минималок пока нет: /coint price min set <item> <цена>"), false);
            return 1;
        }
        int shown = 0;
        for (Map.Entry<String, Long> e : all.entrySet()) {
            if (shown++ >= 20) {
                ctx.getSource().sendSuccess(() -> Component.literal("… и ещё " + (all.size() - 20))
                        .withStyle(ChatFormatting.GRAY), false);
                break;
            }
            ctx.getSource().sendSuccess(() -> Component.literal(
                            e.getKey() + " = " + GluonMath.formatPlain(e.getValue()) + " G")
                    .withStyle(ChatFormatting.GRAY), false);
        }
        return 1;
    }

    /* ------------------------------------------------------------- blacklist */

    private static int blacklistStatus(CommandContext<CommandSourceStack> ctx) {
        ctx.getSource().sendSuccess(() -> Component.literal(
                        "Машин в чёрном списке: " + PriceCalcStorage.getMachineBlacklistCount())
                .withStyle(ChatFormatting.GRAY), false);
        return 1;
    }

    private static int blacklistClear(CommandContext<CommandSourceStack> ctx) {
        for (String id : PriceCalcStorage.getMachineBlacklist()) {
            try {
                PriceCalcStorage.setMachineCategoryBlacklistedSafely(id, false);
            } catch (Exception ignored) {
            }
        }
        ctx.getSource().sendSuccess(() -> Component.literal("Чёрный список машин очищен.")
                .withStyle(ChatFormatting.GREEN), true);
        return 1;
    }
}
