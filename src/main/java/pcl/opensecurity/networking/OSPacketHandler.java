package pcl.opensecurity.networking;

import net.minecraft.entity.player.EntityPlayerMP;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import pcl.opensecurity.containers.KVMContainer;
import pcl.opensecurity.tileentity.TileEntityKVM;

public class OSPacketHandler implements IMessage {

    int x, y, z;
    int isEnabled = 0;
    int side;

    public OSPacketHandler() {}

    public OSPacketHandler(int i, int x, int y, int z, int isEnabled) {
        this.side = i;
        this.x = x;
        this.y = y;
        this.z = z;
        this.isEnabled = isEnabled;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        side = ByteBufUtils.readVarInt(buf, 1);
        x = ByteBufUtils.readVarInt(buf, 5);
        y = ByteBufUtils.readVarInt(buf, 5);
        z = ByteBufUtils.readVarInt(buf, 5);
        isEnabled = ByteBufUtils.readVarInt(buf, 1);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeVarInt(buf, side, 1);
        ByteBufUtils.writeVarInt(buf, x, 5);
        ByteBufUtils.writeVarInt(buf, y, 5);
        ByteBufUtils.writeVarInt(buf, z, 5);
        ByteBufUtils.writeVarInt(buf, isEnabled, 1);
    }

    public static class PacketHandler implements IMessageHandler<OSPacketHandler, IMessage> {

        @Override
        public IMessage onMessage(OSPacketHandler message, MessageContext ctx) {
            if (message.side < 0 || message.side > 5) return null;
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player.openContainer instanceof KVMContainer container && container.canInteractWith(player)) {
                TileEntityKVM te = container.getTileEntity();
                if (te.xCoord == message.x && te.yCoord == message.y && te.zCoord == message.z) {
                    te.setSide(message.side, message.isEnabled == 1);
                }
            }
            return null;
        }
    }
}
