package com.cracktier.mixin;

import com.cracktier.CrackTierMod;
import com.cracktier.TagText;
import com.cracktier.TierCache;
import com.cracktier.TierConfig;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds "[icon] HT5 | " in front of the nametag shown above other players' heads. */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "updateRenderState", at = @At("RETURN"))
    private void cracktier$addTag(Entity entity, EntityRenderState state, float tickProgress, CallbackInfo ci) {
        TierConfig cfg = CrackTierMod.CONFIG;
        if (cfg == null || !cfg.showAboveHead) return;
        if (!(entity instanceof AbstractClientPlayerEntity) || state.displayName == null) return;

        TierCache.Tag tag = CrackTierMod.CACHE.lookup(entity.getName().getString(), cfg.mode);
        if (tag == null) return;
        state.displayName = TagText.prefix(tag, cfg).append(state.displayName);
    }
}
