package com.denizenscript.denizen.scripts.commands.entity;

import com.denizenscript.denizen.npc.traits.HungerTrait;
import com.denizenscript.denizen.objects.EntityTag;
import com.denizenscript.denizen.objects.NPCTag;
import com.denizenscript.denizen.objects.PlayerTag;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizen.utilities.depends.Depends;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.objects.core.ElementTag;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import com.denizenscript.denizencore.utilities.debugging.Debug;

public class FeedCommand extends AbstractCommand {

    public FeedCommand() {
        setName("feed");
        setSyntax("feed (<entity>) (amount:<#>) (saturation:<#.#>)");
        setRequiredArguments(0, 3);
        isProcedural = false;
        addRemappedPrefixes("amount", "amt", "quantity", "qty", "a", "q");
        addRemappedPrefixes("saturation", "sat", "s");
        autoCompile();
    }

    // <--[command]
    // @Name Feed
    // @Syntax feed (<entity>) (amount:<#>) (saturation:<#.#>)
    // @Required 0
    // @Maximum 3
    // @Short Feed the player or npc.
    // @Group entity
    //
    // @Description
    // Feeds the player or npc specified.
    //
    // By default targets the player attached to the script queue and feeds a full amount.
    //
    // Accepts the 'amount:' argument, which is in half bar increments, up to a total of 20 food points.
    // The amount may be negative, to cause hunger instead of satiating it.
    //
    // You can optionally also specify an amount to change the saturation by.
    // By default, the saturation change will be the same as the food level change.
    // This is also up to a total of 20 points. This value may also be negative.
    //
    // Also accepts the 'target:<entity>' argument to specify the entity which will be fed the amount.
    //
    // @Tags
    // <PlayerTag.food_level>
    // <PlayerTag.formatted_food_level>
    // <PlayerTag.saturation>
    //
    // @Usage
    // Use to feed the player for 5 foodpoints (or 2.5 bars).
    // - feed amount:5
    //
    // @Usage
    // Use to feed an NPC for 10 foodpoints (or 5 bars).
    // - feed <npc> amount:10
    //
    // @Usage
    // Use to feed a player from a definition fully without refilling saturation.
    // - feed <[player]> saturation:0
    // -->

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("entity") @ArgLinear @ArgDefaultNull EntityTag entity,
                                   @ArgName("amount") @ArgPrefixed @ArgDefaultText("20") ElementTag amount,
                                   @ArgName("saturation") @ArgPrefixed @ArgDefaultNull ElementTag saturation,
                                   @ArgName("player") boolean playerArg, // backwards compat
                                   @ArgName("npc") boolean npcArg) { // backwards compat
        PlayerTag player = null;
        NPCTag npc = null;
        if (entity.canBeType(PlayerTag.class)) {
            player = entity.asType(PlayerTag.class, scriptEntry.getContext());
        }
        else if (Depends.citizens != null && entity.canBeType(NPCTag.class)) {
            npc = entity.asType(NPCTag.class, scriptEntry.getContext());
        }
        else if (playerArg && Utilities.entryHasPlayer(scriptEntry)) {
            player = Utilities.getEntryPlayer(scriptEntry);
        }
        else if (Depends.citizens != null && npcArg && Utilities.entryHasNPC(scriptEntry)) {
            npc = Utilities.getEntryNPC(scriptEntry);
        }
        else {
            throw new InvalidArgumentsRuntimeException("Must specify a valid entity!");
        }
        if (saturation == null) {
            saturation = amount;
        }
        if (npc != null) {
            if (!npc.getCitizen().hasTrait(HungerTrait.class)) {
                Debug.echoError(scriptEntry, "This NPC does not have the HungerTrait enabled! Use /trait hunger");
                return;
            }
            npc.getCitizen().getOrAddTrait(HungerTrait.class).feed(amount.asInt());
        }
        else {
            int result = Math.max(0, Math.min(20, player.getPlayerEntity().getFoodLevel() + amount.asInt()));
            player.getPlayerEntity().setFoodLevel(result);
            float satResult = Math.max(0, Math.min(20, player.getPlayerEntity().getSaturation() + saturation.asFloat()));
            player.getPlayerEntity().setSaturation(satResult);
            Debug.echoDebug(scriptEntry, "Player food level updated to " + result + " food and " +  satResult + " saturation.");
        }
    }
}
