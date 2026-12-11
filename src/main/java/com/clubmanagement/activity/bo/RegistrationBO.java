package com.clubmanagement.activity.bo;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import com.clubmanagement.activity.bean.Activity;
import com.clubmanagement.activity.bean.Registration;
import com.clubmanagement.activity.dao.ActivityDAO;
import com.clubmanagement.activity.dao.RegistrationDAO;
import com.clubmanagement.activity.dao.RegistrationDAO.RegisterResult;
import com.clubmanagement.common.bo.ActionResult;

public class RegistrationBO {

    public record ActivityRegistrationSummary(
            List<Registration> registrations,
            long activeRegCount,
            long attendedCount,
            long attendanceRate) {
    }

    public record VolunteerHistorySummary(
            List<Registration> history,
            long activeRegisteredCount,
            long attendedCount) {
    }

    private final ActivityDAO activityDAO = new ActivityDAO();
    private final RegistrationDAO registrationDAO = new RegistrationDAO();

    public Set<Integer> findActiveRegisteredActivityIdsByMember(int memberId) throws SQLException {
        return registrationDAO.findActiveRegisteredActivityIdsByMember(memberId);
    }

    public Registration findByMemberAndActivity(int memberId, int activityId) throws SQLException {
        return registrationDAO.findByMemberAndActivity(memberId, activityId);
    }

    public ActivityRegistrationSummary getActivityRegistrationSummary(int activityId) throws SQLException {
        List<Registration> registrations = registrationDAO.findByActivityId(activityId);
        long activeRegCount = registrations.stream()
                .filter(r -> Registration.STATUS_REGISTERED.equalsIgnoreCase(r.getStatus()))
                .count();
        long attendedCount = registrations.stream()
                .filter(r -> Registration.STATUS_REGISTERED.equalsIgnoreCase(r.getStatus()) && r.isAttended())
                .count();
        long attendanceRate = (activeRegCount > 0)
                ? Math.round((attendedCount * 100.0) / activeRegCount)
                : 0;
        return new ActivityRegistrationSummary(registrations, activeRegCount, attendedCount, attendanceRate);
    }

    public VolunteerHistorySummary getVolunteerHistorySummary(int memberId) throws SQLException {
        List<Registration> history = registrationDAO.findByMemberId(memberId);
        long attendedCount = history.stream().filter(Registration::isAttended).count();
        long activeRegisteredCount = history.stream()
                .filter(r -> Registration.STATUS_REGISTERED.equalsIgnoreCase(r.getStatus()))
                .count();
        return new VolunteerHistorySummary(history, activeRegisteredCount, attendedCount);
    }

    public ActionResult register(int memberId, int activityId) throws SQLException {
        Activity activity = activityDAO.findById(activityId);
        if (activity == null) {
            return ActionResult.fail("Hoạt động không tồn tại.");
        }

        RegisterResult result = registrationDAO.registerWithValidation(memberId, activityId);
        return switch (result) {
            case SUCCESS -> ActionResult.ok(
                    "Đăng ký tham gia hoạt động \"" + activity.getActivityName() + "\" thành công!");
            case NOT_FOUND -> ActionResult.fail("Hoạt động không tồn tại.");
            case NOT_OPEN -> ActionResult.fail("Hoạt động này hiện không mở đăng ký.");
            case NOT_STARTED -> ActionResult.fail("Chưa đến thời gian mở đăng ký cho hoạt động này.");
            case DEADLINE_PASSED -> ActionResult.fail("Đã quá hạn đăng ký tham gia hoạt động này.");
            case ALREADY_REGISTERED -> ActionResult.fail("Bạn đã đăng ký hoạt động này rồi.");
            case FULL -> ActionResult.fail("Hoạt động đã đủ số lượng thành viên tối đa.");
        };
    }

    public ActionResult cancel(int memberId, int activityId) throws SQLException {
        Activity activity = activityDAO.findById(activityId);
        if (activity == null) {
            return ActionResult.fail("Hoạt động không tồn tại.");
        }
        if (!Activity.STATUS_OPEN.equalsIgnoreCase(activity.getStatus())) {
            return ActionResult.fail("Hoạt động không còn mở nên không thể hủy đăng ký.");
        }
        if (activity.isDeadlinePassed()) {
            return ActionResult.fail("Đã quá hạn đăng ký nên không thể hủy.");
        }

        Registration reg = registrationDAO.findByMemberAndActivity(memberId, activityId);
        if (reg == null || !Registration.STATUS_REGISTERED.equalsIgnoreCase(reg.getStatus())) {
            return ActionResult.fail("Bạn chưa đăng ký hoạt động này.");
        }
        if (reg.isAttended()) {
            return ActionResult.fail("Bạn đã được điểm danh tham gia hoạt động này nên không thể hủy đăng ký.");
        }

        if (registrationDAO.cancelRegistration(memberId, activityId)) {
            return ActionResult.ok("Đã hủy đăng ký hoạt động \"" + activity.getActivityName() + "\".");
        }
        return ActionResult.fail("Không thể hủy đăng ký hoạt động này.");
    }

    public ActionResult updateAttendance(int registrationId, int activityId, boolean attended, int adminUserId)
            throws SQLException {
        if (registrationDAO.updateAttendance(registrationId, activityId, attended, adminUserId)) {
            return ActionResult.ok(
                    attended ? "Đã xác nhận điểm danh thành viên." : "Đã hủy điểm danh thành viên.");
        }
        return ActionResult.fail("Không thể cập nhật điểm danh.");
    }

    public ActionResult updateAllAttendance(int activityId, boolean attended, int adminUserId) throws SQLException {
        int updated = registrationDAO.updateAllAttendance(activityId, attended, adminUserId);
        if (updated > 0) {
            return ActionResult.ok(
                    attended
                            ? "Đã điểm danh tất cả (" + updated + " thành viên)."
                            : "Đã đặt lại điểm danh (" + updated + " thành viên).");
        }
        return ActionResult.fail("Không có lượt đăng ký hợp lệ nào để cập nhật.");
    }
}
