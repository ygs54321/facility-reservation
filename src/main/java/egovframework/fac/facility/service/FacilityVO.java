package egovframework.fac.facility.service;

import java.io.Serializable;

public class FacilityVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long facilityId;
    private String name;
    private String location;
    private Integer capacity;
    private String description;
    private String imagePath;
    private String useYn = "Y";

    public boolean isActive() {
        return "Y".equals(useYn);
    }

    public Long getFacilityId() { return facilityId; }
    public void setFacilityId(Long facilityId) { this.facilityId = facilityId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public String getUseYn() { return useYn; }
    public void setUseYn(String useYn) { this.useYn = useYn; }
}
