package io.github.alerithe.client.features.commands;

import io.github.alerithe.client.Client;
import io.github.alerithe.client.events.game.EventChat;
import io.github.alerithe.client.features.FeatureManager;
import io.github.alerithe.client.features.commands.impl.*;
import io.github.alerithe.client.utilities.GameHelper;

import java.util.Locale;

public class CommandManager extends FeatureManager<Command> {
    @Override
    public void load() {
        add(new CommandBadItem());
        add(new CommandBind());
        add(new CommandClient());
        add(new CommandEditSign());
        add(new CommandEntityInfo());
        add(new CommandForward());
        add(new CommandFriend());
        add(new CommandHClip());
        add(new CommandHelp());
        add(new CommandIP());
        add(new CommandModule());
        add(new CommandPlugins());
        add(new CommandRejoin());
        add(new CommandSay());
        add(new CommandServerInfo());
        add(new CommandSetName());
        add(new CommandSkull());
        add(new CommandSpeak());
        add(new CommandToggle());
        add(new CommandVClip());
        add(new CommandWhois());

        Client.LOGGER.info("Registered {} command(s)", getElements().size());

        Client.EVENT_BUS.subscribe(EventChat.class, event -> {
            String message = event.getMessage();
            if (message.length() < 2
                    || message.indexOf('.') != 0) {
                return;
            }

            event.cancel();
            String[] tokens = message.substring(1).split(" ");
            Command command = find(tokens[0]);
            if (command == null) {
                GameHelper.printChatMessage(ErrorMessages.INVALID_COMMAND);

                String normalizedName = tokens[0].toLowerCase(Locale.ROOT);
                String similar = null;
                int closest = Integer.MAX_VALUE;
                for (Command cmd : getElements()) {
                    String cmdName = cmd.getName().toLowerCase(Locale.ROOT);
                    int distance = levenshtein(normalizedName, cmdName);
                    if (distance < closest) {
                        similar = cmd.getName();
                        closest = distance;
                    }
                }

                GameHelper.printChatMessage("Did you mean: ." + similar);
                return;
            }

            String[] arguments = new String[tokens.length - 1];
            if (tokens.length > 1) {
                System.arraycopy(tokens, 1, arguments, 0, arguments.length);
            }

            command.execute(arguments);
        });
    }

    // https://en.wikipedia.org/wiki/Levenshtein_distance#Computation
    private int levenshtein(String s, String t) {
        int m = s.length();
        int n = t.length();
        int[][] d = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) {
            d[i][0] = i;
        }

        for (int j = 0; j <= n; j++) {
            d[0][j] = j;
        }

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                int substitutionCost = s.charAt(i - 1) == t.charAt(j - 1) ? 0 : 1;
                d[i][j] = Math.min(Math.min(
                                d[i - 1][j] + 1,             // deletion of s[i]
                                d[i][j - 1] + 1),            // insertion of t[j]
                        d[i - 1][j - 1] + substitutionCost); // match or substitution
            }
        }

        return d[m][n];
    }
}
