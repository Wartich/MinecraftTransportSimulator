package minecrafttransportsimulator.packets.instances;

import java.util.UUID;

import io.netty.buffer.ByteBuf;
import minecrafttransportsimulator.baseclasses.Point3D;
import minecrafttransportsimulator.baseclasses.RotationMatrix;
import minecrafttransportsimulator.blocks.components.ABlockBase.Axis;
import minecrafttransportsimulator.entities.instances.EntityBullet;
import minecrafttransportsimulator.entities.instances.EntityBullet.HitType;
import minecrafttransportsimulator.entities.instances.PartGun;
import minecrafttransportsimulator.mcinterface.AWrapperWorld;
import minecrafttransportsimulator.packets.components.APacketBase;

/**
 * Packet sent when a bullet hits something.
 *
 * @author don_bruce
 */
public class PacketEntityBulletHitGeneric extends APacketBase {
    private final UUID gunID;
    private final int bulletNumber;
    private final Point3D position;
    private final Point3D orientationAngles;
    private final Axis hitSide;
    private final HitType hitType;

    public PacketEntityBulletHitGeneric(PartGun gun, int bulletNumber, Point3D position, RotationMatrix orientation, Axis hitSide, HitType hitType) {
        super(null);
        this.gunID = gun.uniqueUUID;
        this.bulletNumber = bulletNumber;
        this.position = position.copy();
        this.orientationAngles = orientation.convertToAngles().copy();
        this.hitSide = hitSide;
        this.hitType = hitType;
    }

    public PacketEntityBulletHitGeneric(ByteBuf buf) {
        super(buf);
        this.gunID = readUUIDFromBuffer(buf);
        this.bulletNumber = buf.readInt();
        this.position = readPoint3dFromBuffer(buf);
        this.hitType = HitType.values()[buf.readByte()];
        this.hitSide = Axis.values()[buf.readByte()];
        this.orientationAngles = readPoint3dFromBuffer(buf);
    }

    @Override
    public void writeToBuffer(ByteBuf buf) {
        super.writeToBuffer(buf);
        writeUUIDToBuffer(gunID, buf);
        buf.writeInt(bulletNumber);
        writePoint3dToBuffer(position, buf);
        buf.writeByte(hitType.ordinal());
        buf.writeByte(hitSide.ordinal());
        writePoint3dToBuffer(orientationAngles, buf);
    }

    @Override
    public void handle(AWrapperWorld world) {
        PartGun gun = world.getBulletGun(gunID);
        //Gun may be null if it hasn't been registered yet (e.g., chunk loading delays).
        //performGenericHitLogic handles this, but we check here to avoid unnecessary object creation.
        if (gun != null) {
            RotationMatrix orientation = new RotationMatrix().setToAngles(orientationAngles);
            EntityBullet.performGenericHitLogic(gun, bulletNumber, position, orientation, hitSide, hitType);
        }
    }
}
