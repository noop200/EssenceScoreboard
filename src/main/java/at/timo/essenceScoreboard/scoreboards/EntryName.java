package at.timo.essenceScoreboard.scoreboards;

import org.bukkit.ChatColor;

public enum EntryName {

    ENTRY_0(ChatColor.DARK_PURPLE.toString(), 0),
    ENTRY_1(ChatColor.DARK_GRAY.toString(), 1),
    ENTRY_2(ChatColor.DARK_RED.toString(), 2),
    ENTRY_3(ChatColor.DARK_BLUE.toString(), 3),
    ENTRY_4(ChatColor.DARK_AQUA.toString(), 4),
    ENTRY_5(ChatColor.DARK_GREEN.toString(), 5),
    ENTRY_6(ChatColor.LIGHT_PURPLE.toString(), 6),
    ENTRY_7(ChatColor.BOLD.toString(), 7),
    ENTRY_8(ChatColor.STRIKETHROUGH.toString(), 8),
    ENTRY_9(ChatColor.RED.toString(), 9),
    ENTRY_10(ChatColor.BLUE.toString(), 10),
    ENTRY_11(ChatColor.ITALIC.toString(), 11),
    ENTRY_12(ChatColor.GREEN.toString(), 12),
    ENTRY_13(ChatColor.WHITE.toString(), 13),
    ENTRY_14(ChatColor.MAGIC.toString(), 14);

    private final String entryName;
    private final int entry;

    EntryName(String entryName, int entry) {
        this.entryName = entryName;
        this.entry = entry;
    }

    public int getEntry() {
        return entry;
    }

    public String getEntryName() {
        return entryName;
    }
}
