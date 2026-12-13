package Model;

public class Equipment {
    private final int equipmentId;
    private final String name;

    public Equipment(int equipmentId, String name) {
        this.equipmentId = equipmentId;
        this.name = name;
    }

    public int getEquipmentId() { return equipmentId; }
    public String getName() { return name; }
}