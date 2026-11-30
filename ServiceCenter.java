package bugreportingsystem.model;

/**
 * Model representing a Telecom Support / Service Center located in a City.
 */
public class ServiceCenter {
    private int centerId;
    private String centerCode;
    private String centerName;
    private int cityId;
    private String address;
    private String phone;
    private String email;
    private String managerName;
    private String status;

    // Joined helper field
    private String cityName;
    private String cityCode;

    public ServiceCenter() {}

    public int getCenterId() { return centerId; }
    public void setCenterId(int centerId) { this.centerId = centerId; }

    public String getCenterCode() { return centerCode; }
    public void setCenterCode(String centerCode) { this.centerCode = centerCode; }

    public String getCenterName() { return centerName; }
    public void setCenterName(String centerName) { this.centerName = centerName; }

    public int getCityId() { return cityId; }
    public void setCityId(int cityId) { this.cityId = cityId; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getManagerName() { return managerName; }
    public void setManagerName(String managerName) { this.managerName = managerName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }

    public String getCityCode() { return cityCode; }
    public void setCityCode(String cityCode) { this.cityCode = cityCode; }

    @Override
    public String toString() {
        return centerName + " - " + (cityName != null ? cityName : ("City #" + cityId));
    }
}

