package gg.drak.scaffold.storage;

/**
 * One placed custom block.
 */
public final class BlockRecord {
    private final String world;
    private final int x;
    private final int y;
    private final int z;
    private String itemId;
    private int energy;
    private String fluidId;
    private int fluidAmount;
    private int cargoChannel;
    private String extraJson;

    public BlockRecord(String world, int x, int y, int z, String itemId) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.itemId = itemId;
        this.extraJson = "{}";
    }

    public String world() {
        return this.world;
    }

    public int x() {
        return this.x;
    }

    public int y() {
        return this.y;
    }

    public int z() {
        return this.z;
    }

    public int chunkX() {
        return this.x >> 4;
    }

    public int chunkZ() {
        return this.z >> 4;
    }

    public String itemId() {
        return this.itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public int energy() {
        return this.energy;
    }

    public void setEnergy(int energy) {
        this.energy = Math.max(0, energy);
    }

    public String fluidId() {
        return this.fluidId;
    }

    public void setFluidId(String fluidId) {
        this.fluidId = fluidId;
    }

    public int fluidAmount() {
        return this.fluidAmount;
    }

    public void setFluidAmount(int fluidAmount) {
        this.fluidAmount = Math.max(0, fluidAmount);
    }

    public int cargoChannel() {
        return this.cargoChannel;
    }

    public void setCargoChannel(int cargoChannel) {
        this.cargoChannel = Math.max(0, Math.min(15, cargoChannel));
    }

    public String extraJson() {
        return this.extraJson;
    }

    public void setExtraJson(String extraJson) {
        this.extraJson = extraJson == null ? "{}" : extraJson;
    }

    public String locationKey() {
        return this.world + ":" + this.x + ":" + this.y + ":" + this.z;
    }
}
