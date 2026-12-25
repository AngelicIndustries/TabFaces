package industries.angelic.tabfaces.compat.openblocks;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Objects;
import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;

import openmods.sync.SyncableObjectBase;

/**
 * Sends a grave's owner to the client along with its other values. A client without TabFaces ignores it. The grave
 * saves
 * its owner itself.
 */
public class GraveOwner extends SyncableObjectBase {

    /** A grave, whose owner OpenBlocks only has on the server. */
    public interface Holder {

        UUID tabfaces$getOwner();

        void tabfaces$setOwner(UUID owner);
    }

    private final Holder grave;
    private UUID sent;

    public GraveOwner(Holder grave) {
        this.grave = grave;
    }

    @Override
    public boolean isDirty() {
        return dirty || !Objects.equals(sent, grave.tabfaces$getOwner());
    }

    @Override
    public void markClean() {
        super.markClean();
        sent = grave.tabfaces$getOwner();
    }

    @Override
    public void readFromStream(DataInputStream stream) throws IOException {
        grave.tabfaces$setOwner(stream.readBoolean() ? new UUID(stream.readLong(), stream.readLong()) : null);
    }

    @Override
    public void writeToStream(DataOutputStream stream) throws IOException {
        UUID owner = grave.tabfaces$getOwner();
        stream.writeBoolean(owner != null);
        if (owner != null) {
            stream.writeLong(owner.getMostSignificantBits());
            stream.writeLong(owner.getLeastSignificantBits());
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag, String name) {}

    @Override
    public void readFromNBT(NBTTagCompound tag, String name) {}
}
