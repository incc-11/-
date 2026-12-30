package com.weixin.tool;

/**
 * 字符串工具类
 */
public class Tool {

    /**
     * 用指定字符补全字符串到指定长度
     */
    public static String padString(String input, int size, char padChar, boolean leftPad) {
        if (leftPad) {
            return String.format("%1$" + size + "s", input).replace(' ', padChar);
        } else {
            return String.format("%1$-" + size + "s", input).replace(' ', padChar);
        }
    }
}
