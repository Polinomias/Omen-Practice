package com.hysteria.practice.utilities;

import com.hysteria.practice.HyPractice;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class Animation {

    public static String title, footer;

    public static void init() {
        List<String> titles = HyPractice.get().getScoreboardConfig().getStringList("TITLE");
        AtomicInteger p = new AtomicInteger();
        TaskUtil.runTimerAsync(() -> {
            if (p.get() == titles.size()) p.set(0);
            title = titles.get(p.getAndIncrement());
        }, 0L, (long) (HyPractice.get().getScoreboardConfig().getDouble("TITLE-TASK") * 20L));

        if (HyPractice.get().getScoreboardConfig().getBoolean("FOOTER-ENABLED")) {
            List<String> footers = HyPractice.get().getScoreboardConfig().getStringList("FOOTER");
            while (!footers.isEmpty()) {
                String lastFooter = footers.get(footers.size() - 1);
                if (lastFooter != null && !lastFooter.trim().isEmpty()) break;
                footers.remove(footers.size() - 1);
            }
            AtomicInteger b = new AtomicInteger();
            if (footers.isEmpty()) {
                footer = "";
            } else {
                TaskUtil.runTimerAsync(() -> {
                    if (b.get() >= footers.size()) b.set(0);
                    footer = footers.get(b.getAndIncrement()).trim();
                }, 0L, (long) (HyPractice.get().getScoreboardConfig().getDouble("FOOTER-TASK") * 20L));
            }
        }
    }

    public static String getScoreboardTitle() {
        return title;
    }

    public static String getScoreboardFooter() {
        return footer;
    }

}
