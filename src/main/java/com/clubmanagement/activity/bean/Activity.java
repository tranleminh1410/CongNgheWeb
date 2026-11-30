package com.clubmanagement.activity.bean;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Activity implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter INPUT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public static final String STATUS_OPEN = "Open";
    public static final String STATUS_CLOSED = "Closed";
    public static final String STATUS_COMPLETED = "Completed";
    public static final String STATUS_CANCELLED = "Cancelled";

    private int activityId;
    private String activityName;
    private String description;
    private String location;
    private String status;
    private LocalDateTime time;
    private LocalDateTime registrationOpenDate;
    private LocalDateTime registrationDeadline;
    private LocalDateTime createAt;
    private Integer maxParticipants;
    private int createBy;

    // Thuoc tinh bo sung khi JOIN
    private String creatorName;
    private int registeredCount;
    private String coverImageUrl;
    private List<String> imageUrls = new ArrayList<>();

    public Activity() {
    }

    public int getActivityId() {
        return activityId;
    }

    public void setActivityId(int activityId) {
        this.activityId = activityId;
    }

    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        this.activityName = activityName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    public LocalDateTime getRegistrationOpenDate() {
        return registrationOpenDate;
    }

    public void setRegistrationOpenDate(LocalDateTime registrationOpenDate) {
        this.registrationOpenDate = registrationOpenDate;
    }

    public LocalDateTime getRegistrationDeadline() {
        return registrationDeadline;
    }

    public void setRegistrationDeadline(LocalDateTime registrationDeadline) {
        this.registrationDeadline = registrationDeadline;
    }

    public LocalDateTime getCreateAt() {
        return createAt;
    }

    public void setCreateAt(LocalDateTime createAt) {
        this.createAt = createAt;
    }

    public Integer getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(Integer maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public int getCreateBy() {
        return createBy;
    }

    public void setCreateBy(int createBy) {
        this.createBy = createBy;
    }

    public String getCreatorName() {
        return creatorName;
    }

    public void setCreatorName(String creatorName) {
        this.creatorName = creatorName;
    }

    public int getRegisteredCount() {
        return registeredCount;
    }

    public void setRegisteredCount(int registeredCount) {
        this.registeredCount = registeredCount;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = (imageUrls != null) ? imageUrls : new ArrayList<>();
    }

    public boolean isFull() {
        return maxParticipants != null && maxParticipants > 0 && registeredCount >= maxParticipants;
    }

    public boolean isDeadlinePassed() {
        return registrationDeadline != null && LocalDateTime.now().isAfter(registrationDeadline);
    }

    public boolean isOpenForRegistration() {
        if (!STATUS_OPEN.equalsIgnoreCase(status)) {
            return false;
        }
        if (isFull() || isDeadlinePassed()) {
            return false;
        }
        if (registrationOpenDate != null && LocalDateTime.now().isBefore(registrationOpenDate)) {
            return false;
        }
        return true;
    }

    public String getTimeForInput() {
        return time != null ? time.format(INPUT_FMT) : "";
    }

    public String getRegistrationOpenDateForInput() {
        return registrationOpenDate != null ? registrationOpenDate.format(INPUT_FMT) : "";
    }

    public String getRegistrationDeadlineForInput() {
        return registrationDeadline != null ? registrationDeadline.format(INPUT_FMT) : "";
    }
}
