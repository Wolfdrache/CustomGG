package com.wolfdrache.customggbg.commands;

import java.util.List;
import java.util.Map;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

import com.wolfdrache.customggbg.managers.FileManager;
import com.wolfdrache.customggbg.managers.GgReplaceManager;
import com.wolfdrache.customggbg.model.RenameMode;
import com.wolfdrache.customggbg.model.ReplaceTextModel;

public class RenameOptionCommand implements TabExecutor {
    private final GgReplaceManager ggReplaceManager;
    private final FileManager fileManager;
    private final Map<String, RenameMode> validModes = Map.of(
        "gg", RenameMode.GG,
        "bg", RenameMode.BG,
        "specialGg", RenameMode.SpecialGG,
        "specialBg", RenameMode.SpecialBG
    );

    public RenameOptionCommand(GgReplaceManager ggReplaceManager, FileManager fileManager){
        this.ggReplaceManager = ggReplaceManager;
        this.fileManager = fileManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args){
        if (args.length != 3){
            sendWrongCommandUsage(sender);
            return true;
        }
        String modeStr = args[0].toLowerCase();
        if (!validModes.containsKey(modeStr)){
            sendWrongCommandUsage(sender);
            return true;
        }
        RenameMode mode = validModes.get(modeStr);
        String oldMsg = args[1].replace("_", " ");
        String newMsg = args[2].replace("_", " ");
        ReplaceTextModel oldModel = new ReplaceTextModel(oldMsg, mode.isGG, mode.isSpecial);
        ReplaceTextModel newModel = new ReplaceTextModel(newMsg, mode.isGG, mode.isSpecial);
        ggReplaceManager.replaceTextModel(oldModel, newModel);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1){
            return validModes.keySet().stream()
                .filter(opt -> opt.startsWith(args[0].toLowerCase()))
                .toList();
        } else if (args.length == 2) {
            RenameMode mode = validModes.get(args[0].toLowerCase());
            if (mode != null) {
                return (mode.isSpecial ? 
                    fileManager.loadSpecialOptions(mode.isGG) : fileManager.loadOptions(mode.isGG))
                    .stream()
                    .map(opt -> opt.replace(" ", "_"))
                    .filter(opt -> opt.startsWith(args[1]))
                    .toList();
            }
        }
        return List.of();
    }

    private void sendWrongCommandUsage(CommandSender sender){
        sender.sendMessage("Ersetze in den Nachrichten Lehrzeichen mit '_'");
        sender.sendMessage("Nutzung: /renameoption <gg|bg|specialGg|specialBg> [alteNachticht] [neueNachricht]");
    }
}
