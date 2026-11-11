package net.cozystudios.cozystudioscore.fluidlogging.network;

import net.cozystudios.cozystudioscore.fluidlogging.Fluidlogging;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record ClientboundFluidUpdatePacket(
        BlockPos pos,
        FluidState state
) implements FabricPacket {

    public static final Identifier ID = Fluidlogging.id("fluid_update");
    public static final PacketType<ClientboundFluidUpdatePacket> PACKET_TYPE =
            PacketType.create(ID, ClientboundFluidUpdatePacket::read);

    @Override
    public PacketType<?> getType() {
        return PACKET_TYPE;
    }

    public void apply(ClientPlayerEntity player, PacketSender sender) {
        ClientPacketHandler.handleFluidUpdate(this.pos, this.state);
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeBlockPos(this.pos);
        buf.writeVarInt(Fluid.STATE_IDS.getRawId(this.state));
    }

    public static ClientboundFluidUpdatePacket read(PacketByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        FluidState state = Fluid.STATE_IDS.get(buf.readVarInt());
        return new ClientboundFluidUpdatePacket(pos, state);
    }
}
