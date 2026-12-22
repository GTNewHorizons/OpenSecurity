package pcl.opensecurity.networking;

import net.minecraft.entity.player.EntityPlayerMP;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import pcl.opensecurity.containers.KVMContainer;

public class OSPacketHandler implements IMessage {

    int side;

    public OSPacketHandler() {}

    public OSPacketHandler(int side) {
        this.side = side;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        side = ByteBufUtils.readVarInt(buf, 1);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeVarInt(buf, side, 1);
    }

    public static class PacketHandler implements IMessageHandler<OSPacketHandler, IMessage> {

        @Override
        public IMessage onMessage(OSPacketHandler message, MessageContext ctx) {
            if (message.side < 0 || message.side > 5) return null;
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player.openContainer instanceof KVMContainer container && container.canInteractWith(player)) {
                container.getTileEntity().setSide(message.side, true);
            }
            return null;
        }
    }
}
