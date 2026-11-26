package com.denizenscript.denizen.scripts.commands.npc;

import com.denizenscript.denizen.nms.interfaces.FishingHelper;
import com.denizenscript.denizen.npc.traits.FishingTrait;
import com.denizenscript.denizen.objects.LocationTag;
import com.denizenscript.denizen.objects.NPCTag;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.objects.core.ElementTag;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import net.citizensnpcs.api.trait.trait.Equipment;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class FishCommand extends AbstractCommand {

    public FishCommand() {
        setName("fish");
        setSyntax("fish [<location>] (catch:{none}/default/junk/treasure/fish) (stop) (chance:<#>)");
        setRequiredArguments(1, 4);
        isProcedural = false;
        addRemappedPrefixes("chance", "catchpercent", "percent", "c");
        autoCompile();
    }

    // <--[command]
    // @Name Fish
    // @Syntax fish [<location>/stop] (catch:{none}/default/junk/treasure/fish) (chance:<#>)
    // @Required 1
    // @Maximum 4
    // @Plugin Citizens
    // @Short Causes an NPC to begin fishing around a specified location.
    // @Group npc
    //
    // @Description
    // Causes an NPC to begin fishing at the specified location.
    // Setting catch determines what items the NPC may fish up, and the chance is the odds of the NPC fishing up an item.
    //
    // @Tags
    // None
    //
    // @Usage
    // Makes the NPC throw their fishing line out to where the player is looking, with a 50% chance of catching fish.
    // - fish <player.cursor_on> catch:fish chance:50
    //
    // @Usage
    // Makes the NPC stop fishing.
    // - fish stop
    // -->

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("location") @ArgLinear @ArgDefaultNull LocationTag location,
                                   @ArgName("catch") @ArgPrefixed @ArgDefaultText("none") FishingHelper.CatchType catchType,
                                   @ArgName("stop") boolean stop,
                                   @ArgName("chance") @ArgPrefixed @ArgDefaultText("65") ElementTag chance) {
        if (location == null && !stop) {
            throw new InvalidArgumentsRuntimeException("Must specify a valid location!");
        }
        if (!Utilities.entryHasNPC(scriptEntry) || !Utilities.getEntryNPC(scriptEntry).isSpawned()) {
            throw new InvalidArgumentsRuntimeException("This command requires a linked and spawned NPC!");
        }
        NPCTag npc = Utilities.getEntryNPC(scriptEntry);
        FishingTrait trait = npc.getFishingTrait();
        if (stop) {
            trait.stopFishing();
            return;
        }
        npc.getEquipmentTrait().set(Equipment.EquipmentSlot.HAND, new ItemStack(Material.FISHING_ROD));
        trait.setCatchPercent(chance.asInt());
        trait.setCatchType(catchType);
        trait.startFishing(location);
    }
}
