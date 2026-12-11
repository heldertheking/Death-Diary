package com.heldertheking.deathdiary.gui.entity;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;

public class DummyPlayer extends RemotePlayer {
    // Never added to the level, aka. valid and stable seed
    private static final int DUMMY_ENTITY_ID = 0x7FFF_FF00;

    public DummyPlayer(ClientLevel level, GameProfile profile) {
        super(level, profile);
        setId(DUMMY_ENTITY_ID);
    }

    public void setModelParts(int mask) {
        this.entityData.set(DATA_PLAYER_MODE_CUSTOMISATION, (byte) mask);
    }
}
