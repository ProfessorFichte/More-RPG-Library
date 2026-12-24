package com.mrpg_lib.mixin;

import net.minecraft.client.option.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyBinding.class)
public interface KeyBindingAccessor {
    @Accessor("timesPressed")
    int mrpg$getTimesPressed();

    @Accessor("timesPressed")
    void mrpg$setTimesPressed(int timesPressed);
}
