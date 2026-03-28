package com.zschedule.rpc.codec;

import com.zschedule.rpc.protocol.ZMessage;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

/**
 * ZSchedule RPC 消息编码器
 * <p>
 * 将 {@link ZMessage} 按协议格式序列化为字节流。
 *
 * @author zschedule
 * @since 1.0.0
 */
public class ZMessageEncoder extends MessageToByteEncoder<ZMessage> {

    @Override
    protected void encode(ChannelHandlerContext ctx, ZMessage msg, ByteBuf out) {
        byte[] body = msg.getBody() != null ? msg.getBody() : new byte[0];

        // 写入 Magic（2 bytes）
        out.writeShort(ZMessage.MAGIC);
        // 写入 Version（1 byte）
        out.writeByte(ZMessage.VERSION);
        // 写入 MsgType（1 byte）
        out.writeByte(msg.getMessageType().getCode());
        // 写入 Codec（1 byte）
        out.writeByte(msg.getCodec());
        // 写入 SeqId（8 bytes）
        out.writeLong(msg.getSeqId());
        // 写入 BodyLen（4 bytes）
        out.writeInt(body.length);
        // 写入 Body（N bytes）
        if (body.length > 0) {
            out.writeBytes(body);
        }
    }
}
