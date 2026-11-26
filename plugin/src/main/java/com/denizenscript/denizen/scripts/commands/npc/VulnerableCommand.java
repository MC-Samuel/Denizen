package com.denizenscript.denizen.scripts.commands.npc;

import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.ArgDefaultText;
import com.denizenscript.denizencore.scripts.commands.generator.ArgName;
import com.denizenscript.denizencore.scripts.commands.generator.ArgPrefixed;
import net.citizensnpcs.api.npc.NPC;

public class VulnerableCommand extends AbstractCommand {

    public VulnerableCommand() {
        setName("vulnerable");
        setSyntax("vulnerable (state:{true}/false/toggle)");
        setRequiredArguments(0, 1);
        isProcedural = false;
        autoCompile();
    }

    // <--[command]
    // @Name Vulnerable
    // @Syntax vulnerable (state:{true}/false/toggle)
    // @Required 0
    // @Maximum 1
    // @Plugin Citizens
    // @Short Sets whether an NPC is vulnerable.
    // @Group npc
    //
    // @Description
    // Toggles whether an NPC can be hurt or not.
    //
    // @Tags
    // <NPCTag.invulnerable>
    //
    // @Usage
    // Makes an NPC vulnerable.
    // - vulnerable state:true
    //
    // @Usage
    // Makes an NPC vulnerable if it is not, and invulnerable if it is.
    // - vulnerable
    //
    // -->

    public enum State {TRUE, FALSE, TOGGLE}

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("state") @ArgPrefixed @ArgDefaultText("true") State state) {
        if (!Utilities.entryHasNPC(scriptEntry)) {
            throw new InvalidArgumentsRuntimeException("This command requires a linked NPC!");
        }
        NPC npc = Utilities.getEntryNPC(scriptEntry).getCitizen();
        switch (state) {
            case TRUE -> npc.setProtected(true);
            case FALSE -> npc.setProtected(false);
            case TOGGLE -> npc.setProtected(!npc.isProtected());
        }
    }
}
