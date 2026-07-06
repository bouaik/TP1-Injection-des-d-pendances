package dao;

public class DaoImplCustom implements IDao {
    private double dataValue = 40.0;

    public DaoImplCustom() {}

    public DaoImplCustom(double dataValue) {
        this.dataValue = dataValue;
    }

    @Override
    public double getData() {
        System.out.println("Version Custom (Mini Framework)");
        return dataValue;
    }
}
