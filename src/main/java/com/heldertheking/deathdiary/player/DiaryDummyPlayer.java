package com.heldertheking.deathdiary.player;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;

public final class DiaryDummyPlayer extends RemotePlayer {
    // Never added to the level, so this only has to be a valid, stable seed
    private static final int DUMMY_ENTITY_ID = 0x7FFF_FF00;

    public DiaryDummyPlayer(ClientLevel level, GameProfile profile) {
        super(level, profile);
        setId(DUMMY_ENTITY_ID);
    }

    public void setModelParts(int mask) {
        this.entityData.set(DATA_PLAYER_MODE_CUSTOMISATION, (byte) mask);
    }
}