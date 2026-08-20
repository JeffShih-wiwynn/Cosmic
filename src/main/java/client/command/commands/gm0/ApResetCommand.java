package client.command.commands.gm0;

import client.Client;
import client.Character;
import client.command.Command;
import client.processor.stat.AssignAPProcessor;
import config.YamlConfig;

public class ApResetCommand extends Command {
    {
        setDescription("Free AP reset: !apreset <str|dex|int|luk> <str|dex|int|luk>.");
    }

    @Override
    public void execute(Client c, String[] params) {
        Character player = c.getPlayer();
        if (params.length != 2) {
            player.yellowMessage("Usage: !apreset <str|dex|int|luk> <str|dex|int|luk>");
            return;
        }

        int from = statCode(params[0]);
        int to = statCode(params[1]);
        if (from == 0 || to == 0 || from == to) {
            player.yellowMessage("Choose two different stats: str, dex, int, luk.");
            return;
        }
        if (statValue(player, to) >= YamlConfig.config.server.MAX_AP) {
            player.yellowMessage("The destination stat is already at its server limit.");
            return;
        }
        if (AssignAPProcessor.APResetAction(c, from, to)) {
            player.saveCharToDB(true);
            player.yellowMessage("AP reset complete: " + params[0] + " -> " + params[1] + ".");
        }
    }

    private static int statCode(String stat) {
        return switch (stat.toLowerCase()) {
            case "str" -> 64;
            case "dex" -> 128;
            case "int" -> 256;
            case "luk" -> 512;
            default -> 0;
        };
    }

    private static int statValue(Character player, int stat) {
        return switch (stat) {
            case 64 -> player.getStr();
            case 128 -> player.getDex();
            case 256 -> player.getInt();
            case 512 -> player.getLuk();
            default -> Integer.MAX_VALUE;
        };
    }
}
