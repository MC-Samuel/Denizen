package com.denizenscript.denizen.scripts.commands.player;

import com.denizenscript.denizen.objects.EntityTag;
import com.denizenscript.denizen.objects.MaterialTag;
import com.denizenscript.denizen.objects.PlayerTag;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.objects.ObjectTag;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.entity.EntityType;

import java.util.List;

public class StatisticCommand extends AbstractCommand {

    public StatisticCommand() {
        setName("statistic");
        setSyntax("statistic [<statistic>] [add/take/set] (<#>) (qualifier:<material>/<entity>)");
        setRequiredArguments(2, 4);
        isProcedural = false;
        addRemappedPrefixes("qualifier", "q");
        autoCompile();
    }

    // <--[command]
    // @Name Statistic
    // @Syntax statistic [<statistic>] [add/take/set] (<#>) (qualifier:<material>/<entity>)
    // @Required 2
    // @Maximum 4
    // @Short Changes the specified statistic value for a player.
    // @Group player
    //
    // @Description
    // Changes the specified statistic for the player.
    // For more info on statistics, see <@link url https://minecraft.wiki/w/Statistics>
    // For statistic names, see <@link url https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Statistic.html>
    //
    // You can add, take, or set a numeric value to the statistic for the linked player.
    // Works with offline players.
    //
    // Some statistics are unique per a material or entity - for those, use the "qualifier" argument.
    //
    // @Tags
    // <PlayerTag.statistic[<statistic>]>
    // <PlayerTag.statistic[<statistic>].qualifier[<material>/<entity>]>
    //
    // @Usage
    // Use to hide the evidence of all the animal breeding you've done.
    // - statistic animals_bred set 0
    //
    // @Usage
    // Use to pretend you just ran a 5k.
    // - statistic walk_one_cm add 500000
    //
    // @Usage
    // Use to make it look like that challenge course wasn't even hard for you at all.
    // - statistic deaths take 200
    //
    // -->

    public enum Action {ADD, TAKE, SET}

    @Override
    public void addCustomTabCompletions(TabCompletionsBuilder tab) {
        tab.add(Statistic.values());
    }

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("statistic") @ArgLinear Statistic statistic,
                                   @ArgName("action") @ArgLinear Action action,
                                   @ArgName("amount") @ArgLinear @ArgDefaultText("1") int amount,
                                   @ArgName("qualifier") @ArgPrefixed @ArgDefaultNull ObjectTag qualifier,
                                   @ArgName("players") @ArgPrefixed @ArgDefaultNull @ArgSubType(PlayerTag.class) List<PlayerTag> players) {
        Statistic.Type type = statistic.getType();
        if (type != Statistic.Type.UNTYPED) {
            if ((type == Statistic.Type.BLOCK || type == Statistic.Type.ITEM) && (qualifier == null || !qualifier.canBeType(MaterialTag.class))) {
                throw new InvalidArgumentsRuntimeException("Must specify a valid " + type.name() + " MATERIAL!");
            }
            else if (type == Statistic.Type.ENTITY && (qualifier == null || !qualifier.canBeType(EntityTag.class))) {
                throw new InvalidArgumentsRuntimeException("Must specify a valid ENTITY!");
            }
        }
        if (players == null) {
            if (!Utilities.entryHasPlayer(scriptEntry)) {
                throw new InvalidArgumentsRuntimeException("Must specify valid players!");
            }
            players = List.of(Utilities.getEntryPlayer(scriptEntry));
        }
        switch (type) {
            case BLOCK, ITEM -> {
                Material mat = qualifier.asType(MaterialTag.class, scriptEntry.getContext()).getMaterial();
                switch (action) {
                    case ADD -> {
                        for (PlayerTag player : players) {
                            player.incrementStatistic(statistic, mat, amount);
                        }
                    }
                    case TAKE -> {
                        for (PlayerTag player : players) {
                            player.decrementStatistic(statistic, mat, amount);
                        }
                    }
                    case SET -> {
                        for (PlayerTag player : players) {
                            player.setStatistic(statistic, mat, amount);
                        }
                    }
                }
            }
            case ENTITY -> {
                EntityType ent = qualifier.asType(EntityTag.class, scriptEntry.getContext()).getBukkitEntityType();
                switch (action) {
                    case ADD -> {
                        for (PlayerTag player : players) {
                            player.incrementStatistic(statistic, ent, amount);
                        }
                    }
                    case TAKE -> {
                        for (PlayerTag player : players) {
                            player.decrementStatistic(statistic, ent, amount);
                        }
                    }
                    case SET -> {
                        for (PlayerTag player : players) {
                            player.setStatistic(statistic, ent, amount);
                        }
                    }
                }
            }
            case UNTYPED -> {
                switch (action) {
                    case ADD -> {
                        for (PlayerTag player : players) {
                            player.incrementStatistic(statistic, amount);
                        }
                    }
                    case TAKE -> {
                        for (PlayerTag player : players) {
                            player.decrementStatistic(statistic, amount);
                        }
                    }
                    case SET -> {
                        for (PlayerTag player : players) {
                            player.setStatistic(statistic, amount);
                        }
                    }
                }
            }
        }
    }
}
