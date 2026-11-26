package com.denizenscript.denizen.scripts.commands.npc;

import com.denizenscript.denizen.objects.LocationTag;
import com.denizenscript.denizen.objects.NPCTag;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import com.denizenscript.denizencore.utilities.debugging.Debug;
import net.citizensnpcs.trait.Anchors;
import net.citizensnpcs.util.Anchor;

public class AnchorCommand extends AbstractCommand {

    public AnchorCommand() {
        setName("anchor");
        setSyntax("anchor [id:<name>] [remove/add <location>]");
        setRequiredArguments(2, 3);
        isProcedural = false;
        addRemappedPrefixes("id", "i");
        autoCompile();
    }

    // <--[command]
    // @Name Anchor
    // @Syntax anchor [id:<name>] [remove/add <location>]
    // @Required 2
    // @Maximum 3
    // @Plugin Citizens
    // @Short Controls an NPC's Anchor Trait.
    // @Group npc
    //
    // @Description
    // The anchor system inside Citizens allows locations to be 'bound' to an NPC, saved by an 'id'.
    // The anchor command can add and remove new anchors.
    // The Anchors Trait can also be used as a sort of 'waypoints' system.
    // As the Anchor command is an NPC specific command, a valid npc object must be referenced in the script entry.
    // If none is provided by default, use the 'npc:<npc>' argument.
    //
    // @Tags
    // <NPCTag.anchor[anchor_name]>
    // <NPCTag.list_anchors>
    // <NPCTag.has_anchors>
    //
    // @Usage
    // Use to add and remove anchors to an NPC.
    // - define location_name <context.message>
    // - chat "I have saved this location as <[location_name]>."
    // - anchor add <npc.location> id:<[location_name]>
    // -->

    public enum Action { ADD, REMOVE }

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("id") @ArgPrefixed String id,
                                   @ArgName("action") @ArgLinear Action action,
                                   @ArgName("location") @ArgLinear @ArgDefaultNull LocationTag location) {
        if (Utilities.entryHasNPC(scriptEntry)) {
            throw new InvalidArgumentsRuntimeException("NPC linked was missing or invalid.");
        }
        NPCTag npc = Utilities.getEntryNPC(scriptEntry);
        Anchors anchors = npc.getCitizen().getOrAddTrait(Anchors.class);
        switch (action) {
            case ADD -> {
                if (location == null) {
                    Debug.echoError("Must specify a location!");
                    return;
                }
                Anchor existing = anchors.getAnchor(id);
                if (existing != null) {
                    anchors.removeAnchor(existing);
                }
                anchors.addAnchor(id, location);
            }
            case REMOVE -> {
                Anchor n = anchors.getAnchor(id);
                if (n == null) {
                    Debug.echoError(scriptEntry, "Invalid anchor name '" + id + "'");
                }
                else {
                    anchors.removeAnchor(n);
                }
            }
        }
    }
}
