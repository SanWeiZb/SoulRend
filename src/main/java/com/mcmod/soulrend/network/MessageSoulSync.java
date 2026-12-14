package com.mcmod.soulrend.network;

import com.mcmod.soulrend.SoulRendMod;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/**
 * Server to client update of a Soul Rend Blade's stored soul count. Item NBT
 * does not normally resynchronise when changed inside an existing stack, so
 * the tooltip and enchantment glint need this small packet.
 *
 * The actual client-side work is delegated to the proxy so this common class
 * stays free of client-only references (important for dedicated servers).
 */
public class MessageSoulSync implements IMessage {
    private int souls;
    private int slot;

    public MessageSoulSync() {
    }

    public MessageSoulSync(int souls, int slot) {
        this.souls = souls;
        this.slot = slot;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.souls = buf.readInt();
        this.slot = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.souls);
        buf.writeInt(this.slot);
    }

    public static class Handler implements IMessageHandler<MessageSoulSync, IMessage> {
        @Override
        public IMessage onMessage(MessageSoulSync message, MessageContext ctx) {
            SoulRendMod.proxy.handleSoulSync(message.souls, message.slot);
            return null;
        }
    }
}
