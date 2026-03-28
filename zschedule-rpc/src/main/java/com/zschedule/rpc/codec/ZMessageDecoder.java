package com.zschedule.rpc.codec;

import com.zschedule.rpc.protocol.MessageType;
import com.zschedule.rpc.protocol.ZMessage;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;

import java.util.List;

/**
 * ZSchedule RPC 消息解码器
 * <p>
 * 继承 {@link LengthFieldBasedFrameDecoder} 处理粘包/拆包，
 * 按协议格式将字节流还原为 {@link ZMessage}。
 * <p>
 * LengthFieldBasedFrameDecoder 参数说明：
 * <ul>
 *   <li>maxFrameLength：最大帧长度 4MB</li>
 *   <li>lengthFieldOffset：13（Magic 2 + Version 1 + MsgType 1 + Codec 1 + SeqId 8 = 13）</li>
 *   <li>lengthFieldLength：4（BodyLen 字段 4 字节）</li>
 *   <li>lengthAdjustment：0</li>
 *   <li>initialBytesToStrip：0（不跳过，自行解析头部）</li>
 * </ul>
 *
 * @author zschedule
 * @since 1.0.0
 */
public class ZMessageDecoder extends LengthFieldBasedFrameDecoder {

    /** 最大帧长度 4MB */
    private static final int MAX_FRAME_LENGTH = 4 * 1024 * 1024;

    public ZMessageDecoder() {
        super(MAX_FRAME_LENGTH, 13, 4, 0, 0);
    }

    @Override
    protected Object decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        ByteBuf frame = (ByteBuf) super.decode(ctx, in);
        if (frame == null) {
            return null;
        }
        try {
            return decodeFrame(frame);
        } finally {
            frame.release();
        }
    }

    private ZMessage decodeFrame(ByteBuf frame) {
        // 校验 Magic
        short magic = frame.readShort();
        if (magic != ZMessage.MAGIC) {
            throw new IllegalStateException("非法协议头 Magic: 0x" + Integer.toHexString(magic & 0xFFFF));
        }

        // 读取头部字段
        byte version = frame.readByte();
        byte msgTypeCode = frame.readByte();
        byte codec = frame.readByte();
        long seqId = frame.readLong();
        int bodyLen = frame.readInt();

        // 读取 Body
        byte[] body = new byte[bodyLen];
        if (bodyLen > 0) {
            frame.readBytes(body);
        }

        ZMessage message = new ZMessage();
        message.setMessageType(MessageType.of(msgTypeCode));
        message.setCodec(codec);
        message.setSeqId(seqId);
        message.setBody(body);
        return message;
    }
}
