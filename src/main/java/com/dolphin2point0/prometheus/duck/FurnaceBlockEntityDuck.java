package com.dolphin2point0.prometheus.duck;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public interface FurnaceBlockEntityDuck {
    boolean prometheus$furnaceUpdated();
    void prometheus$setWasLit(boolean setTo);
    boolean prometheus$wasLit();
}
