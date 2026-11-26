package com.denizenscript.denizen.scripts.commands.player;

import com.denizenscript.denizen.objects.MaterialTag;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.objects.core.DurationTag;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.List;

public class ItemCooldownCommand extends AbstractCommand {

    public ItemCooldownCommand() {
        setName("itemcooldown");
        setSyntax("itemcooldown [<material>|...] (duration:<duration>)");
        setRequiredArguments(1, 2);
        isProcedural = false;
        addRemappedPrefixes("duration", "d");
        autoCompile();
    }

    // <--[command]
    // @Name ItemCooldown
    // @Syntax itemcooldown [<material>|...] (duration:<duration>)
    // @Required 1
    // @Maximum 2
    // @Short Places a cooldown on a material in a player's inventory.
    // @Group player
    //
    // @Description
    // Places a cooldown on a material in a player's inventory.
    //
    // @Tags
    // <PlayerTag.item_cooldown[<material>]>
    //
    // @Usage
    // Places a 1 second cooldown on using an ender pearl.
    // - itemcooldown ender_pearl
    //
    // @Usage
    // Places a 10 minute cooldown on using golden apples.
    // - itemcooldown golden_apple d:10m
    //
    // -->

    @Override
    public void addCustomTabCompletions(TabCompletionsBuilder tab) {
        for (Material material : Material.values()) {
            if (material.isItem()) {
                tab.add(material.name());
            }
        }
    }

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("material") @ArgLinear @ArgSubType(MaterialTag.class) List<MaterialTag> materials,
                                   @ArgName("duration") @ArgPrefixed @ArgDefaultText("1s") DurationTag duration) {
        if (!Utilities.entryHasPlayer(scriptEntry)) {
            throw new InvalidArgumentsRuntimeException("Invalid linked player.");
        }
        Player player = Utilities.getEntryPlayer(scriptEntry).getPlayerEntity();
        int durationInt = duration.getTicksAsInt();
        for (MaterialTag mat : materials) {
            player.setCooldown(mat.getMaterial(), durationInt);
        }
    }
}
