package com.barelytethered.fabric;

import net.fabricmc.api.ClientModInitializer;

public class BarelyTetheredFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FabricVersionInit.initClient();
    }
}
