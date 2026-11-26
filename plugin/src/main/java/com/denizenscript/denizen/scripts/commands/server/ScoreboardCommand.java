package com.denizenscript.denizen.scripts.commands.server;

import com.denizenscript.denizen.objects.EntityTag;
import com.denizenscript.denizen.objects.PlayerTag;
import com.denizenscript.denizen.utilities.ScoreboardHelper;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizencore.objects.ObjectTag;
import com.denizenscript.denizencore.objects.core.ElementTag;
import com.denizenscript.denizencore.objects.core.ListTag;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import com.denizenscript.denizencore.utilities.CoreUtilities;
import com.denizenscript.denizencore.utilities.debugging.Debug;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.util.List;

public class ScoreboardCommand extends AbstractCommand {

    public ScoreboardCommand() {
        setName("scoreboard");
        setSyntax("scoreboard ({add}/remove) (viewers:<player>|...) (lines:<player>/<text>|...) (id:<value>/player/{main}) (objective:<value>) (criteria:<criteria>/{dummy}) (score:<#>) (displayslot:<value>/{sidebar}/none) (displayname:<name>) (rendertype:<type>)");
        setRequiredArguments(1, 10);
        isProcedural = false;
        autoCompile();
        addRemappedPrefixes("lines", "l");
        addRemappedPrefixes("objective", "obj", "o");
        addRemappedPrefixes("criteria", "c");
    }

    // <--[command]
    // @Name Scoreboard
    // @Syntax scoreboard ({add}/remove) (viewers:<player>|...) (lines:<player>/<text>|...) (id:<value>/player/{main}) (objective:<value>) (criteria:<criteria>/{dummy}) (score:<#>) (displayslot:<value>/{sidebar}/none) (displayname:<name>) (rendertype:<type>)
    // @Required 1
    // @Maximum 10
    // @Short Add or removes viewers, objectives and scores from scoreboards.
    // @Group server
    //
    // @Description
    // Lets you make players see a certain scoreboard and then a certain objective in that scoreboard.
    // Please note that a 'scoreboard' is NOT a 'sidebar' - if you want that thing where text is on the right side of the screen, use <@link command sidebar>.
    // 'Scoreboard' is the underlying internal system that powers sidebars, below_name plates, team prefixing, and a lot of other systems. Generally, you should avoid using this command directly.
    //
    // The ID can be 'main' for the global default scoreboard, 'player' for the attached player's current scoreboard, or any other value for a custom named scoreboard.
    //
    // There are currently three slots where objectives can be displayed:
    // in the sidebar on the right of the screen, below player names and in the player list that shows up when you press Tab.
    // The names of these slots can be found here: <@link url https://hub.spigotmc.org/javadocs/spigot/org/bukkit/scoreboard/DisplaySlot.html>
    //
    // Every objective has several lines of scores.
    // Technically, the lines track players, but fake player names can be used by Denizen to let you call the lines anything you want.
    //
    // When using the sidebar as the display slot, all the scores set for an objective will be displayed there,
    // but you will need to put actual player names in the lines to be able to use
    // the below_name display slot (which displays each player's score underneath his/her name) and
    // the player_list display slot (which displays each player's score to the right of his/her name in the player list).
    //
    // If you do not specify a display slot, the sidebar will be used. You can also use "none" as the
    // display slot if you want to add a hidden objective without automatically making it get displayed.
    // If the object already exists, and you don't specify the display slot, it will use the existing setting.
    //
    // When setting an objective, you can also optionally set the display name by using the "displayname:" argument.
    //
    // "Rendertype" can be "INTEGER" or "HEARTS". Defaults to integer.
    //
    // You can set scores manually, or you can use different Minecraft criteria that set and update the scores automatically.
    // A list of these criteria can be found here: <@link url https://minecraft.wiki/w/Scoreboard#Objectives>
    // If the object already exists, and you don't specify the criteria, it will use the existing setting.
    //
    // You can use the "remove" argument to remove different parts of scoreboards.
    // The more arguments you use with it, the more specific your removal will be.
    // For example, if you only use the "remove" argument and the "id" argument, you will completely remove all the objectives in a scoreboard,
    // but if you specify an objective as well, you will only delete that one objective from that scoreboard,
    // and if you also specify certain lines, you will only delete those specific lines from that objective.
    // Similarly, if you use the "remove" argument along with the "id" and "viewers" arguments, you will only remove those viewers from the scoreboard, not the entire scoreboard.
    //
    // @Tags
    // <server.scoreboard[(<board>)].exists>
    // <server.scoreboard[(<board>)].team[<team>].members>
    // <PlayerTag.scoreboard_id>
    //
    // @Usage
    // Add a score for the defined player to the default scoreboard under the objective "cookies" and let him see it
    // - scoreboard add obj:cookies lines:joe score:1000 viewers:<[aplayer]>
    //
    // @Usage
    // Add a new current objective called "food" to the "test" scoreboard with 3 lines that each have a score of 50:
    // - scoreboard add id:test obj:food lines:Cookies|Donuts|Cake score:50
    //
    // @Usage
    // Make a list of players see the scoreboard that has the id "test":
    // - scoreboard add viewers:<[player]>|<[aplayer]>|<[thatplayer]> id:test
    //
    // @Usage
    // Change the value of one of the scores in the "food" objective:
    // - scoreboard add id:test obj:food lines:Cake score:9000
    //
    // @Usage
    // Remove one of the lines from the "food" objective in the "test" scoreboard
    // - scoreboard remove obj:food lines:Donuts
    //
    // @Usage
    // Remove one of the viewers of the "test" scoreboard:
    // - scoreboard remove viewers:<[aplayer]>
    //
    // @Usage
    // Make the defined player see the health of other players below their names
    // - scoreboard add viewers:<[player]> id:test obj:anything criteria:health displayslot:below_name
    //
    // @Usage
    // Make all the players on the world "survival" see each other's number of entity kills in the player list when pressing Tab
    // - scoreboard add viewers:<world[survival].players> id:test obj:anything criteria:totalKillCount displayslot:player_list
    // -->

    public enum Action {ADD, REMOVE}

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("action") @ArgLinear @ArgDefaultText("add") Action action,
                                   @ArgName("viewers") @ArgPrefixed @ArgDefaultNull @ArgSubType(PlayerTag.class) List<PlayerTag> viewers,
                                   @ArgName("lines") @ArgPrefixed @ArgDefaultNull ListTag lines,
                                   @ArgName("id") @ArgPrefixed @ArgDefaultText("main") String id,
                                   @ArgName("objective") @ArgPrefixed @ArgDefaultNull String objective,
                                   @ArgName("criteria") @ArgPrefixed @ArgDefaultText("dummy") String criteria,
                                   @ArgName("score") @ArgPrefixed @ArgDefaultNull ElementTag score,
                                   @ArgName("displayslot") @ArgPrefixed @ArgDefaultText("sidebar") String displaySlot,
                                   @ArgName("displayname") @ArgPrefixed @ArgDefaultNull String displayName,
                                   @ArgName("rendertype") @ArgPrefixed @ArgDefaultNull String renderType) {
        if (lines == null) {
            lines = new ListTag();
        }
        Scoreboard board = null;
        // Get the main scoreboard by default
        if (id.equalsIgnoreCase("main")) {
            board = ScoreboardHelper.getMain();
        }
        else if (id.equalsIgnoreCase("player")) {
            board = Utilities.getEntryPlayer(scriptEntry).getPlayerEntity().getScoreboard();
        }
        else {
            // If this scoreboard already exists, get it
            if (ScoreboardHelper.hasScoreboard(id)) {
                board = ScoreboardHelper.getScoreboard(id);
            }
            // Else, create a new one if Action is ADD
            else if (action == Action.ADD) {
                board = ScoreboardHelper.createScoreboard(id);
            }
        }
        // Don't progress if we ended up with a null board
        if (board == null) {
            Debug.echoError(scriptEntry, "Scoreboard " + id + " does not exist!");
            return;
        }
        Objective obj;
        switch (action) {
            case ADD -> {
                if (objective != null) {
                    // Try getting the objective from the board
                    obj = board.getObjective(objective);
                    boolean existedAlready = obj != null;
                    // Create the objective if it does not already exist
                    if (obj == null) {
                        obj = board.registerNewObjective(objective, criteria, displayName != null ? displayName : objective);
                    }
                    // If a different criteria has been set for this objective,
                    // recreate the objective
                    else if (criteria != null && !obj.getCriteria().equals(criteria)) {
                        obj.unregister();
                        obj = board.registerNewObjective(objective, criteria, displayName != null ? displayName : objective);
                    }
                    // Change the objective's display slot
                    if ((!existedAlready || displaySlot != null) && !displaySlot.equalsIgnoreCase("none")) {
                        obj.setDisplaySlot(DisplaySlot.valueOf(displaySlot.toUpperCase()));
                    }
                    if (renderType != null) {
                        obj.setRenderType(RenderType.valueOf(renderType.toUpperCase()));
                    }
                    if (displayName != null) {
                        obj.setDisplayName(displayName);
                    }
                    else if (!existedAlready) {
                        obj.setDisplayName(objective);
                    }
                    if (!lines.isEmpty()) {
                        // If we've gotten this far, but the score is null,
                        // use a score of 0
                        if (score == null) {
                            score = new ElementTag(0);
                        }

                        for (ObjectTag line : lines.objectForms) {
                            ScoreboardHelper.addScore(obj, checkLine(line), score.asInt());
                        }
                    }
                }
                // If there is no objective and no viewers, but there are some lines,
                // the command cannot do anything at all, so print a message about that
                else if (viewers == null && !lines.isEmpty()) {
                    Debug.echoDebug(scriptEntry, "Cannot add lines without specifying an objective!");
                }
            }
            case REMOVE -> {
                if (objective != null) {
                    // Try getting the objective from the board
                    obj = board.getObjective(objective);
                    if (obj != null) {
                        // Remove the entire objective if no lines have been specified
                        if (lines.isEmpty()) {
                            Debug.echoDebug(scriptEntry, "Removing objective " + obj.getName() +
                                    " from scoreboard " + id);
                            obj.unregister();
                        }
                        else {
                            for (ObjectTag line : lines.objectForms) {
                                ScoreboardHelper.removeScore(obj, checkLine(line));
                            }
                        }
                    }
                    else {
                        Debug.echoError(scriptEntry, "Objective " + objective +
                                " does not exist in scoreboard " + id);
                    }
                }
                // If lines were specified, but an objective was not, remove the
                // lines from every objective
                else if (!lines.isEmpty()) {
                    Debug.echoDebug(scriptEntry, "Removing lines " + lines.identify() +
                            " from all objectives in scoreboard " + id);

                    for (ObjectTag line : lines.objectForms) {
                        ScoreboardHelper.removePlayer(id, checkLine(line));
                    }
                }
                // Only remove all objectives from scoreboard if viewers
                // argument was not specified (because if it was, a list
                // of viewers should be removed instead)
                else if (viewers == null) {
                    Debug.echoDebug(scriptEntry, "Removing scoreboard " + id);
                    ScoreboardHelper.deleteScoreboard(id);
                }
            }
        }
        if (viewers != null) {
            for (PlayerTag viewer : viewers) {
                // Add viewers for this scoreboard
                if (action == Action.ADD) {
                    // If this isn't the main scoreboard, add this viewer
                    // to the map of viewers saved by Denizen
                    if (!id.equalsIgnoreCase("main")) {
                        ScoreboardHelper.viewerMap.put(viewer.getUUID(), id);
                    }
                    // Make this player view the scoreboard if he/she
                    // is already online
                    if (viewer.isOnline()) {
                        viewer.getPlayerEntity().setScoreboard(board);
                    }
                }
                // Remove viewers for this scoreboard
                else if (action == Action.REMOVE) {
                    // Take this player out of the map of viewers
                    ScoreboardHelper.viewerMap.remove(viewer.getUUID());

                    // Make the player view a blank scoreboard if he/she
                    // is online (in lieu of a scoreboard-removing method
                    // provided by Bukkit)
                    if (viewer.isOnline()) {
                        viewer.getPlayerEntity().setScoreboard(ScoreboardHelper.createScoreboard());
                    }
                }
            }
        }
    }

    public static String checkLine(ObjectTag obj) {
        if (obj instanceof PlayerTag playerTag) {
            return playerTag.getName();
        }
        else if (obj instanceof EntityTag entityTag && entityTag.isSpawned()) {
            Entity ent = entityTag.getBukkitEntity();
            if (ent instanceof Player) {
                return ent.getName();
            }
            return ent.getUniqueId().toString();
        }
        String raw = obj.toString();
        if (raw.startsWith("p@")) {
            PlayerTag player = PlayerTag.valueOf(raw, CoreUtilities.noDebugContext);
            if (player != null) {
                return player.getName();
            }
        }
        return raw;
    }
}
