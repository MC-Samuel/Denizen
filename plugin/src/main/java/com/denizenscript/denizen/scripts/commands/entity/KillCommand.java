package com.denizenscript.denizen.scripts.commands.entity;

import com.denizenscript.denizen.objects.EntityTag;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import com.denizenscript.denizencore.utilities.debugging.Debug;
import org.bukkit.entity.LivingEntity;

import java.util.List;

public class KillCommand extends AbstractCommand {

    public KillCommand() {
        setName("kill");
        setSyntax("kill ({player}/<entity>|...)");
        setRequiredArguments(0, 1);
        isProcedural = false;
        autoCompile();
    }

    // <--[command]
    // @Name Kill
    // @Syntax kill ({player}/<entity>|...)
    // @Required 0
    // @Maximum 1
    // @Short Kills the player or a list of entities.
    // @Group entity
    //
    // @Description
    // Kills a list of entities, or a single entity.
    //
    // If no entities are specified, the command targets the linked player.
    // If there is no linked player, the command targets the linked NPC.
    // If neither is available, the command errors.
    //
    // @Tags
    // <EntityTag.is_spawned>
    //
    // @Usage
    // Use to kill the linked player.
    // - kill
    //
    // @Usage
    // Use to kill the linked NPC.
    // - kill <npc>
    //
    // @Usage
    // Use to kill all monsters within 10 blocks of the linked player.
    // - kill <player.location.find_entities[monster].within[10]>
    // -->

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("entities") @ArgLinear @ArgDefaultNull @ArgSubType(EntityTag.class) List<EntityTag> entities) {
        if (entities == null) {
            if (Utilities.entryHasPlayer(scriptEntry)) {
                entities = List.of(Utilities.getEntryPlayer(scriptEntry).getDenizenEntity());
            }
            else {
                throw new InvalidArgumentsRuntimeException("Missing entity target input!");
            }
        }
        for (EntityTag entity : entities) {
            if (!entity.isLivingEntity()) {
                Debug.echoError(scriptEntry, entity + " is not a living entity!");
                continue;
            }
            LivingEntity livingEntity = entity.getLivingEntity();
            if (!livingEntity.isInvulnerable()) {
                livingEntity.damage(Math.max(livingEntity.getHealth(), 9999));
            }
            if (livingEntity.getHealth() > 0) {
                livingEntity.setHealth(0);
            }
        }
    }
}
