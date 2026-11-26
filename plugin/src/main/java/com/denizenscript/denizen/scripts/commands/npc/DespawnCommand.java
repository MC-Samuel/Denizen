package com.denizenscript.denizen.scripts.commands.npc;

import com.denizenscript.denizen.objects.NPCTag;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import net.citizensnpcs.api.event.DespawnReason;
import net.citizensnpcs.api.trait.trait.Spawned;

import java.util.List;

public class DespawnCommand extends AbstractCommand {

    public DespawnCommand() {
        setName("despawn");
        setSyntax("despawn (<npc>|...)");
        setRequiredArguments(0, 1);
        isProcedural = false;
        autoCompile();
    }

    // <--[command]
    // @Name Despawn
    // @Syntax despawn (<npc>|...)
    // @Plugin Citizens
    // @Required 0
    // @Maximum 1
    // @Plugin Citizens
    // @Short Temporarily despawns the linked NPC or a list of NPCs.
    // @Group npc
    //
    // @Description
    // This command will temporarily despawn either the linked NPC or a list of other NPCs.
    // Despawning means they are no longer visible or interactable, but they still exist and can be respawned.
    //
    // @Tags
    // <NPCTag.is_spawned>
    //
    // @Usage
    // Use to despawn the linked NPC.
    // - despawn
    //
    // @Usage
    // Use to despawn several NPCs.
    // - despawn <npc>|<player.selected_npc>|<[some_npc]>
    // -->

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("npcs") @ArgLinear @ArgDefaultNull @ArgSubType(NPCTag.class) List<NPCTag> npcs) {
        if (npcs == null) {
            if (Utilities.entryHasNPC(scriptEntry)) {
                npcs = List.of(Utilities.getEntryNPC(scriptEntry));
            }
            else {
                throw new InvalidArgumentsRuntimeException("Must specify a valid list of NPCs!");
            }
        }
        for (NPCTag npc : npcs) {
            if (npc.getCitizen().hasTrait(Spawned.class)) {
                npc.getCitizen().getOrAddTrait(Spawned.class).setSpawned(false);
            }
            if (npc.isSpawned()) {
                npc.getCitizen().despawn(DespawnReason.PLUGIN);
            }
        }
    }
}
