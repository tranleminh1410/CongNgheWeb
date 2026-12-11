package com.clubmanagement.activity.bo;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;

import com.clubmanagement.activity.bean.Activity;
import com.clubmanagement.activity.dao.ActivityDAO;
import com.clubmanagement.activity.dao.RegistrationDAO;
import com.clubmanagement.common.bo.BoResult;
import com.clubmanagement.common.bo.BusinessException;
import com.clubmanagement.common.upload.ImageUploadUtil;

import jakarta.servlet.http.Part;

public class ActivityBO {

    private static final Set<String> VALID_STATUSES = Set.of(
            Activity.STATUS_OPEN,
            Activity.STATUS_CLOSED,
            Activity.STATUS_COMPLETED,
            Activity.STATUS_CANCELLED);

    public static class Form {

        private String activityName;
        private String category;
        private String location;
        private String description;
        private String status;
        private String timeRaw;
        private String openDateRaw;
        private String deadlineRaw;
        private String maxParticipantsRaw;
        private Part coverPart;
        private String contextPath;
        private String existingCoverUrl;

        public String getActivityName() {
            return activityName;
        }

        public void setActivityName(String activityName) {
            this.activityName = activityName;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getTimeRaw() {
            return timeRaw;
        }

        public void setTimeRaw(String timeRaw) {
            this.timeRaw = timeRaw;
        }

        public String getOpenDateRaw() {
            return openDateRaw;
        }

        public void setOpenDateRaw(String openDateRaw) {
            this.openDateRaw = openDateRaw;
        }

        public String getDeadlineRaw() {
            return deadlineRaw;
        }

        public void setDeadlineRaw(String deadlineRaw) {
            this.deadlineRaw = deadlineRaw;
        }

        public String getMaxParticipantsRaw() {
            return maxParticipantsRaw;
        }

        public void setMaxParticipantsRaw(String maxParticipantsRaw) {
            this.maxParticipantsRaw = maxParticipantsRaw;
        }

        public Part getCoverPart() {
            return coverPart;
        }

        public void setCoverPart(Part coverPart) {
            this.coverPart = coverPart;
        }

        public String getContextPath() {
            return contextPath;
        }

        public void setContextPath(String contextPath) {
            this.contextPath = contextPath;
        }

        public String getExistingCoverUrl() {
            return existingCoverUrl;
        }

        public void setExistingCoverUrl(String existingCoverUrl) {
            this.existingCoverUrl = existingCoverUrl;
        }
    }

    private final ActivityDAO activityDAO = new ActivityDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    public List<Activity> search(String keyword, String category, String status) throws SQLException {
        return activityDAO.search(keyword, category, status);
    }

    public Activity findById(int activityId) throws SQLException {
        return activityDAO.findById(activityId);
    }

    public List<Activity> findFeaturedOpen(int limit) throws SQLException {
        return activityDAO.findFeaturedOpen(limit);
    }

    public Activity create(Form form, int adminUserId) throws SQLException, BusinessException, IOException {
        Activity activity = validate(form);
        activity.setCreateBy(adminUserId);
        int activityId = activityDAO.create(activity, activity.getCoverImageUrl());
        activity.setActivityId(activityId);
        return activity;
    }

    public BoResult update(int activityId, Form form) throws SQLException, BusinessException, IOException {
        Activity existing = activityDAO.findById(activityId);
        if (existing == null) {
            return BoResult.error("Không tìm thấy hoạt động cần cập nhật.");
        }

        Activity activity = validate(form);
        activity.setActivityId(activityId);

        if (!activityDAO.update(activity, activity.getCoverImageUrl())) {
            return BoResult.error("Không tìm thấy hoạt động cần cập nhật.");
        }
        return BoResult.ok("Đã cập nhật hoạt động #" + activityId + " thành công.");
    }

    public BoResult delete(int activityId) throws SQLException {
        if (registrationDAO.countAllByActivityId(activityId) > 0) {
            return BoResult.error("Hoạt động #" + activityId
                    + " đã có thành viên đăng ký nên không thể xóa. Vui lòng chuyển trạng thái sang Đã hủy (Cancelled).");
        }

        if (!activityDAO.delete(activityId)) {
            return BoResult.error("Không tìm thấy hoạt động để xóa.");
        }
        return BoResult.ok("Đã xóa hoạt động #" + activityId + " thành công.");
    }

    private Activity validate(Form form) throws BusinessException, IOException {
        String name = trim(form.getActivityName());
        String category = trim(form.getCategory());
        String location = trim(form.getLocation());
        String description = trim(form.getDescription());
        String status = trim(form.getStatus());

        if (name.isEmpty()) {
            throw new BusinessException("Tên hoạt động không được để trống.");
        }
        if (name.length() > 250) {
            throw new BusinessException("Tên hoạt động không được vượt quá 250 ký tự.");
        }
        if (category.length() > 100) {
            throw new BusinessException("Danh mục chiến dịch không được vượt quá 100 ký tự.");
        }
        if (location.length() > 200) {
            throw new BusinessException("Địa điểm không được vượt quá 200 ký tự.");
        }
        if (description.length() > 5000) {
            throw new BusinessException("Mô tả hoạt động không được vượt quá 5000 ký tự.");
        }

        String normalizedStatus = status.isEmpty() ? Activity.STATUS_OPEN : status;
        if (!VALID_STATUSES.contains(normalizedStatus)) {
            throw new BusinessException("Trạng thái hoạt động không hợp lệ.");
        }

        LocalDateTime time = parseDateTime(form.getTimeRaw());
        if (time == null) {
            throw new BusinessException("Thời gian tổ chức không hợp lệ.");
        }

        LocalDateTime openDate = parseDateTime(form.getOpenDateRaw());
        LocalDateTime deadline = parseDateTime(form.getDeadlineRaw());
        if (openDate != null && deadline != null && deadline.isBefore(openDate)) {
            throw new BusinessException("Hạn chót đăng ký phải sau ngày mở đăng ký.");
        }

        Integer maxParticipants = null;
        String maxParticipantsRaw = trim(form.getMaxParticipantsRaw());
        if (!maxParticipantsRaw.isEmpty()) {
            try {
                int parsedMax = Integer.parseInt(maxParticipantsRaw);
                if (parsedMax <= 0) {
                    throw new BusinessException("Số lượng tối đa phải là số nguyên dương lớn hơn 0.");
                }
                maxParticipants = Integer.valueOf(parsedMax);
            } catch (NumberFormatException e) {
                throw new BusinessException("Số lượng tối đa không hợp lệ.");
            }
        }

        String coverImageUrl = form.getExistingCoverUrl();
        Part coverPart = form.getCoverPart();
        if (coverPart != null && coverPart.getSize() > 0) {
            try {
                coverImageUrl = ImageUploadUtil.saveImage(coverPart, "activities", form.getContextPath());
            } catch (IllegalArgumentException e) {
                throw new BusinessException(e.getMessage());
            }
        }

        Activity activity = new Activity();
        activity.setActivityName(name);
        activity.setCategory(category.isEmpty() ? Activity.DEFAULT_CATEGORY : category);
        activity.setLocation(location.isEmpty() ? null : location);
        activity.setDescription(description.isEmpty() ? null : description);
        activity.setStatus(normalizedStatus);
        activity.setTime(time);
        activity.setRegistrationOpenDate(openDate);
        activity.setRegistrationDeadline(deadline);
        activity.setMaxParticipants(maxParticipants);
        activity.setCoverImageUrl(coverImageUrl);
        return activity;
    }

    private static LocalDateTime parseDateTime(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(raw.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
