package alexthw.ars_elemental.common.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record ElementProtectionFlag(boolean flag) {
    public static Codec<ElementProtectionFlag> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.fieldOf("flag").forGetter(ElementProtectionFlag::flag)).apply(instance, ElementProtectionFlag::new));

    public static StreamCodec<RegistryFriendlyByteBuf, ElementProtectionFlag> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, ElementProtectionFlag::flag, ElementProtectionFlag::new);

    public ElementProtectionFlag() {
        this(false);
    }

}

