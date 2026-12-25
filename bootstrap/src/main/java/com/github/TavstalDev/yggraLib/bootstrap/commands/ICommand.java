package com.github.TavstalDev.yggraLib.bootstrap.commands;

import com.velocitypowered.api.command.CommandSource;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

public interface ICommand {

    @NotNull String getCommand();

    @Nullable Set<String> getAliases();

    @Nullable String getPermission();

    @Nullable String getSyntax();

    @Nullable List<ICommand> getSubCommands();

    @Nullable ICommand getSubCommand(String name);

    boolean hasPermission(CommandSource sender);

    void sendHelp(CommandSource sender, int page);
}
