package com.cracktier.mixin;

import com.cracktier.CrackTierMod;
import com.cracktier.TagText;
import com.cracktier.TierCache;
import com.cracktier.TierConfig;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adds "[icon] HT5 | " in front of names in the tab list. */
@Mixin(PlayerListHud.class)
public abstract class PlayerListHudMixin {
    @Inject(method = "getPlayerName", at = @At("RETURN"), cancellable = true)
    private void cracktier$addTag(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        TierConfig cfg = CrackTierMod.CONFIG;
        if (cfg == null || !cfg.showInTabList) return;

        Text original = cir.getReturnValue();
        TierCache.Tag tag = CrackTierMod.tagFor(original.getString());
        if (tag == null) return;
        cir.setReturnValue(TagText.prefix(tag, cfg).append(original));
    }
}
