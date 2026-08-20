package client.command.commands.gm0;

import client.Character;
import client.Client;
import client.command.Command;
import constants.skills.SuperGM;
import server.StatEffect;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SpeedCommand extends Command {
    private static final String USAGE = "Usage: @speed";
    private static final int SPEED_BONUS = 40;
    private static final int DURATION_MS = 3_600_000;
    private static final long COOLDOWN_MS = 3_000;
    private static final Map<Integer, Long> NEXT_AVAILABLE = new ConcurrentHashMap<>();

    {
        setDescription("Gain Speed +40 for 60 minutes.");
    }

    @Override
    public void execute(Client client, String[] params) {
        Character player = client.getPlayer();
        if (!acceptsParameters(params)) {
            player.dropMessage(5, USAGE);
            return;
        }

        long now = System.currentTimeMillis();
        long nextAvailable = NEXT_AVAILABLE.getOrDefault(player.getId(), 0L);
        if (now < nextAvailable) {
            player.dropMessage(5, "Please wait before using @speed again.");
            return;
        }

        StatEffect effect = createEffect();
        player.cancelEffect(effect, false, -1);
        if (effect.applyTo(player)) {
            NEXT_AVAILABLE.put(player.getId(), now + COOLDOWN_MS);
            player.dropMessage("Speed +40 已啟用，持續 60 分鐘。");
        }
    }

    static StatEffect createEffect() {
        return StatEffect.createSpeedBuff(SuperGM.HASTE, SPEED_BONUS, DURATION_MS);
    }

    static boolean acceptsParameters(String[] params) {
        return params.length == 0;
    }

    static String usage() {
        return USAGE;
    }
}
