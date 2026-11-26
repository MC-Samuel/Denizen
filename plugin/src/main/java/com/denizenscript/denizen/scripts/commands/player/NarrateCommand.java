package com.denizenscript.denizen.scripts.commands.player;

import com.denizenscript.denizen.objects.PlayerTag;
import com.denizenscript.denizen.tags.BukkitTagContext;
import com.denizenscript.denizen.utilities.FormattedTextHelper;
import com.denizenscript.denizen.utilities.Utilities;
import com.denizenscript.denizencore.exceptions.InvalidArgumentsRuntimeException;
import com.denizenscript.denizencore.objects.ObjectTag;
import com.denizenscript.denizencore.scripts.ScriptEntry;
import com.denizenscript.denizencore.scripts.ScriptFormattingContext;
import com.denizenscript.denizencore.scripts.ScriptRegistry;
import com.denizenscript.denizencore.scripts.commands.AbstractCommand;
import com.denizenscript.denizencore.scripts.commands.generator.*;
import com.denizenscript.denizencore.scripts.containers.ScriptContainer;
import com.denizenscript.denizencore.scripts.containers.core.FormatScriptContainer;
import com.denizenscript.denizencore.tags.TagManager;
import com.denizenscript.denizencore.utilities.debugging.Debug;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.Bukkit;

import java.util.List;
import java.util.UUID;

public class NarrateCommand extends AbstractCommand {

    public static final String NARRATE_FORMAT_TYPE = ScriptFormattingContext.registerFormatType("narrate");

    public NarrateCommand() {
        setName("narrate");
        setSyntax("narrate [<text>] (targets:<player>|...) (format:<script>) (per_player) (from:<uuid>)");
        setRequiredArguments(1, 5);
        setParseArgs(false);
        isProcedural = true;
        addRemappedPrefixes("targets", "target", "t");
        addRemappedPrefixes("format", "f");
        autoCompile();
    }

    // <--[command]
    // @Name Narrate
    // @Syntax narrate [<text>] (targets:<player>|...) (format:<script>) (per_player) (from:<uuid>)
    // @Required 1
    // @Maximum 5
    // @Short Shows some text to the player.
    // @Group player
    //
    // @Description
    // Prints some text into the target's chat area. If no target is specified it will default to the attached player or the console.
    //
    // You can format the text with <@link language Format Script Containers> using the 'format' argument, or with the "narrate" format type (see <@link language Script Formats>).
    //
    // Optionally use 'per_player' with a list of player targets, to have the tags in the text input be reparsed for each and every player.
    // So, for example, "- narrate 'hello <player.name>' targets:<server.online_players>"
    // would normally say "hello bob" to every player (every player sees the exact same name in the text, ie bob sees "hello bob", steve also sees "hello bob", etc)
    // but if you use "per_player", each player online would see their own name (so bob sees "hello bob", steve sees "hello steve", etc).
    //
    // Optionally, specify 'from:<uuid>' to indicate that message came from a specific UUID (used for things like the vanilla client social interaction block option).
    //
    // @Tags
    // None
    //
    // @Usage
    // Use to narrate text to the player.
    // - narrate "Hello World!"
    //
    // @Usage
    // Use to narrate text to a list of players.
    // - narrate "Hello there." targets:<[player]>|<[someplayer]>|<[thatplayer]>
    //
    // @Usage
    // Use to narrate text to a unique message to every player on the server.
    // - narrate "Hello <player.name>, your secret code is <util.random.duuid>." targets:<server.online_players> per_player
    // -->

    public static void autoExecute(ScriptEntry scriptEntry,
                                   @ArgName("text") @ArgLinear String text,
                                   @ArgName("targets") @ArgPrefixed @ArgDefaultNull @ArgSubType(PlayerTag.class) List<PlayerTag> targets,
                                   @ArgName("format") @ArgPrefixed @ArgDefaultNull String format,
                                   @ArgName("per_player") boolean perPlayer,
                                   @ArgName("from") @ArgPrefixed @ArgDefaultNull ObjectTag from) {
        FormatScriptContainer formatScript = null;
        if (format != null) {
            formatScript = ScriptRegistry.getScriptContainer(TagManager.tag(format, scriptEntry.getContext()));
            if (formatScript == null) {
                throw new InvalidArgumentsRuntimeException("Could not find format script matching '" + formatScript + "'");
            }
        }
        if (targets == null) {
            if (Utilities.entryHasPlayer(scriptEntry)) {
                targets = List.of(Utilities.getEntryPlayer(scriptEntry));
            }
        }
        if (scriptEntry.getResidingQueue().procedural) {
            Debug.echoError("'Narrate' should not be used in a procedure script. Consider the 'debug' command instead.");
        }
        BukkitTagContext context = (BukkitTagContext) scriptEntry.getContext();
        if (!perPlayer || targets == null) {
            text = TagManager.tag(text, context);
        }
        UUID fromId = null;
        if (from != null) {
            if (from.canBeType(PlayerTag.class)) {
                fromId = from.asType(PlayerTag.class, scriptEntry.getContext()).getUUID();
            }
            else {
                fromId = UUID.fromString(from.toString());
            }
        }
        ScriptFormattingContext formattingContext;
        if (formatScript != null) {
            formattingContext = formatScript.getAsFormattingContext();
        }
        else {
            ScriptContainer scriptContainer = scriptEntry.getScriptContainer();
            formattingContext = scriptContainer != null ? scriptContainer.getFormattingContext() : null;
        }
        if (targets == null) {
            Bukkit.getServer().getConsoleSender().spigot().sendMessage(FormattedTextHelper.parse(formattingContext != null ? formattingContext.format(NARRATE_FORMAT_TYPE, text, scriptEntry) : text, ChatColor.WHITE));
            return;
        }
        for (PlayerTag player : targets) {
            if (player == null) {
                Debug.echoError("Narrated to non-existent player!?");
                continue;
            }
            if (!player.isOnline()) {
                Debug.echoDebug(scriptEntry, "Player is offline, can't narrate to them. Skipping.");
                continue;
            }
            String personalText = text;
            if (perPlayer) {
                context.player = player;
                personalText = TagManager.tag(personalText, context);
            }
            BaseComponent[] component = FormattedTextHelper.parse(formattingContext != null ? formattingContext.format(NARRATE_FORMAT_TYPE, personalText, scriptEntry) : personalText, ChatColor.WHITE);
            if (fromId == null) {
                player.getPlayerEntity().spigot().sendMessage(component);
            }
            else {
                player.getPlayerEntity().spigot().sendMessage(ChatMessageType.CHAT, fromId, component);
            }
        }
    }
}
