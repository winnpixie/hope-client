package io.github.alerithe.client.features.commands.impl;

import io.github.alerithe.client.features.commands.Command;
import io.github.alerithe.client.features.commands.ErrorMessages;
import io.github.alerithe.client.utilities.GameHelper;
import org.apache.http.client.methods.RequestBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.stream.Collectors;

public class CommandIP extends Command {
    public CommandIP() {
        super("ip", new String[0], "<resolve|query> <domain|ip>");
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 2) {
            GameHelper.printChatMessage(ErrorMessages.NOT_ENOUGH_ARGS);
            return;
        }

        String target = args[1];
        switch (args[0].toLowerCase()) {
            case "resolve":
                try {
                    InetAddress[] resolutions = InetAddress.getAllByName(target);

                    GameHelper.printChatMessage("\247e" + resolutions.length + " address(es) found:");
                    for (int i = 0; i < resolutions.length; i++) {
                        InetAddress address = resolutions[i];
                        GameHelper.printChatMessage("\247e[" + i + "]\247r " + address.getHostAddress());
                    }
                } catch (UnknownHostException uhe) {
                    GameHelper.printChatMessage("\247cNo addresses available");

                    uhe.printStackTrace();
                }
                break;
            case "query":
                CompletableFuture.supplyAsync(() -> {
                    try (CloseableHttpClient http = HttpClients.createDefault()) {
                        return http.execute(RequestBuilder.get()
                                        .setUri("https://ipinfo.io/" + target + "/json")
                                        .setHeader("User-Agent", "ip-query")
                                        .build(),
                                response -> {
                                    try (BufferedReader reader = new BufferedReader(
                                            new InputStreamReader(response.getEntity().getContent()))) {
                                        return reader.lines().collect(Collectors.joining());
                                    }
                                });
                    } catch (IOException ioe) {
                        throw new CompletionException(ioe);
                    }
                }).thenAccept(body -> {
                    GameHelper.printChatMessage("\247eQuery for\247r " + target);
                    GameHelper.printChatMessage(body);
                });
                break;
            default:
                GameHelper.printChatMessage(ErrorMessages.INVALID_ARG);
                break;
        }
    }
}
