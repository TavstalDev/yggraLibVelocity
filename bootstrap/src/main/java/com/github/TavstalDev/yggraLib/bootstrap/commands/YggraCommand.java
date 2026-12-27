package com.github.TavstalDev.yggraLib.bootstrap.commands;

import com.github.TavstalDev.yggraLib.api.IYggraPlugin;
import com.github.TavstalDev.yggraLib.api.localization.ITranslationService;
import com.github.TavstalDev.yggraLib.api.utils.MapUtil;
import com.github.TavstalDev.yggraLib.bootstrap.services.abstraction.IChatService;
import com.github.TavstalDev.yggraLib.bootstrap.utils.AdventureUtils;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Base command class for Velocity commands.
 * It stores common command data and handles help messages and subcommands.
 */
public abstract class YggraCommand implements ICommand {
    protected final @NotNull IYggraPlugin plugin;
    protected final @NotNull ProxyServer proxyServer;
    protected final @NotNull ITranslationService translationService;
    protected final @NotNull IChatService chatService;
    protected final @Nullable ICommand parent;
    protected final @NotNull String command;
    protected final @Nullable String[] aliases;
    protected final @Nullable String syntax;
    protected final @Nullable String description;
    protected final @Nullable String permission;
    protected final @Nullable List<ICommand> subCommands;
    
    public YggraCommand(@NotNull IYggraPlugin plugin, @NotNull String baseCommand, @Nullable String[] aliases,
                        @Nullable String syntax, @Nullable String description, @Nullable String permission,
                        @Nullable List<ICommand> subCommands, @Nullable ICommand parent) throws Exception {
        this.plugin = plugin;
        this.proxyServer = (ProxyServer)plugin.getProxyServer();
        this.translationService = plugin.getRequiredService(ITranslationService.class);
        this.chatService = plugin.getRequiredService(IChatService.class);
        this.command = baseCommand;
        this.aliases = aliases;
        this.syntax = syntax;
        this.description = description;
        this.permission = permission;
        this.subCommands = subCommands;
        this.parent = parent;

        if (parent != null)
            return;

        CommandManager commandManager = proxyServer.getCommandManager();
        var commandBuilder = commandManager.metaBuilder(baseCommand)
                .plugin(plugin);
        if (aliases != null)
            commandBuilder.aliases(aliases);
        commandManager.register(commandBuilder.build(), this);
    }

    public YggraCommand(@NotNull IYggraPlugin plugin, @NotNull String baseCommand, @Nullable String[] aliases,
                        @Nullable String syntax, @Nullable String description, @Nullable String permission,
                        @Nullable List<ICommand> subCommands) throws Exception {
        this(plugin, baseCommand, aliases, syntax, description, permission, subCommands, null);
    }

    public YggraCommand(@NotNull IYggraPlugin plugin, @NotNull String baseCommand, @Nullable String[] aliases,
                        @Nullable String syntax, @Nullable String description, @Nullable String permission) throws Exception {
        this(plugin, baseCommand, aliases, syntax, description, permission, null);
    }

    public YggraCommand(@NotNull IYggraPlugin plugin, @NotNull String baseCommand,  @Nullable String syntax,
                        @Nullable String permission) throws Exception {
        this(plugin, baseCommand, null, syntax, permission, null);
    }

    public YggraCommand(@NotNull IYggraPlugin plugin, @NotNull String baseCommand, @Nullable String[] aliases) throws Exception {
        this(plugin, baseCommand, aliases, null, null, null);
    }

    public YggraCommand(@NotNull IYggraPlugin plugin, @NotNull String baseCommand, @Nullable String permission) throws Exception {
        this(plugin, baseCommand, null, null,  permission, null);
    }

    public YggraCommand(@NotNull IYggraPlugin plugin, @NotNull String baseCommand) throws Exception {
        this(plugin, baseCommand, null, null, null, null);
    }

    // SimpleCommand Implementation
    /** {@inheritDoc} */
    @Override
    public boolean hasPermission(Invocation invocation) {
        if (permission == null || permission.isEmpty())
            return true;
        return invocation.source().hasPermission(permission);
    }

    // ICommand Implementation
    /** {@inheritDoc} */
    @Override
    public @NotNull String getCommand() {
        return command;
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable String getSyntax() { return syntax; }

    /** {@inheritDoc} */
    @Override
    public @Nullable Set<String> getAliases() {
        if (aliases == null)
            return null;
        return Set.of(aliases);
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable String getPermission() {
        return permission;
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable List<ICommand> getSubCommands() {
        return subCommands;
    }

    /** {@inheritDoc} */
    @Override
    public @Nullable ICommand getSubCommand(String name) {
        if (subCommands == null || subCommands.isEmpty())
            return null;
        var subCommand = subCommands.stream()
                .filter(x -> Objects.equals(x.getCommand(), name) || (x.getAliases() != null && x.getAliases().contains(name)))
                .findFirst();
        return subCommand.orElse(null);
    }

    /** {@inheritDoc} */
    @Override
    public boolean hasPermission(CommandSource sender) {
        if (permission == null || permission.isEmpty())
            return true;
        return sender.hasPermission(permission);
    }
    
    /** {@inheritDoc} */
    @Override
    public void sendHelp(CommandSource sender, int page) {
        if (subCommands == null || subCommands.isEmpty()) {
            String helpTxt = page == -1 ? "commands.common.usage" : "commands.help.line";
            String syntaxTxt;
            String descriptionTxt;
            if (sender instanceof Player player) {
                UUID playerId = player.getUniqueId();
                syntaxTxt = syntax == null ? "" : translationService.localize(playerId, syntax);
                descriptionTxt = description == null ? "": translationService.localize(playerId, description);
            }
            else {
                syntaxTxt = syntax == null ? "" : translationService.localize(syntax);
                descriptionTxt = description == null ? "": translationService.localize(description);
            }

            if (parent != null) {
                chatService.sendCommandReply(sender, helpTxt, MapUtil.of(
                        "command", parent.getCommand(),
                        "subcommand", getCommand(),
                        "permission", permission == null ? "" : permission,
                        "syntax", syntaxTxt,
                        "description", descriptionTxt
                        )
                );
            }
            else {
                chatService.sendCommandReply(sender, helpTxt, MapUtil.of(
                        "command", command,
                        "subcommand", "",
                        "permission", permission == null ? "" : permission,
                        "syntax", syntaxTxt,
                        "description", descriptionTxt
                        )
                );
            }
            return;
        }
        
        int maxPage = 1 + (subCommands.size() / 15);
        if (page > maxPage)
            page = maxPage;
        if (page < 1)
            page = 1;
        int finalPage = page;

        chatService.sendCommandReply(sender, "commands.help.title", MapUtil.of(
                        "current_page", finalPage,
                        "max_page", maxPage
                )
        );
        chatService.sendCommandReply(sender, "commands.help.info");

        boolean reachedEnd = false;
        int itemIndex = 0;
        // Display up to 15 subcommands per page
        for (int i = 0; i < 15; i++) {
            int index = itemIndex + (page - 1) * 15;
            if (index >= subCommands.size()) {
                reachedEnd = true;
                break;
            }
            itemIndex++;

            ICommand subCommand = subCommands.get(index);
            if (!subCommand.hasPermission(sender)) {
                i--;
                continue;
            }

            subCommand.sendHelp(sender, 1);
        }

        // Display navigation buttons for the help menu
        String previousBtn, nextBtn, bottomMsg;
        if (sender instanceof Player player)
        {
            previousBtn = translationService.localize(player.getUniqueId(), "commands.help.previous-button");
            nextBtn = translationService.localize(player.getUniqueId(), "commands.help.next-button");
            bottomMsg = translationService.localize(player.getUniqueId(), "commands.help.bottom", MapUtil.of(
                    "current_page", page,
                    "max_page", maxPage
            ));
        }
        else {
            previousBtn = translationService.localize("commands.help.previous-button");
            nextBtn = translationService.localize("commands.help.next-button");
            bottomMsg = translationService.localize("commands.help.bottom", MapUtil.of(
                    "current_page", page,
                    "max_page", maxPage
            ));
        }

        Map<String, Component> bottomParams = new LinkedHashMap<>();
        if (page > 1)
            bottomParams.put("previous_btn", AdventureUtils.parse(previousBtn, true)
                    .clickEvent(ClickEvent.runCommand(String.format("/%s help %s", command, page - 1))));
        else
            bottomParams.put("previous_btn", AdventureUtils.parse(previousBtn, true));

        if (!reachedEnd && maxPage >= page + 1)
            bottomParams.put("next_btn", AdventureUtils.parse(nextBtn, true)
                    .clickEvent(ClickEvent.runCommand(String.format("/%s help %s", command, page + 1))));
        else
            bottomParams.put("next_btn", AdventureUtils.parse(nextBtn, true));

        Component bottomComp = chatService.buildWithButtons(bottomMsg, bottomParams);
        chatService.sendCommandReply(sender, bottomComp);
    }
}
