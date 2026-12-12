package com.barelytethered.neoforge;

import com.barelytethered.client.TetherFrameRenderer26;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class NeoForgeOverlayHook {
    private NeoForgeOverlayHook() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener((SubmitCustomGeometryEvent e) ->
                TetherFrameRenderer26.submit(e.getPoseStack(), e.getSubmitNodeCollector()));
    }
}
