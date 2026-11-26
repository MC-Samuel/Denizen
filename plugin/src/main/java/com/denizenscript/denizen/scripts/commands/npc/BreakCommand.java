package com.denizenscript.denizen.scripts.commands.npc;

import com.denizenscript.denizen.Denizen;
import com.denizenscript.denizen.objects.LocationTag;
import com.denizenscript.denizen.objects.MaterialTag;
import com.denizenscript.denizen.objects.NPCTag;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.objects.ObjectTag;
import com.denizenscript.denizencore.objects.core.ElementTag;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.Holdable;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import net.citizensnpcs.api.ai.tree.BehaviorStatus;
import net.citizensnpcs.api.npc.BlockBreaker;
import org.bukkit.Bukkit;

import java.util.HashMap;

public class BreakCommand extends AbstractCommand implements Holdable {

    public BreakCommand() {
        setName("break");
        setSyntax("break [<location>] (<npc>) (radius:<#.#>)");
        setRequiredArguments(1, 3);
        isProcedural = false;
        autoCompile();
    }

    // <--[command]
    // @Name Break
    // @Syntax break [<location>] (<npc>) (radius:<#.#>)
    // @Required 1
    // @Maximum 3
    // @Plugin Citizens
    // @Short Makes an NPC walk over and break a block.
    // @Group npc
    //
    // @Description
    // By itself, the 'break' command will act as an NPC command in the sense that an attached
    // NPC will navigate to and break the block at the attached location. It can also accept a specified npc,
    // to fulfill the command, just specify a 'fetchable' npc object. It can also accept a radius to start
    // breaking the block from within. To specify the radius, prefix the radius with 'radius:'.
    //
    // The break command is ~waitable. Refer to <@link language ~waitable>.
    //
    // @Tags
    // <NPCTag.is_navigating>
    // <NPCTag.target_location>
    //
    // @Usage
    // Use to make the npc break a related block.
    // - ~break <context.location>
    //
    // @Usage
    // Use to make a different NPC break a related block.
    // - ~break <context.location> <[some_npc]>
    //
    // @Usage
    // Use to make a different NPC break a related block and start digging from 5 blocks away.
    // - ~break <context.location> <[some_npc]> radius:5
    // -->

    // <--[action]
    // @Actions
    // dig
    //
    // @Triggers when the NPC breaks a block with the Break Command
    //
    // @Context
    // <context.location> returns the location the NPC Dug
    // <context.material> Returns the Block dug
    //
    // -->

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("location") @ArgLinear LocationTag location,
                                   @ArgName("npc") @ArgLinear @ArgDefaultNull NPCTag npcArg,
                                   @ArgName("radius") @ArgPrefixed @ArgDefaultText("2") ElementTag radius) {
        if (npcArg == null) {
            if (Utilities.entryHasNPC(scriptEntry)) {
                npcArg = Utilities.getEntryNPC(scriptEntry);
            }
            else {
                throw new InvalidArgumentsRuntimeException("Must specify a valid NPC!");
            }
        }
        final NPCTag npc = npcArg;
        final HashMap<String, ObjectTag> context = new HashMap<>();
        MaterialTag material = new MaterialTag(location.getBlock());
        context.put("location", location);
        context.put("material", material);
        final ScriptEntry se = scriptEntry;
        BlockBreaker.BlockBreakerConfiguration config = new BlockBreaker.BlockBreakerConfiguration();
        config.item(npc.getLivingEntity().getEquipment().getItemInMainHand());
        config.radius(radius.asDouble());
        config.callback(() -> {
            npc.action("dig", null, context);
            se.setFinished(true);
        });

        BlockBreaker breaker = npc.getCitizen().getBlockBreaker(location.getBlock(), config);
        if (breaker.shouldExecute()) {
            TaskRunnable run = new TaskRunnable(breaker);
            run.taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask(Denizen.getInstance(), run, 0, 1);
        }
        else {
            se.setFinished(true);
        }
    }

    private static class TaskRunnable implements Runnable {
        private int taskId;
        private final BlockBreaker breaker;

        public TaskRunnable(BlockBreaker breaker) {
            this.breaker = breaker;
        }

        @Override
        public void run() {
            if (breaker.run() != BehaviorStatus.RUNNING) {
                Bukkit.getScheduler().cancelTask(taskId);
                breaker.reset();
            }
        }
    }
}
