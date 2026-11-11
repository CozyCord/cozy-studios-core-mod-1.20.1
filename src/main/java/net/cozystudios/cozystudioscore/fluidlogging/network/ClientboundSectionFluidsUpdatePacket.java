package net.cozystudios.cozystudioscore.fluidlogging.network;

import it.unimi.dsi.fastutil.shorts.ShortSet;
import net.cozystudios.cozystudioscore.fluidlogging.Fluidlogging;
import net.cozystudios.cozystudioscore.fluidlogging.mixin.extensions.LevelChunkSectionExtension;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.chunk.ChunkSection;

public class ClientboundSectionFluidsUpdatePacket implements FabricPacket {

    public static final Identifier ID = Fluidlogging.id("section_fluids_update");
    public static final PacketType<ClientboundSectionFluidsUpdatePacket> PACKET_TYPE =
            PacketType.create(ID, ClientboundSectionFluidsUpdatePacket::read);

    private final ChunkSectionPos sectionPos;
    private final short[] positions;
    private final FluidState[] states;

    private ClientboundSectionFluidsUpdatePacket(ChunkSectionPos sectionPos, short[] positions, FluidState[] states) {
        this.sectionPos = sectionPos;
        this.positions = positions;
        this.states = states;
    }

    public ClientboundSectionFluidsUpdatePacket(ChunkSectionPos sectionPos, ShortSet shortSet, ChunkSection chunkSection) {
        int length = shortSet.size();
        this.sectionPos = sectionPos;
        this.positions = new short[length];
        this.states = new FluidState[length];

        int index = 0;
        for (short pos : shortSet) {
            this.positions[index] = pos;
            this.states[index] = ((LevelChunkSectionExtension) chunkSection).getFluidStateExact(
                    ChunkSectionPos.unpackLocalX(pos),
                    ChunkSectionPos.unpackLocalY(pos),
                    ChunkSectionPos.unpackLocalZ(pos)
            );
            index++;
        }
    }

    @Override
    public PacketType<?> getType() {
        return PACKET_TYPE;
    }

    public void apply(ClientPlayerEntity player, PacketSender sender) {
        ClientPacketHandler.handleSectionFluidsUpdate(this.sectionPos, this.positions, this.states);
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeLong(this.sectionPos.asLong());
        buf.writeVarInt(this.positions.length);

        for (int i = 0; i < this.positions.length; i++) {
            buf.writeVarLong((long) Fluidlogging.getFluidId(this.states[i]) << 12 | (long) this.positions[i]);
        }
    }

    public static ClientboundSectionFluidsUpdatePacket read(PacketByteBuf buf) {
        ChunkSectionPos sectionPos = ChunkSectionPos.from(buf.readLong());
        int length = buf.readVarInt();
        short[] positions = new short[length];
        FluidState[] states = new FluidState[length];

        for (int j = 0; j < length; ++j) {
            long idAndPos = buf.readVarLong();
            positions[j] = (short) ((int) (idAndPos & 0xFFF));
            states[j] = Fluid.STATE_IDS.get((int) (idAndPos >>> 12));
        }

        return new ClientboundSectionFluidsUpdatePacket(sectionPos, positions, states);
    }
}
