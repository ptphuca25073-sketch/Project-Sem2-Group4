package bugreportingsystem.model;

/**
 * Model representing a City / Province.
 */
public class City {
    private int cityId;
    private String cityCode;
    private String cityName;
    private String region;
    private String status;

    public City() {}

    public City(int cityId, String cityCode, String cityName, String region, String status) {
        this.cityId = cityId;
        this.cityCode = cityCode;
        this.cityName = cityName;
        this.region = region;
        this.status = status;
    }

    public int getCityId() { return cityId; }
    public void setCityId(int cityId) { this.cityId = cityId; }

    public String getCityCode() { return cityCode; }
    public void setCityCode(String cityCode) { this.cityCode = cityCode; }

    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return cityName + " (" + cityCode + ")";
    }
}

