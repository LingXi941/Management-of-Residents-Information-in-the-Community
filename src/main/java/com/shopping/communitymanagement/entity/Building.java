package com.shopping.communitymanagement.entity;

/**
 * 楼栋实体类
 */
public class Building {
    private Integer buildingId;
    private String buildingName;
    private String address;
    private Integer status;

    public Building() {}

    public Integer getBuildingId() { return buildingId; }
    public void setBuildingId(Integer buildingId) { this.buildingId = buildingId; }
    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
