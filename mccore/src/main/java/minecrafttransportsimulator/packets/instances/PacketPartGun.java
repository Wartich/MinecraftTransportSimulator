package minecrafttransportsimulator.packets.instances;

import java.util.UUID;

import io.netty.buffer.ByteBuf;
import minecrafttransportsimulator.baseclasses.Point3D;
import minecrafttransportsimulator.baseclasses.RotationMatrix;
import minecrafttransportsimulator.entities.instances.EntityBullet;
import minecrafttransportsimulator.entities.instances.EntityVehicleF_Physics;
import minecrafttransportsimulator.entities.instances.PartGun;
import minecrafttransportsimulator.items.instances.ItemBullet;
import minecrafttransportsimulator.mcinterface.AWrapperWorld;
import minecrafttransportsimulator.mcinterface.InterfaceManager;
import minecrafttransportsimulator.packets.components.APacketEntity;
import minecrafttransportsimulator.systems.ConfigSystem;

/**
 * Packet used to send signals to guns.  This can be either to change the state of the gun,
 * or to re-load the gun with the specified bullets.  If we are doing state commands, then
 * this packet first gets sent to the server from the client who requested the command.  After this,
 * it is send to all players tracking the gun (if applicable).  If this packet is for re-loading bullets, then it will
 * only appear on clients after the server has verified the bullets can in fact be loaded.
 *
 * @author don_bruce
 */
public class PacketPartGun extends APacketEntity<PartGun> {
    private final Request stateRequest;
    private final ItemBullet bulletItem;
    private final int bulletQty;
    private final UUID cameraControllerID;
    private final Point3D cameraControlAngles;

    // For LONG_RANGE_BULLET_SPAWN request
    private final Point3D spawnPosition;
    private final Point3D spawnVelocity;
    private final RotationMatrix spawnOrientation;
    private final int bulletNumber;
    private final java.util.UUID spawnTargetUUID;
    private final Point3D spawnTargetPosition;

    // For LOCKON_TARGET request
    private final java.util.UUID lockedOnTargetUUID;

    // For LOCKON_COUNT request
    private final java.util.UUID targetVehicleUUID;
    private final int lockedOnCount;

    public PacketPartGun(PartGun gun, Request stateRequest) {
        super(gun);
        this.stateRequest = stateRequest;
        this.bulletItem = null;
        this.bulletQty = 0;
        this.cameraControllerID = null;
        this.cameraControlAngles = null;
        this.spawnPosition = null;
        this.spawnVelocity = null;
        this.spawnOrientation = null;
        this.bulletNumber = 0;
        this.spawnTargetUUID = null;
        this.spawnTargetPosition = null;
        this.lockedOnTargetUUID = null;
        this.targetVehicleUUID = null;
        this.lockedOnCount = 0;
    }

    public PacketPartGun(PartGun gun, ItemBullet bullet, int bulletQty) {
        super(gun);
        this.stateRequest = Request.RELOAD_ONCLIENT;
        this.bulletItem = bullet;
        this.bulletQty = bulletQty;
        this.cameraControllerID = null;
        this.cameraControlAngles = null;
        this.spawnPosition = null;
        this.spawnVelocity = null;
        this.spawnOrientation = null;
        this.bulletNumber = 0;
        this.spawnTargetUUID = null;
        this.spawnTargetPosition = null;
        this.lockedOnTargetUUID = null;
        this.targetVehicleUUID = null;
        this.lockedOnCount = 0;
    }

    public PacketPartGun(PartGun gun, UUID controllerID, Point3D angles) {
        super(gun);
        this.stateRequest = Request.CAMERA_CONTROL;
        this.bulletItem = null;
        this.bulletQty = 0;
        this.cameraControllerID = controllerID;
        this.cameraControlAngles = angles != null ? angles.copy() : null;
        this.spawnPosition = null;
        this.spawnVelocity = null;
        this.spawnOrientation = null;
        this.bulletNumber = 0;
        this.spawnTargetUUID = null;
        this.spawnTargetPosition = null;
        this.lockedOnTargetUUID = null;
        this.targetVehicleUUID = null;
        this.lockedOnCount = 0;
    }

    public PacketPartGun(PartGun gun, Point3D position, Point3D velocity, RotationMatrix orientation, int bulletNumber, java.util.UUID targetUUID, Point3D targetPosition) {
        super(gun);
        this.stateRequest = Request.LONG_RANGE_BULLET_SPAWN;
        this.bulletItem = null;
        this.bulletQty = 0;
        this.cameraControllerID = null;
        this.cameraControlAngles = null;
        this.spawnPosition = position;
        this.spawnVelocity = velocity;
        this.spawnOrientation = orientation;
        this.bulletNumber = bulletNumber;
        this.spawnTargetUUID = targetUUID;
        this.spawnTargetPosition = targetPosition;
        this.lockedOnTargetUUID = null;
        this.targetVehicleUUID = null;
        this.lockedOnCount = 0;
    }

    public PacketPartGun(PartGun gun, java.util.UUID targetUUID) {
        super(gun);
        this.stateRequest = Request.LOCKON_TARGET;
        this.bulletItem = null;
        this.bulletQty = 0;
        this.cameraControllerID = null;
        this.cameraControlAngles = null;
        this.spawnPosition = null;
        this.spawnVelocity = null;
        this.spawnOrientation = null;
        this.bulletNumber = 0;
        this.spawnTargetUUID = null;
        this.spawnTargetPosition = null;
        this.lockedOnTargetUUID = targetUUID;
        this.targetVehicleUUID = null;
        this.lockedOnCount = 0;
    }

    public PacketPartGun(PartGun gun, java.util.UUID targetVehicleUUID, int lockedOnCount) {
        super(gun);
        this.stateRequest = Request.LOCKON_COUNT;
        this.bulletItem = null;
        this.bulletQty = 0;
        this.cameraControllerID = null;
        this.cameraControlAngles = null;
        this.spawnPosition = null;
        this.spawnVelocity = null;
        this.spawnOrientation = null;
        this.bulletNumber = 0;
        this.spawnTargetUUID = null;
        this.spawnTargetPosition = null;
        this.lockedOnTargetUUID = null;
        this.targetVehicleUUID = targetVehicleUUID;
        this.lockedOnCount = lockedOnCount;
    }

    public PacketPartGun(ByteBuf buf) {
        super(buf);
        this.stateRequest = Request.values()[buf.readByte()];
        if (stateRequest == Request.RELOAD_ONCLIENT) {
            this.bulletItem = readItemFromBuffer(buf);
            this.bulletQty = buf.readInt();
            this.spawnPosition = null;
            this.spawnVelocity = null;
            this.spawnOrientation = null;
            this.bulletNumber = 0;
            this.spawnTargetUUID = null;
            this.spawnTargetPosition = null;
            this.lockedOnTargetUUID = null;
            this.targetVehicleUUID = null;
            this.lockedOnCount = 0;
        } else if (stateRequest == Request.LONG_RANGE_BULLET_SPAWN) {
            this.bulletItem = null;
            this.bulletQty = 0;
            this.spawnPosition = readPoint3dFromBuffer(buf);
            this.spawnVelocity = readPoint3dFromBuffer(buf);
            this.spawnOrientation = new RotationMatrix();
            spawnOrientation.angles.x = buf.readDouble();
            spawnOrientation.angles.y = buf.readDouble();
            spawnOrientation.angles.z = buf.readDouble();
            spawnOrientation.updateToAngles(); // Rebuild matrix from angles
            this.bulletNumber = buf.readInt();
            this.spawnTargetUUID = buf.readBoolean() ? readUUIDFromBuffer(buf) : null;
            this.spawnTargetPosition = buf.readBoolean() ? readPoint3dFromBuffer(buf) : null;
            this.lockedOnTargetUUID = null;
            this.targetVehicleUUID = null;
            this.lockedOnCount = 0;
        } else if (stateRequest == Request.LOCKON_TARGET) {
            this.bulletItem = null;
            this.bulletQty = 0;
            this.spawnPosition = null;
            this.spawnVelocity = null;
            this.spawnOrientation = null;
            this.bulletNumber = 0;
            this.spawnTargetUUID = null;
            this.spawnTargetPosition = null;
            this.lockedOnTargetUUID = buf.readBoolean() ? readUUIDFromBuffer(buf) : null;
            this.targetVehicleUUID = null;
            this.lockedOnCount = 0;
        } else if (stateRequest == Request.LOCKON_COUNT) {
            this.bulletItem = null;
            this.bulletQty = 0;
            this.spawnPosition = null;
            this.spawnVelocity = null;
            this.spawnOrientation = null;
            this.bulletNumber = 0;
            this.spawnTargetUUID = null;
            this.spawnTargetPosition = null;
            this.lockedOnTargetUUID = null;
            this.targetVehicleUUID = readUUIDFromBuffer(buf);
            this.lockedOnCount = buf.readInt();
        } else {
            this.bulletItem = null;
            this.bulletQty = 0;
            this.spawnPosition = null;
            this.spawnVelocity = null;
            this.spawnOrientation = null;
            this.bulletNumber = 0;
            this.spawnTargetUUID = null;
            this.spawnTargetPosition = null;
            this.lockedOnTargetUUID = null;
            this.targetVehicleUUID = null;
            this.lockedOnCount = 0;
        }
        if (stateRequest == Request.CAMERA_CONTROL) {
            boolean active = buf.readBoolean();
            this.cameraControllerID = readUUIDFromBuffer(buf);
            this.cameraControlAngles = active ? new Point3D(buf.readDouble(), buf.readDouble(), 0) : null;
        } else {
            this.cameraControllerID = null;
            this.cameraControlAngles = null;
        }
    }

    @Override
    public void writeToBuffer(ByteBuf buf) {
        super.writeToBuffer(buf);
        buf.writeByte(stateRequest.ordinal());
        if (stateRequest == Request.RELOAD_ONCLIENT) {
            writeItemToBuffer(bulletItem, buf);
            buf.writeInt(bulletQty);
        } else if (stateRequest == Request.CAMERA_CONTROL) {
            buf.writeBoolean(cameraControlAngles != null);
            writeUUIDToBuffer(cameraControllerID, buf);
            if (cameraControlAngles != null) {
                buf.writeDouble(cameraControlAngles.x);
                buf.writeDouble(cameraControlAngles.y);
            }
        } else if (stateRequest == Request.LONG_RANGE_BULLET_SPAWN) {
            writePoint3dToBuffer(spawnPosition, buf);
            writePoint3dToBuffer(spawnVelocity, buf);
            buf.writeDouble(spawnOrientation.angles.x);
            buf.writeDouble(spawnOrientation.angles.y);
            buf.writeDouble(spawnOrientation.angles.z);
            buf.writeInt(bulletNumber);
            buf.writeBoolean(spawnTargetUUID != null);
            if (spawnTargetUUID != null) {
                writeUUIDToBuffer(spawnTargetUUID, buf);
            }
            buf.writeBoolean(spawnTargetPosition != null);
            if (spawnTargetPosition != null) {
                writePoint3dToBuffer(spawnTargetPosition, buf);
            }
        } else if (stateRequest == Request.LOCKON_TARGET) {
            buf.writeBoolean(lockedOnTargetUUID != null);
            if (lockedOnTargetUUID != null) {
                writeUUIDToBuffer(lockedOnTargetUUID, buf);
            }
        } else if (stateRequest == Request.LOCKON_COUNT) {
            writeUUIDToBuffer(targetVehicleUUID, buf);
            buf.writeInt(lockedOnCount);
        }
    }

    @Override
    public boolean handle(AWrapperWorld world, PartGun gun) {
        switch (stateRequest) {
            case CLEAR_ONCLIENT: {
                gun.clearBullets();
                break;
            }
            case RELOAD_ONCLIENT: {
                gun.setReloadVars(bulletItem, bulletQty);
                break;
            }
            case RELOAD_HAND: {
                gun.isHandHeldGunReloadRequested = true;
                break;
            }
            case TRIGGER_ON: {
                gun.playerHoldingTrigger = true;
                gun.playerPressedTrigger = true;
                break;
            }
            case TRIGGER_OFF: {
                gun.playerHoldingTrigger = false;
                break;
            }
            case AIM_ON: {
                gun.isHandHeldGunAimed = true;
                break;
            }
            case AIM_OFF: {
                gun.isHandHeldGunAimed = false;
                break;
            }
            case BULLETS_OUT: {
                gun.bulletsPresentOnServer = false;
                break;
            }
            case BULLETS_PRESENT: {
                gun.bulletsPresentOnServer = true;
                break;
            }
            case HANDHELD_MOVEMENTS: {
                gun.performGunHandheldMovements();
                break;
            }
            case CAMERA_CONTROL: {
                return gun.setCameraControlAngles(cameraControllerID, cameraControlAngles);
            }
            case LONG_RANGE_BULLET_SPAWN: {
                // Spawn the bullet on client for rendering
                // The bullet item comes from the gun's loaded ammo
                ItemBullet bulletItem = gun.lastLoadedBullet;
                if (bulletItem != null) {
                    gun.lastLoadedBullet = bulletItem;
                    // Pass target data so client can guide the bullet
                    EntityBullet newBullet = new EntityBullet(spawnPosition, spawnVelocity, spawnOrientation, gun, bulletNumber, spawnTargetUUID, spawnTargetPosition);
                    world.addEntity(newBullet);
                }
                break;
            }
            case LOCKON_TARGET: {
                // Client sends lockon target UUID to server for isLongRange guns
                if (gun != null) {
                    gun.targetUUID = lockedOnTargetUUID;
                    gun.updateTargetRegistration();
                    if (ConfigSystem.settings.general.devMode.value) {
                        String targetInfo = lockedOnTargetUUID != null ? lockedOnTargetUUID.toString().substring(0, 8) : "NONE";
                    }
                }
                break;
            }
            case LOCKON_COUNT: {
                // Client sends lockon count for isLongRange guns to target vehicle
                // This is needed because the target may not be loaded on server
                if (targetVehicleUUID != null) {
                    EntityVehicleF_Physics targetVehicle = world.getEntity(targetVehicleUUID);
                    if (targetVehicle != null) {
                        targetVehicle.reportedGunsLockedOn = lockedOnCount;
                        if (ConfigSystem.settings.general.devMode.value) {
                        }
                    }
                }
                break;
            }
        }
        return stateRequest.sendToClients;
    }

    public static enum Request {
        CLEAR_ONCLIENT(false),
        RELOAD_ONCLIENT(false),
        RELOAD_HAND(false),
        TRIGGER_ON(true),
        TRIGGER_OFF(true),
        AIM_ON(true),
        AIM_OFF(true),
        BULLETS_OUT(false),
        BULLETS_PRESENT(false),
        HANDHELD_MOVEMENTS(true),
        CAMERA_CONTROL(true),
        LONG_RANGE_BULLET_SPAWN(false),
        LOCKON_TARGET(true),
        LOCKON_COUNT(true);

        private final boolean sendToClients;

        private Request(boolean sendToClients) {
            this.sendToClients = sendToClients;
        }
    }
}
