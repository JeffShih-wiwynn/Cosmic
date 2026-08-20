package client.command.commands.gm0;

import client.Character;
import client.Client;
import client.command.Command;

public class SpResetCommand extends Command {
    {
        setDescription("Refund all invested SP safely: !spreset.");
    }

    @Override
    public void execute(Client c, String[] params) {
        Character player = c.getPlayer();
        if (params.length != 0) {
            player.yellowMessage("Usage: !spreset");
            return;
        }

        int refunded = player.resetPlayerSkillPoints();
        player.saveCharToDB(true);
        player.yellowMessage("SP reset complete. Refunded " + refunded + " invested SP.");
    }
}
