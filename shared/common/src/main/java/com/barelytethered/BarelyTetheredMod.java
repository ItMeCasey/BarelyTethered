package com.barelytethered;

import com.barelytethered.core.BarelyTetheredConfigValues;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BarelyTetheredMod {
    public static final String MOD_ID = "barelytethered";
    public static final String MOD_NAME = "Barely Tethered";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);
    public static final BarelyTetheredConfigValues CONFIG = new BarelyTetheredConfigValues();

    private BarelyTetheredMod() {}
}
