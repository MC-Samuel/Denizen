package com.denizenscript.denizen.scripts.commands.entity;

import com.denizenscript.denizen.objects.EntityTag;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.objects.core.ElementTag;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import org.bukkit.attribute.Attribute;

import java.util.List;

public class HealCommand extends AbstractCommand {

    public HealCommand() {
        setName("heal");
        setSyntax("heal (<#.#>) ({player}/<entity>|...)");
        setRequiredArguments(0, 2);
        isProcedural = false;
        autoCompile();
    }

    // <--[command]
    // @Name Heal
    // @Syntax heal (<#.#>) ({player}/<entity>|...)
    // @Required 0
    // @Maximum 2
    // @Short Heals the player or list of entities.
    // @Group entity
    //
    // @Description
    // This command heals a player, list of players, entity or list of entities.
    //
    // If no amount is specified it will heal the specified player(s)/entity(s) fully.
    //
    // @Tags
    // <EntityTag.health>
    // <EntityTag.health_max>
    //
    // @Usage
    // Use to fully heal a player.
    // - heal
    //
    // @Usage
    // Use to heal a player 5 hearts.
    // - heal 10
    //
    // @Usage
    // Use to heal a defined player fully.
    // - heal <[someplayer]>
    // -->

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("amount") @ArgLinear @ArgDefaultText("-1") ElementTag amount,
                                   @ArgName("entities") @ArgLinear @ArgDefaultNull @ArgSubType(EntityTag.class) List<EntityTag> entities) {
        if (entities == null) {
            if (Utilities.entryHasPlayer(scriptEntry)) {
                entities = List.of(Utilities.getEntryPlayer(scriptEntry).getDenizenEntity());
            }
            else if (Utilities.entryHasNPC(scriptEntry)) {
                entities = List.of(Utilities.getEntryNPC(scriptEntry).getDenizenEntity());
            }
            else {
                throw new InvalidArgumentsRuntimeException("No valid target entities found.");
            }
        }
        if (amount.asDouble() == -1) {
            for (EntityTag entity : entities) {
                if (entity.isLivingEntity()) {
                    entity.getLivingEntity().setHealth(entity.getLivingEntity().getAttribute(Attribute.MAX_HEALTH).getValue());
                }
            }
        }
        else {
            double doubleAmount = amount.asDouble();
            for (EntityTag entity : entities) {
                entity.getLivingEntity().setHealth(Math.min(entity.getLivingEntity().getHealth() + doubleAmount, entity.getLivingEntity().getAttribute(Attribute.MAX_HEALTH).getValue()));
            }
        }
    }
}
