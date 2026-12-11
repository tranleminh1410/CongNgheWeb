package com.clubmanagement.activity.bo;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;

import com.clubmanagement.activity.bean.Activity;
import com.clubmanagement.activity.dao.ActivityDAO;
import com.clubmanagement.activity.dao.RegistrationDAO;
import com.clubmanagement.common.bo.ActionResult;

public class ActivityBO {

    private static final Set<String> VALID_STATUSES = Set.of(
            Activity.STATUS_OPEN,
            Activity.STATUS_CLOSED,
            Activity.STATUS_COMPLETED,
            Activity.STATUS_CANCELLED);

    private final ActivityDAO activityDAO = new ActivityDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    public List<Activity> search(String keyword, String category, String status) throws SQLException {
        return activityDAO.search(keyword, category, status);
    }

    public List<Activity> findFeaturedOpen(int limit) throws SQLException {
        return activityDAO.findFeaturedOpen(limit);
    }

    public Activity findById(int activityId) throws SQLException {
        return activityDAO.findById(activityId);
    }

    public ActionResult create(
            String name,
            String category,
            String location,
            String description,
            String status,
            String timeRaw,
            String openDateRaw,
            String deadlineRaw,
            String maxParticipantsRaw,
            String coverImageUrl,
            int adminUserId) throws SQLException {

        ValidationOutcome outcome = validateAndBuild(
                name, category, location, description, status,
                timeRaw, openDateRaw, deadlineRaw, maxParticipantsRaw, coverImageUrl);
        if (outcome.error != null) {
            return ActionResult.fail(outcome.error);
        }

        Activity activity = outcome.activity;
        activity.setCreateBy(adminUserId);
        activityDAO.create(activity, activity.getCoverImageUrl());
        return ActionResult.ok("Đã tạo hoạt động \"" + activity.getActivityName() + "\" thành công.");
    }

    public ActionResult update(
            int activityId,
            String name,
            String category,
            String location,
            String description,
            String status,
            String timeRaw,
            String openDateRaw,
            String deadlineRaw,
            String maxParticipantsRaw,
            String coverImageUrl) throws SQLException {

        ValidationOutcome outcome = validateAndBuild(
                name, category, location, description, status,
                timeRaw, openDateRaw, deadlineRaw, maxParticipantsRaw, coverImageUrl);
        if (outcome.error != null) {
            return ActionResult.fail(outcome.error);
        }

        Activity activity = outcome.activity;
        activity.setActivityId(activityId);
        if (activityDAO.update(activity, activity.getCoverImageUrl())) {
            return ActionResult.ok("Đã cập nhật hoạt động #" + activityId + " thành công.");
        }
        return ActionResult.fail("Không tìm thấy hoạt động cần cập nhật.");
    }

    public ActionResult delete(int activityId) throws SQLException {
        if (registrationDAO.countAllByActivityId(activityId) > 0) {
            return ActionResult.fail(
                    "Hoạt động #" + activityId
                            + " đã có thành viên đăng ký nên không thể xóa. Vui lòng chuyển trạng thái sang Đã hủy (Cancelled).");
        }
        if (activityDAO.delete(activityId)) {
            return ActionResult.ok("Đã xóa hoạt động #" + activityId + " thành công.");
        }
        return ActionResult.fail("Không tìm thấy hoạt động để xóa.");
    }

    private ValidationOutcome validateAndBuild(
            String name,
            String category,
            String location,
            String description,
            String status,
            String timeRaw,
            String openDateRaw,
            String deadlineRaw,
            String maxParticipantsRaw,
            String coverImageUrl) {

        if (name == null || name.isEmpty()) {
            return new ValidationOutcome(null, "Tên hoạt động không được để trống.");
        }
        if (name.length() > 250) {
            return new ValidationOutcome(null, "Tên hoạt động không được vượt quá 250 ký tự.");
        }
        if (category != null && category.length() > 100) {
            return new ValidationOutcome(null, "Danh mục chiến dịch không được vượt quá 100 ký tự.");
        }
        if (location != null && location.length() > 200) {
            return new ValidationOutcome(null, "Địa điểm không được vượt quá 200 ký tự.");
        }
        if (description != null && description.length() > 5000) {
            return new ValidationOutcome(null, "Mô tả hoạt động không được vượt quá 5000 ký tự.");
        }

        String normalizedStatus = (status == null || status.isEmpty()) ? Activity.STATUS_OPEN : status;
        if (!VALID_STATUSES.contains(normalizedStatus)) {
            return new ValidationOutcome(null, "Trạng thái hoạt động không hợp lệ.");
        }

        LocalDateTime time = parseDateTime(timeRaw);
        if (time == null) {
            return new ValidationOutcome(null, "Thời gian tổ chức không hợp lệ.");
        }

        LocalDateTime openDate = parseDateTime(openDateRaw);
        LocalDateTime deadline = parseDateTime(deadlineRaw);
        if (openDate != null && deadline != null && deadline.isBefore(openDate)) {
            return new ValidationOutcome(null, "Hạn chót đăng ký phải sau ngày mở đăng ký.");
        }

        Integer maxParticipants = null;
        if (maxParticipantsRaw != null && !maxParticipantsRaw.isEmpty()) {
            try {
                int parsedMax = Integer.parseInt(maxParticipantsRaw);
                if (parsedMax <= 0) {
                    return new ValidationOutcome(null, "Số lượng tối đa phải là số nguyên dương lớn hơn 0.");
                }
                maxParticipants = Integer.valueOf(parsedMax);
            } catch (NumberFormatException e) {
                return new ValidationOutcome(null, "Số lượng tối đa không hợp lệ.");
            }
        }

        Activity activity = new Activity();
        activity.setActivityName(name);
        activity.setCategory((category == null || category.isEmpty()) ? Activity.DEFAULT_CATEGORY : category);
        activity.setLocation((location == null || location.isEmpty()) ? null : location);
        activity.setDescription((description == null || description.isEmpty()) ? null : description);
        activity.setStatus(normalizedStatus);
        activity.setTime(time);
        activity.setRegistrationOpenDate(openDate);
        activity.setRegistrationDeadline(deadline);
        activity.setMaxParticipants(maxParticipants);
        activity.setCoverImageUrl(coverImageUrl);
        return new ValidationOutcome(activity, null);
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

    private record ValidationOutcome(Activity activity, String error) {
    }
}
