package com.hysteria.practice.visual.tablist.impl;

public class TabListThread extends Thread {

    private final TabList ziggurat;

    public TabListThread(TabList ziggurat) {
        this.ziggurat = ziggurat;
    }

    @Override
    public void run() {
        while(true) {
            for (GhostlyTablist tablist : ziggurat.getTablists().values()) {
                try {
                    tablist.update();
                } catch (Throwable throwable) {
                    throwable.printStackTrace();
                }
            }
            try {
                sleep(ziggurat.getTicks() * 50);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

}
