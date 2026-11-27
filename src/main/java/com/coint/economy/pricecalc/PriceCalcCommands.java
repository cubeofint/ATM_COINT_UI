package com.coint.economy.pricecalc;

import com.coint.economy.economy.PriceImporter;
import com.coint.economy.network.EconomyNetwork;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/**
 * {@code /coint price ...} — base price administration for the ATM10 port.
 *
 * <p>The GT recipe calculator was retired with the 1.21 port: it depended on EMI and on
 * GregTech recipe/EU data that do not exist in All the Mods 10. What remains is the part the
 * terminal actually consumes: the editable base price files and their reload into
 * {@link com.coint.economy.economy.PriceRegistry}.</p>
 */
@EventBusSubscriber(modid = "coint_ui")
public final class PriceCalcCommands {
   public static final String PERMISSION = "coint_economy.pricecalc.command";

   private PriceCalcCommands() {
   }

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
         .then(Commands.literal("reload")
            .executes(PriceCalcCommands::reload))
         .then(Commands.literal("status")
            .executes(PriceCalcCommands::status))
         .then(Commands.literal("base")
            .then(Commands.literal("tag")
               .then(Commands.argument("id", ResourceLocationArgument.id())
                  .then(Commands.argument("price", DoubleArgumentType.doubleArg(0.0D))
                     .executes(c -> setBasePrice(c, "tag")))))
            .then(Commands.literal("item")
               .then(Commands.argument("id", ResourceLocationArgument.id())
                  .then(Commands.argument("price", DoubleArgumentType.doubleArg(0.0D))
                     .executes(c -> setBasePrice(c, "item")))))
            .then(Commands.literal("fluid")
               .then(Commands.argument("id", ResourceLocationArgument.id())
                  .then(Commands.argument("price", DoubleArgumentType.doubleArg(0.0D))
                     .executes(c -> setBasePrice(c, "fluid"))))));
   }

   private static boolean hasAccess(CommandSourceStack source) {
      Entity entity = source.getEntity();
      if (!(entity instanceof ServerPlayer serverplayer)) {
         return false;
      }
      return source.hasPermission(2) || hasAccess(serverplayer);
   }

   static boolean hasAccess(ServerPlayer player) {
      return player.hasPermissions(2);
   }

   private static int reload(CommandContext<CommandSourceStack> context) {
      PriceImporter.reload();
      context.getSource().sendSuccess(() -> Component.literal(
            "Базовые цены перезагружены: " + PriceCalcStorage.getBaseItemPriceCount() + " предметов, "
                  + PriceCalcStorage.getBaseFluidPriceCount() + " жидкостей, "
                  + PriceCalcStorage.getBaseTagPriceCount() + " тегов")
            .withStyle(ChatFormatting.GOLD), true);
      ServerPlayer player = context.getSource().getPlayer();
      if (player != null) {
         EconomyNetwork.pushSnapshot(player);
      }
      return 1;
   }

   private static int status(CommandContext<CommandSourceStack> context) {
      context.getSource().sendSuccess(() -> Component.literal(
            "Цены: " + PriceCalcStorage.getBaseItemPriceCount() + " предметов, "
                  + PriceCalcStorage.getBaseFluidPriceCount() + " жидкостей, "
                  + PriceCalcStorage.getBaseTagPriceCount() + " тегов; "
                  + PriceCalcStorage.getComputedPriceCount() + " посчитанных")
            .withStyle(ChatFormatting.GRAY), false);
      return 1;
   }

   /** Saves a base price (tag/item/fluid) and re-imports the price registry. */
   private static int setBasePrice(CommandContext<CommandSourceStack> context, String kind) {
      String id = ResourceLocationArgument.getId(context, "id").toString();
      double price = DoubleArgumentType.getDouble(context, "price");
      try {
         if ("tag".equals(kind)) {
            PriceCalcStorage.setTagUnitPrice(id, price);
         } else if ("fluid".equals(kind)) {
            PriceCalcStorage.setFluidUnitPrice(id, price);
         } else {
            PriceCalcStorage.setItemUnitPrice(id, price);
         }
      } catch (Exception exception) {
         context.getSource().sendFailure(Component.literal(
               "Не удалось сохранить базовую цену: " + exception.getMessage()));
         return 0;
      }

      PriceImporter.reload();
      ServerPlayer player = context.getSource().getPlayer();
      if (player != null) {
         EconomyNetwork.pushSnapshot(player);
      }

      String display = "tag".equals(kind) ? "#" + id : id;
      context.getSource().sendSuccess(() -> Component.literal(
               "Базовая цена " + display + " = " + price).withStyle(ChatFormatting.GOLD), true);
      return 1;
   }
}
