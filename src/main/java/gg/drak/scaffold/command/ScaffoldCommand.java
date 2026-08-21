package gg.drak.scaffold.command;

import gg.drak.scaffold.Scaffold;
import gg.drak.scaffold.api.ScaffoldItem;
import gg.drak.scaffold.guide.GuideBookmark;
import host.plas.bou.commands.CommandBuilder;
import host.plas.bou.commands.CommandContext;
import host.plas.bou.commands.CommandResult;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * {@code /scaffold guide|give|reload}.
 */
public final class ScaffoldCommand {
    public ScaffoldCommand() {
        new CommandBuilder("scaffold", Scaffold.getInstance())
                .setDescription("Scaffold guide, give, and reload.")
                .setUsage("/scaffold [guide|give|reload]")
                .setBasePermission(CommandBuilder.NULL)
                .addAliases("sfw", "sfun")
                .setExecutionHandler(this::execute)
                .setTabCompleter(this::tab)
                .build();
    }

    private boolean execute(CommandContext ctx) {
        if (ctx.getArgCount() == 0) {
            return this.openGuide(ctx);
        }
            String sub = ctx.getArgString(0).toLowerCase(Locale.ROOT);
        return switch (sub) {
            case "guide" -> this.openGuide(ctx);
            case "reload" -> this.reload(ctx);
            case "give" -> this.give(ctx);
            default -> {
                ctx.sendMessage(Scaffold.getMessagesConfig().usage());
                yield CommandResult.FAILURE;
            }
        };
    }

    private boolean openGuide(CommandContext ctx) {
        if (!ctx.getCommandSender().hasPermission(Scaffold.getPermissionsConfig().guide())
                && !ctx.getCommandSender().hasPermission(Scaffold.getPermissionsConfig().command())) {
            ctx.sendMessage(Scaffold.getMessagesConfig().noPermission());
            return CommandResult.FAILURE;
        }
        Player player = ctx.getPlayerOrNull();
        if (player == null) {
            ctx.sendMessage(Scaffold.getMessagesConfig().playersOnly());
            return CommandResult.FAILURE;
        }
        GuideBookmark.open(player);
        return CommandResult.SUCCESS;
    }

    private boolean reload(CommandContext ctx) {
        if (!ctx.getCommandSender().hasPermission(Scaffold.getPermissionsConfig().reload())) {
            ctx.sendMessage(Scaffold.getMessagesConfig().noPermission());
            return CommandResult.FAILURE;
        }
        Scaffold.getMainConfig().reloadResource();
        Scaffold.getMessagesConfig().reloadResource();
        Scaffold.getPermissionsConfig().reloadResource();
        ctx.sendMessage(Scaffold.getMessagesConfig().reloaded());
        return CommandResult.SUCCESS;
    }

    private boolean give(CommandContext ctx) {
        if (!ctx.getCommandSender().hasPermission(Scaffold.getPermissionsConfig().give())) {
            ctx.sendMessage(Scaffold.getMessagesConfig().noPermission());
            return CommandResult.FAILURE;
        }
        if (ctx.getArgCount() < 2) {
            ctx.sendMessage(Scaffold.getMessagesConfig().usage());
            return CommandResult.FAILURE;
        }
        String id = ctx.getArgString(1);
        ScaffoldItem item = Scaffold.getApi().items().get(id).orElse(null);
        if (item == null) {
            ctx.sendMessage(Scaffold.getMessagesConfig().format(Scaffold.getMessagesConfig().unknownItem(), "id", id));
            return CommandResult.FAILURE;
        }
        Player target = ctx.getArgCount() >= 3
                ? Bukkit.getPlayerExact(ctx.getArgString(2))
                : ctx.getPlayerOrNull();
        if (target == null) {
            ctx.sendMessage(Scaffold.getMessagesConfig().playersOnly());
            return CommandResult.FAILURE;
        }
        int amount = 1;
        if (ctx.getArgCount() >= 4) {
            try {
                amount = Math.max(1, Integer.parseInt(ctx.getArgString(3)));
            } catch (NumberFormatException ignored) {
                amount = 1;
            }
        }
        ItemStack stack = item.createItem();
        stack.setAmount(Math.min(stack.getMaxStackSize(), amount));
        target.getInventory().addItem(stack);
        ctx.sendMessage(Scaffold.getMessagesConfig().format(
                Scaffold.getMessagesConfig().given(),
                "x", Integer.toString(stack.getAmount()),
                "id", id,
                "player", target.getName()
        ));
        return CommandResult.SUCCESS;
    }

    private ConcurrentSkipListSet<String> tab(CommandContext ctx) {
        ConcurrentSkipListSet<String> out = new ConcurrentSkipListSet<>();
        if (ctx.getArgCount() <= 1) {
            out.add("guide");
            out.add("give");
            out.add("reload");
            return out;
        }
        if ("give".equalsIgnoreCase(ctx.getArgString(0)) && ctx.getArgCount() == 2) {
            for (ScaffoldItem item : Scaffold.getApi().items().all()) {
                out.add(item.getKey().getKey());
            }
        }
        return out;
    }
}
