package alexthw.ars_elemental.common.entity.familiars;

import alexthw.ars_elemental.common.entity.WraithEntity;
import com.hollingsworth.arsnouveau.api.familiar.AbstractFamiliarHolder;
import com.hollingsworth.arsnouveau.api.familiar.IFamiliar;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

import static alexthw.ars_elemental.ArsElemental.prefix;

public class WraithHolder extends AbstractFamiliarHolder {

    public WraithHolder() {
        super(prefix("wraith_familiar"), (e) -> e instanceof WraithEntity);
    }

    @Override
    public IFamiliar getSummonEntity(Level world, CompoundTag tag) {
        var flashjack = new WraithFamiliar(world);
        flashjack.setTagData(tag);
        return flashjack;
    }

    @Override
    public String getBookName() {
        return "Wraith";
    }

    @Override
    public String getBookDescription() {
        return "A Wraith Familiar increases the damage of Anima spells by 2. You can give it a Totem of Undying to hold as a mask, which will trigger if the owner is in danger. Obtained by performing the Ritual of Binding near a Wraith.";
    }
}
