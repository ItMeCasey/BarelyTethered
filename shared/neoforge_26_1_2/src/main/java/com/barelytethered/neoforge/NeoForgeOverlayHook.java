package com.barelytethered.neoforge;

import com.barelytethered.client.TetherFrameRenderer26;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class NeoForgeOverlayHook {
    private NeoForgeOverlayHook() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent.AfterTranslucentBlocks e) ->
                TetherFrameRenderer26.render(e.getPoseStack()));
    }
}
