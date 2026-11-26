package com.denizenscript.denizen.scripts.commands.entity;

import com.denizenscript.denizen.npc.traits.HealthTrait;
import com.denizenscript.denizen.objects.EntityTag;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.objects.core.ElementTag;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import com.denizenscript.denizencore.utilities.debugging.Debug;
import org.bukkit.attribute.Attribute;

import java.util.List;

public class HealthCommand extends AbstractCommand {

    public HealthCommand() {
        setName("health");
        setSyntax("health ({npc}/<entity>|...) [<#>] (state:{true}/false/toggle) (heal)");
        setRequiredArguments(1, 4);
        isProcedural = false;
        autoCompile();
    }

    // <--[command]
    // @Name Health
    // @Syntax health ({npc}/<entity>|...) [<#>] (state:{true}/false/toggle) (heal)
    // @Required 1
    // @Maximum 4
    // @Short Changes the target's maximum health.
    // @Group entity
    //
    // @Description
    // Use this command to modify an entity's maximum health.
    //
    // If the target is an NPC, you can use the 'state' argument to enable, disable, or toggle the Health trait
    // (which is used to track the NPC's health, and handle actions such as 'on death').
    // The Health trait will be enabled by default.
    //
    // By default, this command will target the linked NPC but can be set to target any other living entity, such as a player or mob.
    //
    // Optionally specify the 'heal' argument to automatically heal the entity to the new health value.
    // If not specified, the entity's health will remain wherever it was
    // (so for example a change from 20 max to 50 max will leave an entity with 20 health out of 50 max).
    //
    // Additionally, you may input a list of entities, each one will calculate the effects explained above.
    //
    // @Tags
    // <EntityTag.health>
    // <EntityTag.health_max>
    // <NPCTag.has_trait[health]>
    //
    // @Usage
    // Use to set the NPC's maximum health to 50.
    // - health 50
    //
    // @Usage
    // Use to disable tracking of health value on the NPC.
    // - health state:false
    //
    // @Usage
    // Use to change a player's health limit and current health both to 50.
    // - health <player> 50 heal
    //
    // @Usage
    // Use to change a list of entities' health limits all to 50.
    // - health <player.location.find.living_entities.within[10]> 50
    // -->

    public enum State {TRUE, FALSE, TOGGLE}

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("entities") @ArgLinear @ArgDefaultNull @ArgSubType(EntityTag.class) List<EntityTag> entities,
                                   @ArgName("amount") @ArgLinear @ArgDefaultNull ElementTag amount,
                                   @ArgName("state") @ArgPrefixed @ArgDefaultText("true") State state,
                                   @ArgName("heal") boolean heal) {
        if (entities == null) {
            if (Utilities.entryHasNPC(scriptEntry)) {
                entities = List.of(Utilities.getEntryNPC(scriptEntry).getDenizenEntity());
            }
            else {
                throw new InvalidArgumentsRuntimeException("Missing NPC!");
            }
        }
        for (EntityTag target : entities) {
            if (target.isCitizensNPC()) {
                switch (state) {
                    case TRUE -> target.getDenizenNPC().getCitizen().addTrait(HealthTrait.class);
                    case FALSE -> target.getDenizenNPC().getCitizen().removeTrait(HealthTrait.class);
                    case TOGGLE -> {
                        if (target.getDenizenNPC().getCitizen().hasTrait(HealthTrait.class)) {
                            target.getDenizenNPC().getCitizen().removeTrait(HealthTrait.class);
                        }
                        else {
                            target.getDenizenNPC().getCitizen().addTrait(HealthTrait.class);
                        }
                    }
                }
            }
        }
        if (amount != null) {
            double amountDouble = amount.asDouble();
            for (EntityTag target : entities) {
                if (target.isCitizensNPC()) {
                    if (target.getDenizenNPC().getCitizen().hasTrait(HealthTrait.class)) {
                        HealthTrait trait = target.getDenizenNPC().getCitizen().getOrAddTrait(HealthTrait.class);
                        trait.setMaxhealth(amount.asInt());
                        if (heal) {
                            trait.setHealth(amountDouble);
                        }
                    }
                    else {
                        Debug.echoError(scriptEntry, "NPC doesn't have health trait!");
                    }
                }
                else if (target.isLivingEntity()) {
                    target.getLivingEntity().getAttribute(Attribute.MAX_HEALTH).setBaseValue(amountDouble);
                    if (heal) {
                        target.getLivingEntity().setHealth(amountDouble);
                    }
                }
                else {
                    Debug.echoError(scriptEntry, "Entity '" + target.identify() + "'is not alive!");
                }
            }
        }
    }
}
