package com.alecksdeee;

import java.io.IOException;
import java.util.Arrays;

public class Main {
    public static Client get_latest_client() throws IOException {
        Client client_latest = new Client("");
        client_latest.major = 0;
        client_latest.build = 0;
        client_latest.revision = 0;
        client_latest.connect("game.brawlstarsgame.com");

        return client_latest;
    }

    public static void main(String[] args) throws IOException {
        Client client = get_latest_client();

        String version = String.join(".", client.content_version());
        String hash = client.content_hash();

        System.out.println("Latest verison: " + version);
        System.out.println("Latest hash: " + hash);


    }
}
