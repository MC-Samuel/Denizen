package com.denizenscript.denizen.scripts.commands.player;

import com.denizenscript.denizen.objects.PlayerTag;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;

public class OxygenCommand extends AbstractCommand {

    public OxygenCommand() {
        setName("oxygen");
        setSyntax("oxygen [<#>] (type:{remaining}/maximum) (mode:{set}/add/remove)");
        setRequiredArguments(1, 3);
        isProcedural = false;
        addRemappedPrefixes("type", "t");
        addRemappedPrefixes("mode", "m");
        autoCompile();
    }

    // <--[command]
    // @Name Oxygen
    // @Syntax oxygen [<#>] (type:{remaining}/maximum) (mode:{set}/add/remove)
    // @Required 1
    // @Maximum 3
    // @Short Gives or takes breath from the player.
    // @Group player
    //
    // @Description
    // Used to add to, remove from or set the amount of current oxygen of a player.
    // Also allows for the changing of the player's maximum oxygen level.
    // Value is in ticks, so 30 equals 1 bubble.
    //
    // @Tags
    // <PlayerTag.oxygen>
    // <PlayerTag.max_oxygen>
    //
    // @Usage
    // Use to set the player's current oxygen level to 5 bubbles.
    // - oxygen 150
    //
    // @Usage
    // Use to add 1 bubble to the player's current oxygen level.
    // - oxygen 30 mode:add
    //
    // @Usage
    // Use to set the player's maximum oxygen level to 20 bubbles.
    // - oxygen 600 type:maximum
    // -->

    public enum Type {MAXIMUM, REMAINING}

    public enum Mode {SET, ADD, REMOVE}

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("amount") @ArgLinear int amount,
                                   @ArgName("type") @ArgPrefixed @ArgDefaultText("remaining") Type type,
                                   @ArgName("mode") @ArgPrefixed @ArgDefaultText("set") Mode mode) {
        if (!Utilities.entryHasPlayer(scriptEntry) || !Utilities.getEntryPlayer(scriptEntry).isValid()) {
            throw new InvalidArgumentsRuntimeException("Must have player context!");
        }
        PlayerTag player = Utilities.getEntryPlayer(scriptEntry);
        switch (type) {
            case MAXIMUM -> {
                switch (mode) {
                    case SET -> player.setMaximumAir(amount);
                    case ADD -> player.setMaximumAir(player.getMaximumAir() + amount);
                    case REMOVE -> player.setMaximumAir(player.getMaximumAir() - amount);
                }
            }
            case REMAINING -> {
                switch (mode) {
                    case SET -> player.setRemainingAir(amount);
                    case ADD -> player.setRemainingAir(player.getRemainingAir() + amount);
                    case REMOVE -> player.setRemainingAir(player.getRemainingAir() - amount);
                }
            }
        }
    }
}
