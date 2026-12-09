package io.github.alerithe.client.features.commands.impl;

import io.github.alerithe.client.features.commands.Command;
import io.github.alerithe.client.features.commands.ErrorMessages;
import io.github.alerithe.client.utilities.GameHelper;
import io.github.alerithe.mojang.CapeProvider;
import io.github.alerithe.mojang.MinecraftAPI;
import io.github.alerithe.mojang.Profile;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

public class CommandWhois extends Command {
    public CommandWhois() {
        super("whois", new String[]{"profile", "namehistory", "names", "nh"}, "<username>");
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 1) {
            GameHelper.printChatMessage(ErrorMessages.NOT_ENOUGH_ARGS);
            return;
        }

        CompletableFuture.supplyAsync(() -> {
            try {
                return MinecraftAPI.getProfile(args[0]);
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }).thenApply(profile -> {
            GameHelper.printChatMessage("\247eProfile Information:");
            GameHelper.printChatMessage("Username: \247e" + profile.name);
            GameHelper.printChatMessage("UUID: \247e" + profile.id);
            GameHelper.printChatMessage("Legacy: \247e" + profile.legacy);
            GameHelper.printChatMessage("Demo: \247e" + profile.demo);
            GameHelper.printChatMessage("Has OptiFine Cape? \247e" + profile.hasCape(CapeProvider.OPTIFINE));

            return profile;
        }).thenAcceptAsync(profile -> {
            GameHelper.printChatMessage("\247eName History:");
            try {
                Profile.NameEntry[] history = profile.getNameHistory();
                GameHelper.printChatMessage("\247e" + history.length + " name(s)");
                for (Profile.NameEntry entry : history) {
                    if (entry.changedToAt == 0) {
                        GameHelper.printChatMessage("\247e-\247r " + entry.name + " \247e(original)");
                    } else {
                        GameHelper.printChatMessage("\247e-\247r " + entry.name + " \247e(" + Instant.ofEpochMilli(entry.changedToAt) + ")");
                    }
                }
            } catch (IOException ioe) {
                throw new CompletionException(ioe);
            }
        });
    }
}
