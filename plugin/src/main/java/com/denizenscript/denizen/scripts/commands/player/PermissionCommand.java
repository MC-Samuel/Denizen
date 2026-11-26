package com.denizenscript.denizen.scripts.commands.player;

import com.denizenscript.denizen.objects.WorldTag;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizen.utilities.depends.Depends;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import com.denizenscript.denizencore.utilities.debugging.Debug;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;

public class PermissionCommand extends AbstractCommand {

    public PermissionCommand() {
        setName("permission");
        setSyntax("permission [add/remove] [permission] (group:<name>) (<world>)");
        setRequiredArguments(2, 4);
        isProcedural = false;
        autoCompile();
    }

    // <--[command]
    // @Name Permission
    // @Syntax permission [add/remove] [permission] (group:<name>) (<world>)
    // @Required 2
    // @Maximum 4
    // @Short Gives or takes a permission node to/from the player or group.
    // @Group player
    // @Plugin Vault
    //
    // @Description
    // Adds or removes a permission node from a player or group.
    // Accepts a world for world-based permissions plugins.
    // By default changes the attached player's permissions.
    // Accepts the 'group:<name>' argument to change a group's permission nodes rather than a player's.
    // Note: This requires a permissions plugin and Vault.
    //
    // @Tags
    // <PlayerTag.has_permission[permission.node]>
    // <PlayerTag.has_permission[permission.node].global>
    // <PlayerTag.has_permission[permission.node].world[<world>]>
    // <server.has_permissions>
    //
    // @Usage
    // Use to give the player a permissions node.
    // - permission add bukkit.version
    //
    // @Usage
    // Use to remove a permissions node from a player.
    // - permission remove bukkit.version
    //
    // @Usage
    // Use to give the group 'Members' a permission node.
    // - permission add bukkit.version group:Members
    //
    // @Usage
    // Use to remove a permissions node from the group 'Members' in the Creative world.
    // - permission remove bukkit.version group:Members Creative
    // -->

    public enum Action {ADD, REMOVE}

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("action") @ArgLinear Action action,
                                   @ArgName("permission") @ArgLinear String permission,
                                   @ArgName("group") @ArgPrefixed @ArgDefaultNull String group,
                                   @ArgName("world") @ArgLinear @ArgDefaultNull WorldTag world) {
        if (Depends.permissions == null) {
            throw new InvalidArgumentsRuntimeException("Permissions not linked - is Vault improperly installed, or is there no permissions plugin?");
        }
        if (group != null && (!Utilities.entryHasPlayer(scriptEntry) || !Utilities.getEntryPlayer(scriptEntry).isValid())) {
            throw new InvalidArgumentsRuntimeException("Must have player context or a valid group!");
        }
        World bukkitWorld = world != null ? world.getWorld() : null;
        String worldName = bukkitWorld != null ? bukkitWorld.getName() : null;
        OfflinePlayer player = Utilities.entryHasPlayer(scriptEntry) ? Utilities.getEntryPlayer(scriptEntry).getOfflinePlayer() : null;
        switch (action) {
            case ADD -> {
                if (group != null) {
                    if (Depends.permissions.groupHas(bukkitWorld, group, permission)) {
                        Debug.echoDebug(scriptEntry, "Group " + group + " already has permission " + permission);
                    }
                    else {
                        Depends.permissions.groupAdd(bukkitWorld, group, permission);
                    }
                }
                else {
                    if (Depends.permissions.playerHas(worldName, player, permission)) {
                        Debug.echoDebug(scriptEntry, "Player " + player.getName() + " already has permission " + permission);
                    }
                    else {
                        Depends.permissions.playerAdd(worldName, player, permission);
                    }
                }
            }
            case REMOVE -> {
                if (group != null) {
                    if (!Depends.permissions.groupHas(bukkitWorld, group, permission)) {
                        Debug.echoDebug(scriptEntry, "Group " + group + " does not have access to permission " + permission);
                    }
                    else {
                        Depends.permissions.groupRemove(bukkitWorld, group, permission);
                    }
                }
                else {
                    if (!Depends.permissions.playerHas(worldName, player, permission)) {
                        Debug.echoDebug(scriptEntry, "Player " + player.getName() + " does not have access to permission " + permission);
                    }
                    else {
                        Depends.permissions.playerRemove(worldName, player, permission);
                    }
                }
            }
        }
    }
}
