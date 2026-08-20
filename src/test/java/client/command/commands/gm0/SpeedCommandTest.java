package client.command.commands.gm0;

import client.BuffStat;
import org.junit.jupiter.api.Test;
import server.StatEffect;
import tools.Pair;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpeedCommandTest {
    @Test
    void effectHasOnlySpeedFortyForOneHour() {
        StatEffect effect = SpeedCommand.createEffect();

        assertEquals(3_600_000, effect.getDuration());
        assertEquals(1, effect.getStatups().size());
        Pair<BuffStat, Integer> speed = effect.getStatups().get(0);
        assertEquals(BuffStat.SPEED, speed.getLeft());
        assertEquals(40, speed.getRight());
        assertEquals(9101001, effect.getSourceId());
        assertTrue(effect.isSkill());
    }

    @Test
    void effectDoesNotContainJump() {
        StatEffect effect = SpeedCommand.createEffect();

        assertFalse(effect.getStatups().stream().anyMatch(stat -> stat.getLeft() == BuffStat.JUMP));
    }

    @Test
    void commandUsageRequiresNoParameters() {
        assertEquals("Gain Speed +40 for 60 minutes.", new SpeedCommand().getDescription());
        assertTrue(SpeedCommand.acceptsParameters(new String[]{}));
        assertFalse(SpeedCommand.acceptsParameters(new String[]{"other"}));
        assertEquals("Usage: @speed", SpeedCommand.usage());
    }

    @Test
    void repeatedUseUsesTheSameSourceAndDurationForRefresh() {
        StatEffect first = SpeedCommand.createEffect();
        StatEffect second = SpeedCommand.createEffect();

        assertEquals(first.getSourceId(), second.getSourceId());
        assertEquals(first.getDuration(), second.getDuration());
        assertEquals(first.getStatups(), second.getStatups());
    }
}
