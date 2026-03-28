package com.zschedule.rpc.protocol;

/**
 * ZSchedule RPC 消息体
 * <p>
 * 协议格式（共 17 字节头 + N 字节 Body）：
 * <pre>
 * +--------+--------+-----------+----------+----------+-----------+
 * | Magic  | Version| MsgType   | Codec    | SeqId    | BodyLen   |
 * | 2bytes | 1byte  | 1byte     | 1byte    | 8bytes   | 4bytes    |
 * +--------+--------+-----------+----------+----------+-----------+
 * | Body（N bytes）                                               |
 * +----------------------------------------------------------------+
 * </pre>
 * <ul>
 *   <li>Magic：0x5A53（"ZS"），用于快速识别协议</li>
 *   <li>Version：当前版本 0x01</li>
 *   <li>MsgType：见 {@link MessageType}</li>
 *   <li>Codec：0=JSON（默认）</li>
 *   <li>SeqId：雪花算法生成的请求序列号，用于请求-响应匹配</li>
 *   <li>BodyLen：Body 字节长度</li>
 * </ul>
 *
 * @author zschedule
 * @since 1.0.0
 */
public class ZMessage {

    /** 协议头固定长度（字节）*/
    public static final int HEADER_LENGTH = 17;

    /** 魔术字节 */
    public static final short MAGIC = (short) 0x5A53;

    /** 协议版本 */
    public static final byte VERSION = 0x01;

    private MessageType messageType;
    private byte codec;
    private long seqId;
    private byte[] body;

    public ZMessage() {
    }

    public ZMessage(MessageType messageType, long seqId, byte[] body) {
        this.messageType = messageType;
        this.codec = 0; // JSON
        this.seqId = seqId;
        this.body = body;
    }

    public MessageType getMessageType() {
        return messageType;
    }

    public void setMessageType(MessageType messageType) {
        this.messageType = messageType;
    }

    public byte getCodec() {
        return codec;
    }

    public void setCodec(byte codec) {
        this.codec = codec;
    }

    public long getSeqId() {
        return seqId;
    }

    public void setSeqId(long seqId) {
        this.seqId = seqId;
    }

    public byte[] getBody() {
        return body;
    }

    public void setBody(byte[] body) {
        this.body = body;
    }
}
