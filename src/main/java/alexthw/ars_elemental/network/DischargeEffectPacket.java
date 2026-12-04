package alexthw.ars_elemental.network;

import alexthw.ars_elemental.registry.ModParticles;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.client.particle.ColoredDynamicTypeData;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.common.network.AbstractPacket;
import com.hollingsworth.arsnouveau.common.network.Networking;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;

import static com.hollingsworth.arsnouveau.client.registry.ModParticles.SPARKLE_TYPE;

public class DischargeEffectPacket extends AbstractPacket {

    public Vec3 from;
    public Vec3 to;
    public ParticleColor color;

    public DischargeEffectPacket(Vec3 from, Vec3 to, ParticleColor colors) {
        this.from = from;
        this.to = to;
        this.color = colors;
    }

    public static void encode(DischargeEffectPacket msg, FriendlyByteBuf buf) {
        encodePos(buf, msg.from);
        encodePos(buf, msg.to);
        buf.writeInt(msg.color.getColor());
    }

    public static void encodePos(@Nonnull FriendlyByteBuf buf, @Nonnull Vec3 item) {
        buf.writeDouble(item.x);
        buf.writeDouble(item.y);
        buf.writeDouble(item.z);
    }

    public static DischargeEffectPacket decode(FriendlyByteBuf buf) {
        Vec3 from = decodeVector3d(buf);
        Vec3 to = decodeVector3d(buf);
        int colors = buf.readInt();
        return new DischargeEffectPacket(from, to, ParticleColor.fromInt(colors));
    }

    public static Vec3 decodeVector3d(@Nonnull FriendlyByteBuf buf) {
        double x = buf.readDouble();
        double y = buf.readDouble();
        double z = buf.readDouble();
        return new Vec3(x, y, z);
    }


    public static void send(@Nonnull Level level, @Nonnull ParticleColor spellColor, @Nonnull Vec3 fromPoint, @Nonnull Vec3 hitPoint) {
        Vec3 midpoint = fromPoint.add(hitPoint).scale(0.5);
        double radius = 64.0 + fromPoint.distanceTo(midpoint);
        //double radiusSqr = radius * radius;

        if (level instanceof ServerLevel serverLevel) {
            DischargeEffectPacket fx = new DischargeEffectPacket(fromPoint, hitPoint, spellColor);

            Networking.sendToNearbyClient(serverLevel, BlockPos.containing(hitPoint), fx);
        }
    }

    @Override
    public void onClientReceived(Minecraft minecraft, Player player) {
        if (player == null) return;
        Level level = player.level();

        Vec3 delta = to.subtract(from);
        double distance = delta.length();
        if (distance < 1.0E-4) return;

        Vec3 dir = delta.scale(1.0 / distance);
        Vec3 upRef = Math.abs(dir.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 right = dir.cross(upRef).normalize();
        Vec3 up = right.cross(dir).normalize();

        int segments = Mth.clamp((int) Math.ceil(distance * 2.5), 4, 24);
        double jitterScale = Math.min(0.75, distance * 0.2);

        Vec3[] points = new Vec3[segments + 1];
        points[0] = from;
        points[segments] = to;

        for (int i = 1; i < segments; i++) {
            double t = (double) i / segments;
            // Taper offset near ends so the bolt stays anchored to from and to
            double envelope = Math.sin(t * Math.PI);
            double angle = level.random.nextDouble() * Math.PI * 2.0;
            double mag = level.random.nextDouble() * jitterScale * envelope;

            Vec3 base = from.add(delta.scale(t));
            Vec3 offset = right.scale(Math.cos(angle) * mag).add(up.scale(Math.sin(angle) * mag));
            points[i] = base.add(offset);
        }

        for (int i = 0; i < segments; i++) {
            Vec3 a = points[i];
            Vec3 b = points[i + 1];
            double segLen = a.distanceTo(b);
            int steps = Math.max(2, (int) Math.ceil(segLen * 2.5));

            for (int s = 0; s < steps; s++) {
                double st = (double) s / steps;
                double globalT = ((double) i + st) / segments;
                double speed = Mth.lerp(globalT, 0.08, 0.01);

                double px = Mth.lerp(st, a.x, b.x);
                double py = Mth.lerp(st, a.y, b.y) + 0.5;
                double pz = Mth.lerp(st, a.z, b.z);

                if (s % 3 == 0) level.addParticle(
                        new ColoredDynamicTypeData(SPARKLE_TYPE.get(), color, 0.5F, 12),
                        px, py, pz,
                        (level.random.nextFloat() - 0.5) * 2.0 * speed,
                        (level.random.nextFloat() - 0.5) * 2.0 * speed,
                        (level.random.nextFloat() - 0.5) * 2.0 * speed
                );

                if (s % 2 == 0) {
                    level.addParticle(
                            ModParticles.SPARK.get(),
                            px, py, pz,
                            (level.random.nextFloat() - 0.5) * speed,
                            (level.random.nextFloat() - 0.5) * speed,
                            (level.random.nextFloat() - 0.5) * speed
                    );
                }
            }
        }
    }

    public static final CustomPacketPayload.Type<DischargeEffectPacket> TYPE = new CustomPacketPayload.Type<>(ArsNouveau.prefix("discharge_effect"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DischargeEffectPacket> CODEC = StreamCodec.ofMember(DischargeEffectPacket::encode, DischargeEffectPacket::decode);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}

