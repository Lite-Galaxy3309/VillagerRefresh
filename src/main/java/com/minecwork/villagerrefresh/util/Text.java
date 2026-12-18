package com.minecwork.villagerrefresh.util;

import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.List;

/** 颜色代码与文本工具。 */
public final class Text {

    private Text() {
    }

    /** 把 &amp; 颜色代码转换成 Minecraft 颜色代码。 */
    public static String color(String text) {
        return text == null ? "" : ChatColor.translateAlternateColorCodes('&', text);
    }

    /** 批量转换颜色代码。 */
    public static List<String> color(List<String> lines) {
        List<String> out = new ArrayList<>();
        if (lines == null) {
            return out;
        }
        for (String line : lines) {
            out.add(color(line));
        }
        return out;
    }

    /** 去掉所有颜色代码。 */
    public static String strip(String text) {
        return text == null ? "" : ChatColor.stripColor(text);
    }
}
