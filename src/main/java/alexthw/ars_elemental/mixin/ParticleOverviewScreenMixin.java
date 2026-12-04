package alexthw.ars_elemental.mixin;

import alexthw.ars_elemental.common.glyphs.MethodArcProjectile;
import alexthw.ars_elemental.common.glyphs.MethodHomingProjectile;
import com.hollingsworth.arsnouveau.api.particle.timelines.IParticleTimelineType;
import com.hollingsworth.arsnouveau.api.registry.ParticleTimelineRegistry;
import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.client.gui.book.ParticleOverviewScreen;
import com.hollingsworth.arsnouveau.client.gui.book.SpellSlottedScreen;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ParticleOverviewScreen.class)
public class ParticleOverviewScreenMixin extends SpellSlottedScreen {

    public ParticleOverviewScreenMixin(InteractionHand hand) {
        super(hand);
    }

    @Inject(method = "findTimelineFromSlot()Ljava/util/List;", at = @At("TAIL"), remap = false)
    public void addProjectileVariants(CallbackInfoReturnable<List<IParticleTimelineType<?>>> cir) {
        List<IParticleTimelineType<?>> timelines = cir.getReturnValue();
        for (AbstractSpellPart spellPart : caster.getSpell(selectedSpellSlot).recipe()) {
            IParticleTimelineType<?> timeline = null;
            if (spellPart == MethodHomingProjectile.INSTANCE || spellPart == MethodArcProjectile.INSTANCE)
                timeline = ParticleTimelineRegistry.PROJECTILE_TIMELINE.get();
            if (timeline != null && !timelines.contains(timeline)) {
                timelines.add(timeline);
            }
        }
    }

}
