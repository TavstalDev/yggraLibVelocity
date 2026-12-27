package com.github.TavstalDev.yggraLib.bootstrap.commands;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

/**
 * Represents a command used by this library.
 * It provides basic command data and help handling.
 */
public interface ICommand extends SimpleCommand {

    /**
     * Returns the main command name.
     *
     * @return the command name
     */
    @NotNull String getCommand();

    /**
     * Returns command aliases.
     *
     * @return the aliases, or {@code null} if there are none
     */
    @Nullable Set<String> getAliases();

    /**
     * Returns the permission needed to use this command.
     *
     * @return the permission, or {@code null} if no permission is needed
     */
    @Nullable String getPermission();

    /**
     * Returns the command syntax.
     *
     * @return the syntax text, or {@code null} if not set
     */
    @Nullable String getSyntax();

    /**
     * Returns the subcommands of this command.
     *
     * @return the subcommands, or {@code null} if there are none
     */
    @Nullable List<ICommand> getSubCommands();

    /**
     * Finds a subcommand by name or alias.
     *
     * @param name the subcommand name to look for
     * @return the matching subcommand, or {@code null} if not found
     */
    @Nullable ICommand getSubCommand(String name);

    /**
     * Checks whether a sender can use this command.
     *
     * @param sender the command sender
     * @return {@code true} if the sender has permission, otherwise {@code false}
     */
    boolean hasPermission(CommandSource sender);

    /**
     * Sends help information for this command.
     *
     * @param sender the command sender
     * @param page the help page number
     */
    void sendHelp(CommandSource sender, int page);
}
