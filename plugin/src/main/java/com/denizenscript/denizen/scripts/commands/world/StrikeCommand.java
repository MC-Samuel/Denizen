package com.denizenscript.denizen.scripts.commands.world;

import com.denizenscript.denizen.nms.NMSHandler;
import com.denizenscript.denizen.nms.NMSVersion;
import com.denizenscript.denizen.objects.LocationTag;
import com.denizenscript.denizen.utilities.BukkitImplDeprecations;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.ArgLinear;
import com.denizenscript.denizencore.scripts.commands.generator.ArgName;

public class StrikeCommand extends AbstractCommand {

    public StrikeCommand() {
        setName("strike");
        setSyntax("strike [<location>] (no_damage)");
        setRequiredArguments(1, 3);
        isProcedural = false;
        autoCompile();
    }

    // <--[command]
    // @Name Strike
    // @Syntax strike [<location>] (no_damage)
    // @Required 1
    // @Maximum 2
    // @Short Strikes lightning down upon the location.
    // @Synonyms Lightning, Electrocute
    // @Group world
    //
    // @Description
    // Causes lightning to strike at the specified location, which can optionally have damage disabled.
    //
    // The lightning will still cause fires to start, even without the 'no_damage' argument.
    //
    // Lightning caused by this command will cause creepers to activate. Using the no_damage argument makes the
    // lightning do no damage to the player or any other entities, and means creepers struck will not activate.
    //
    // @Tags
    // None
    //
    // @Usage
    // Use to cause lightning to strike the player.
    // - strike <player.location>
    //
    // @Usage
    // Use to strike the player with lightning causing no damage.
    // - strike <player.location> no_damage
    // -->

    @Override
    public void addCustomTabCompletions(TabCompletionsBuilder tab) {
        tab.addNotesOfType(LocationTag.class);
    }

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("location") @ArgLinear LocationTag location,
                                   @ArgName("no_damage") boolean noDamage,
                                   @ArgName("silent") boolean silent) {
        if (NMSHandler.getVersion().isAtLeast(NMSVersion.v1_20)) {
            if (silent) {
                BukkitImplDeprecations.silentLightning.warn(scriptEntry);
            }
            if (noDamage) {
                location.getWorld().strikeLightningEffect(location);
            }
            else {
                location.getWorld().strikeLightning(location);
            }
        }
        else {
            if (noDamage) {
                location.getWorld().spigot().strikeLightningEffect(location, silent);
            }
            else {
                location.getWorld().spigot().strikeLightning(location, silent);
            }
        }
    }
}
